package com.ridecomp.ui.map

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ridecomp.ui.R
import com.ridecomp.ui.component.MapAttribution
import com.ridecomp.ui.component.ScreenScaffold
import com.ridecomp.ui.preview.RideCompPreview
import com.ridecomp.ui.preview.ThemePreviews
import com.ridecomp.ui.theme.RideCompColors
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/**
 * Full-screen interactive map of one ride or route (Fase 19, T19.2–T19.3): a live MapView with zoom buttons,
 * recenter, 2D/3D tilt (3D buildings, D-177), start/finish markers and, when [speedsMps] is given (one per
 * point of [route]), the line colored by speed. No GPS, BLE or wakelock: it only draws a stored line (09 §1).
 */
@Composable
fun RouteMapDetailScreen(
    title: String,
    route: ImmutableList<MapPoint>,
    mapSource: MapSource,
    regionPaths: ImmutableList<String>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    speedsMps: ImmutableList<Double> = persistentListOf(),
) {
    ScreenScaffold(
        modifier = modifier,
        title = title,
        onBack = onBack,
        backLabel = stringResource(R.string.map_detail_back),
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            DetailMap(route, speedsMps, mapSource, regionPaths, title, Modifier.matchParentSize())
            if (!mapSource.hasTiles && regionPaths.isEmpty()) {
                Text(
                    text = stringResource(R.string.map_detail_no_tiles),
                    style = RideCompTheme.typography.bodyStrong,
                    color = RideCompTheme.colors.textSecondary,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(RideCompDimens.spacingM)
                        .clip(RoundedCornerShape(RideCompDimens.cornerRadiusSmall))
                        .background(RideCompTheme.colors.surface)
                        .padding(RideCompDimens.spacingSm),
                )
            }
        }
    }
}

@Composable
private fun DetailMap(
    route: ImmutableList<MapPoint>,
    speedsMps: ImmutableList<Double>,
    mapSource: MapSource,
    regionPaths: ImmutableList<String>,
    description: String,
    modifier: Modifier,
) {
    // Same preparation as RouteMap: MapLibre loads off the main thread, then the whole map replaces the box.
    val context = LocalContext.current
    val io = LocalMapIoContext.current
    val options by produceState<MapLibreMapOptions?>(null, context, io) {
        value = MapEngine.prepareView(context, io)
    }
    val ready = options
    if (ready == null) {
        Box(modifier = modifier.semantics { contentDescription = description })
        return
    }
    PreparedDetailMap(ready, route, speedsMps, mapSource, regionPaths, description, modifier)
}

@Composable
@Suppress("LongMethod", "LongParameterList") // One MapView with its lifecycle, effects and overlay controls.
private fun PreparedDetailMap(
    options: MapLibreMapOptions,
    route: ImmutableList<MapPoint>,
    speedsMps: ImmutableList<Double>,
    mapSource: MapSource,
    regionPaths: ImmutableList<String>,
    description: String,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val colors = RideCompTheme.colors
    val styleJson = remember(mapSource, regionPaths, colors) {
        OfflineMapStyle.json(mapSource.isOnline, mapSource.isCached, regionPaths, colors, isDetail = true)
    }
    val stops = remember(route, speedsMps) { SpeedGradient.stops(route, speedsMps) }
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var style by remember { mutableStateOf<Style?>(null) }
    var isTilted by rememberSaveable { mutableStateOf(false) }
    // Landscape is short: the buttons sit in a row along the bottom instead of a column at the right.
    val isCompact = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val controlsPx =
        with(LocalDensity.current) { (RideCompDimens.touchTargetMin + RideCompDimens.spacingM * 2).roundToPx() }
    // The camera keeps clear of the buttons, so the line is never hidden under them.
    val insets = FitInsets(
        rightPx = if (isCompact) 0 else controlsPx,
        bottomPx = if (isCompact) controlsPx else 0,
        isShort = isCompact,
    )
    val mapView = remember { MapView(context, options).apply { onCreate(null) } }
    // The MapView follows the screen lifecycle and is destroyed with the composable (09 §1).
    DisposableEffect(lifecycle, mapView) {
        val observer = mapView.lifecycleObserver()
        lifecycle.addObserver(observer)
        mapView.getMapAsync { loaded ->
            loaded.configureForDetail()
            map = loaded
        }
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.release(lifecycle.currentState)
            map = null
            style = null
        }
    }
    LaunchedEffect(map, styleJson) {
        val loaded = map ?: return@LaunchedEffect
        MapLibre.setConnected(mapSource.isOnline)
        style = null
        loaded.setStyle(Style.Builder().fromJson(styleJson)) { style = it }
    }
    LaunchedEffect(style, route, stops, isCompact) {
        val ready = style ?: return@LaunchedEffect
        ready.showRoute(route, stops, colors)
        ready.geoJson(MapSourceIds.ENDPOINTS)?.setGeoJson(route.endpoints())
        map?.let { loaded ->
            mapView.afterLayout { loaded.fitTo(route, tiltDeg(isTilted), insets, animate = false) }
        }
    }
    LaunchedEffect(style, isTilted) {
        val ready = style ?: return@LaunchedEffect
        ready.showBuildings3d(isTilted)
        map?.animateCamera(CameraUpdateFactory.tiltTo(tiltDeg(isTilted)))
    }
    Box(modifier = modifier.semantics { contentDescription = description }) {
        AndroidView(factory = { mapView }, modifier = Modifier.matchParentSize())
        if (stops != null) SpeedLegend(colors, Modifier.align(Alignment.TopStart).padding(RideCompDimens.spacingSm))
        MapControls(
            isTilted = isTilted,
            onToggleTilt = { isTilted = !isTilted },
            onRecenter = { map?.fitTo(route, tiltDeg(isTilted), insets, animate = true) },
            onZoomIn = { map?.animateCamera(CameraUpdateFactory.zoomIn()) },
            onZoomOut = { map?.animateCamera(CameraUpdateFactory.zoomOut()) },
            isCompact = isCompact,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = RideCompDimens.spacingL),
        )
        MapAttribution(
            text = stringResource(
                attributionRes(mapSource, regionPaths.isNotEmpty()),
            ),
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun MapControls(
    isTilted: Boolean,
    onToggleTilt: () -> Unit,
    onRecenter: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
) {
    val gap = Arrangement.spacedBy(RideCompDimens.spacingSm)
    val buttons: @Composable () -> Unit = {
        MapControlButton(
            label = stringResource(if (isTilted) R.string.map_detail_to_2d else R.string.map_detail_to_3d),
            onClick = onToggleTilt,
        ) {
            Text(
                text = stringResource(if (isTilted) R.string.map_detail_mode_3d else R.string.map_detail_mode_2d),
                style = RideCompTheme.typography.bodyStrong,
                color = RideCompTheme.colors.textPrimary,
            )
        }
        MapControlButton(stringResource(R.string.map_detail_recenter), onRecenter) {
            MapControlIcon(R.drawable.ic_my_location)
        }
        MapControlButton(stringResource(R.string.map_detail_zoom_in), onZoomIn) { MapControlIcon(R.drawable.ic_plus) }
        MapControlButton(stringResource(R.string.map_detail_zoom_out), onZoomOut) {
            MapControlIcon(R.drawable.ic_minus)
        }
    }
    val padded = modifier.padding(end = RideCompDimens.spacingSm)
    if (isCompact) {
        Row(modifier = padded, horizontalArrangement = gap) { buttons() }
    } else {
        Column(modifier = padded, verticalArrangement = gap) { buttons() }
    }
}

@Composable
private fun MapControlIcon(drawable: Int) {
    Icon(painter = painterResource(drawable), contentDescription = null, tint = RideCompTheme.colors.textPrimary)
}

@Composable
private fun MapControlButton(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(RideCompDimens.touchTargetMin)
            .clip(CircleShape)
            .background(RideCompTheme.colors.surface)
            .border(RideCompDimens.borderThin, RideCompTheme.colors.divider, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Slow to fast bar and the start/finish dots. */
@Composable
private fun SpeedLegend(colors: RideCompColors, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(RideCompDimens.cornerRadiusSmall))
            .background(colors.surface)
            .padding(RideCompDimens.spacingSm),
        verticalArrangement = Arrangement.spacedBy(RideCompDimens.spacingXs),
    ) {
        Box(
            modifier = Modifier
                .width(LEGEND_BAR_WIDTH)
                .height(LEGEND_BAR_HEIGHT)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(colors.track, colors.warn, colors.danger))),
        )
        Row(modifier = Modifier.width(LEGEND_BAR_WIDTH), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.map_detail_slow),
                style = RideCompTheme.typography.caption,
                color = colors.textSecondary,
            )
            Text(
                stringResource(R.string.map_detail_fast),
                style = RideCompTheme.typography.caption,
                color = colors.textSecondary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingSm)) {
            LegendDot(colors.ok, stringResource(R.string.map_detail_start))
            LegendDot(colors.danger, stringResource(R.string.map_detail_finish))
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingXs),
    ) {
        Box(modifier = Modifier.size(LEGEND_DOT_SIZE).clip(CircleShape).background(color))
        Text(label, style = RideCompTheme.typography.caption, color = RideCompTheme.colors.textSecondary)
    }
}

private val LEGEND_BAR_WIDTH = 120.dp
private val LEGEND_BAR_HEIGHT = 8.dp
private val LEGEND_DOT_SIZE = 10.dp
private const val TILT_3D_DEG = 60.0
private const val DETAIL_PADDING_PX = 64
private const val TILTED_PADDING_FACTOR = 2
private const val SHORT_PADDING_PX = 24
private const val MID_LEVEL = 0.5f

private fun attributionRes(source: MapSource, hasRegions: Boolean): Int = when {
    source.isOnline -> R.string.map_attribution_online
    source.isCached && hasRegions -> R.string.map_attribution_both
    source.isCached -> R.string.map_attribution_online
    else -> R.string.map_attribution
}

private fun tiltDeg(isTilted: Boolean): Double = if (isTilted) TILT_3D_DEG else 0.0

/** Free pan, zoom, rotate and tilt; our own attribution and zoom buttons replace MapLibre's. */
private fun MapLibreMap.configureForDetail() {
    uiSettings.apply {
        isRotateGesturesEnabled = true
        isTiltGesturesEnabled = true
        isCompassEnabled = true
        isLogoEnabled = false
        isAttributionEnabled = false
    }
    setMinZoomPreference(OfflineMapZoom.MIN)
    setMaxZoomPreference(OfflineMapZoom.MAX)
}

private class FitInsets(val rightPx: Int, val bottomPx: Int, val isShort: Boolean)

private fun MapLibreMap.fitTo(route: List<MapPoint>, tilt: Double, insets: FitInsets, animate: Boolean) {
    if (route.size < 2) return
    val bounds = LatLngBounds.Builder().includes(route.map { it.toLatLng() }).build()
    // Tilted, the far end shrinks and the near end grows: leave more room so the line is not cut at the edges.
    // A short (landscape) map has no room for big margins.
    val pad = when {
        insets.isShort -> SHORT_PADDING_PX
        tilt > 0.0 -> DETAIL_PADDING_PX * TILTED_PADDING_FACTOR
        else -> DETAIL_PADDING_PX
    }
    val fit = CameraUpdateFactory.newLatLngBounds(bounds, pad, pad, pad + insets.rightPx, pad + insets.bottomPx)
    val tiltTo = CameraUpdateFactory.tiltTo(tilt)
    if (animate) {
        animateCamera(fit)
        animateCamera(tiltTo)
    } else {
        moveCamera(fit)
        moveCamera(tiltTo)
    }
}

/** Speed color: blue (slow), yellow, red (fast); the legend bar uses the same three. */
private fun speedColor(level: Float, colors: RideCompColors): Color = if (level < MID_LEVEL) {
    lerp(colors.track, colors.warn, level / MID_LEVEL)
} else {
    lerp(colors.warn, colors.danger, (level - MID_LEVEL) / MID_LEVEL)
}

/** The speed line when there are [stops], else the plain accent route line. */
@Suppress("SpreadOperator") // MapLibre's interpolate takes its stops as a vararg; at most SpeedGradient.MAX_STOPS.
private fun Style.showRoute(route: List<MapPoint>, stops: List<SpeedStop>?, colors: RideCompColors) {
    val line = FeatureCollection.fromFeature(
        Feature.fromGeometry(LineString.fromLngLats(route.map { it.toPoint() })),
    )
    val hasLine = route.size >= 2
    val speedStops = stops?.takeIf { hasLine && it.isNotEmpty() }
    val useSpeed = speedStops != null
    geoJson(MapSourceIds.ROUTE)?.setGeoJson(
        if (hasLine &&
            !useSpeed
        ) {
            line
        } else {
            FeatureCollection.fromFeatures(emptyList())
        },
    )
    geoJson(MapSourceIds.ROUTE_SPEED)?.setGeoJson(if (useSpeed) line else FeatureCollection.fromFeatures(emptyList()))
    if (speedStops != null) {
        val expressionStops = speedStops.map {
            Expression.stop(it.fraction, Expression.color(speedColor(it.level, colors).toArgb()))
        }
        getLayerAs<LineLayer>(MapLayerIds.ROUTE_SPEED)?.setProperties(
            PropertyFactory.lineGradient(
                Expression.interpolate(Expression.linear(), Expression.lineProgress(), *expressionStops.toTypedArray()),
            ),
            PropertyFactory.visibility(Property.VISIBLE),
        )
        getLayerAs<LineLayer>(MapLayerIds.ROUTE)?.setProperties(PropertyFactory.visibility(Property.NONE))
    } else {
        getLayerAs<LineLayer>(MapLayerIds.ROUTE_SPEED)?.setProperties(PropertyFactory.visibility(Property.NONE))
        getLayerAs<LineLayer>(MapLayerIds.ROUTE)?.setProperties(PropertyFactory.visibility(Property.VISIBLE))
    }
}

/** Start and finish as two points of the endpoints source (the "kind" property picks the color). */
private fun List<MapPoint>.endpoints(): FeatureCollection {
    val first = firstOrNull() ?: return FeatureCollection.fromFeatures(emptyList())
    val last = last()
    fun point(p: MapPoint, kind: String) =
        Feature.fromGeometry(Point.fromLngLat(p.lonDeg, p.latDeg)).also { it.addStringProperty("kind", kind) }
    return FeatureCollection.fromFeatures(
        listOf(point(first, MapSourceIds.KIND_START), point(last, MapSourceIds.KIND_FINISH)),
    )
}

/** 3D buildings replace the flat ones while tilted. */
private fun Style.showBuildings3d(isTilted: Boolean) {
    layers.forEach { layer ->
        when {
            layer.id.endsWith(MapLayerIds.BUILDINGS_3D_SUFFIX) ->
                layer.setProperties(PropertyFactory.visibility(if (isTilted) Property.VISIBLE else Property.NONE))
            layer.id.endsWith(MapLayerIds.BUILDINGS_FLAT_SUFFIX) ->
                layer.setProperties(PropertyFactory.visibility(if (isTilted) Property.NONE else Property.VISIBLE))
        }
    }
}

@ThemePreviews
@Composable
private fun SpeedLegendPreview() {
    RideCompPreview { SpeedLegend(RideCompTheme.colors) }
}
