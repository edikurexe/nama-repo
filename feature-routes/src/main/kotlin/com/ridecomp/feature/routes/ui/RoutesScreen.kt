package com.ridecomp.feature.routes.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecomp.core.engine.route.GpxError
import com.ridecomp.core.engine.route.Route
import com.ridecomp.core.util.UnitFormatter
import com.ridecomp.feature.routes.R
import com.ridecomp.feature.routes.viewmodel.RouteSnapshotPointsViewModel
import com.ridecomp.feature.routes.viewmodel.RoutesEffect
import com.ridecomp.feature.routes.viewmodel.RoutesUiEvent
import com.ridecomp.feature.routes.viewmodel.RoutesUiState
import com.ridecomp.feature.routes.viewmodel.RoutesViewModel
import com.ridecomp.ui.component.AlertBanner
import com.ridecomp.ui.component.AlertSeverity
import com.ridecomp.ui.component.Badge
import com.ridecomp.ui.component.BadgeTone
import com.ridecomp.ui.component.BannerAction
import com.ridecomp.ui.component.BigButton
import com.ridecomp.ui.component.EmptyState
import com.ridecomp.ui.component.RideCompCard
import com.ridecomp.ui.component.ScreenScaffold
import com.ridecomp.ui.component.TrackSketch
import com.ridecomp.ui.map.MapSource
import com.ridecomp.ui.map.rememberRouteSnapshot
import com.ridecomp.ui.preview.RideCompPreview
import com.ridecomp.ui.preview.ThemePreviews
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme
import com.ridecomp.ui.udf.ObserveEffects
import kotlinx.collections.immutable.persistentListOf
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * GPX types offered by the picker; some file managers report GPX as XML, and Android's media store has no
 * GPX type, so `.gpx` files are often `application/octet-stream` (D-51). The parser rejects anything that
 * is not a valid GPX, so offering octet-stream here is safe; the "Open with" filter stays narrow (D-44).
 */
private val GPX_MIME_TYPES = arrayOf(
    "application/gpx+xml",
    "application/gpx",
    "text/xml",
    "application/xml",
    "application/octet-stream",
)

/**
 * Routes entry point (T3.1). [incomingUri] is a GPX opened from another app ("Open with"); it is imported
 * once when the screen appears.
 */
@Composable
fun RoutesRoute(
    onOpenRoute: (Long) -> Unit,
    onOpenRouteMap: (Long) -> Unit,
    modifier: Modifier = Modifier,
    incomingUri: String? = null,
    onIncomingHandled: () -> Unit = {},
    tipContent: (@Composable () -> Unit)? = null,
    viewModel: RoutesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mapSource by viewModel.mapSource.collectAsStateWithLifecycle()
    val fallbackName = stringResource(R.string.routes_unnamed)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.onEvent(RoutesUiEvent.Import(it.toString(), fallbackName)) }
    }
    LaunchedEffect(incomingUri) {
        incomingUri?.let {
            viewModel.onEvent(RoutesUiEvent.Import(it, fallbackName))
            onIncomingHandled()
        }
    }
    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is RoutesEffect.Imported -> onOpenRoute(effect.routeId)
        }
    }
    RoutesScreen(
        state = state,
        mapSource = mapSource,
        onImport = { picker.launch(GPX_MIME_TYPES) },
        onOpenRoute = onOpenRoute,
        onOpenRouteMap = onOpenRouteMap,
        onErrorShown = { viewModel.onEvent(RoutesUiEvent.ErrorShown) },
        modifier = modifier,
        tipContent = tipContent,
    )
}

@Composable
fun RoutesScreen(
    state: RoutesUiState,
    onImport: () -> Unit,
    onOpenRoute: (Long) -> Unit,
    onErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenRouteMap: (Long) -> Unit = {},
    mapSource: MapSource = MapSource(),
    tipContent: (@Composable () -> Unit)? = null,
) {
    ScreenScaffold(
        modifier = modifier,
        title = stringResource(R.string.routes_title),
        banner = state.importError?.let { error ->
            {
                AlertBanner(
                    message = stringResource(error.messageRes()),
                    severity = AlertSeverity.WARN,
                    actions = listOf(BannerAction(stringResource(R.string.routes_ok), onErrorShown)),
                )
            }
        },
    ) {
        tipContent?.let {
            Box(modifier = Modifier.padding(horizontal = RideCompDimens.screenPaddingHorizontal)) { it() }
        }
        Box(modifier = Modifier.weight(1f)) {
            if (state.isLoaded && state.routes.isEmpty()) {
                EmptyState(message = stringResource(R.string.routes_empty))
            } else {
                val format = remember(state.unitSystem) { UnitFormatter(state.unitSystem) }
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = RideCompDimens.screenPaddingHorizontal,
                        end = RideCompDimens.screenPaddingHorizontal,
                        bottom = RideCompDimens.screenPaddingBottom,
                    ),
                    verticalArrangement = Arrangement.spacedBy(RideCompDimens.cardGap),
                ) {
                    items(state.routes, key = { it.id }) { route ->
                        RouteCard(route, format, mapSource, onOpenMap = {
                            onOpenRouteMap(route.id)
                        }) { onOpenRoute(route.id) }
                    }
                }
            }
        }
        BigButton(
            text = stringResource(if (state.isImporting) R.string.routes_importing else R.string.routes_import_action),
            onClick = onImport,
            isEnabled = !state.isImporting,
            modifier = Modifier.fillMaxWidth().padding(RideCompDimens.spacingM),
        )
    }
}

/**
 * Route card (Fase 18 redesign — 13-UI-SCREENS §3.9, map thumbnail T18.2 lanjutan): name, a map
 * snapshot of the route, then distance/elevation as [Badge]s.
 */
@Composable
private fun RouteCard(
    route: Route,
    format: UnitFormatter,
    mapSource: MapSource,
    onOpenMap: () -> Unit,
    onClick: () -> Unit,
) {
    RideCompCard(onClick = onClick) {
        Text(text = route.name, style = RideCompTheme.typography.cardTitle, color = RideCompTheme.colors.textPrimary)
        RouteCardMap(routeId = route.id, mapSource = mapSource, onOpenMap = onOpenMap)
        Row(horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingSm)) {
            Badge(text = "${format.distance(route.distanceM)} ${format.distanceUnit}", tone = BadgeTone.NEUTRAL)
            Badge(
                text = "↑ ${format.elevation(route.ascentM)} ${format.elevationUnit}",
                tone = BadgeTone.NEUTRAL,
            )
        }
    }
}

/**
 * A still map of the route (T18.2 lanjutan — explicit owner choice over the lighter [TrackSketch]
 * line used in Riwayat: a real map per row costs a tile snapshot render per card). [rememberRouteSnapshot]
 * already cancels its render when the card leaves composition (scrolled off), so this never holds a
 * snapshotter running for an off-screen row. Falls back to [TrackSketch] when there are no tiles to
 * show (offline, no cached/downloaded region) — same rule as the ride detail screen's route sketch.
 */
@Composable
private fun RouteCardMap(routeId: Long, mapSource: MapSource, onOpenMap: () -> Unit) {
    val pointsViewModel: RouteSnapshotPointsViewModel =
        koinViewModel(key = "routeMap$routeId") { parametersOf(routeId) }
    val pointsState by pointsViewModel.uiState.collectAsStateWithLifecycle()
    val trail = pointsState.points
    val modifier = Modifier
        .fillMaxWidth()
        .height(RideCompDimens.cardTrackPlaceholderHeight)
        .clip(RoundedCornerShape(RideCompDimens.cornerRadiusCard))
        // The map opens the interactive page (Fase 19); the rest of the card still opens the route.
        .clickable(
            enabled = trail.size >= MIN_SNAPSHOT_POINTS,
            onClickLabel = stringResource(R.string.route_open_map),
            onClick = onOpenMap,
        )
    if (trail.size < MIN_SNAPSHOT_POINTS) {
        Box(modifier = modifier.background(RideCompTheme.colors.surfaceAlt))
        return
    }
    if (!mapSource.hasTiles) {
        TrackSketch(points = trail, description = "", hasEndpoints = true, modifier = modifier)
        return
    }
    val density = LocalDensity.current
    val isDark = RideCompTheme.colors.isDark
    val snapshot = rememberRouteSnapshot(
        trail = trail,
        isOnline = mapSource.isOnline,
        regionPaths = persistentListOf(),
        widthPx = with(density) { ROUTE_CARD_SNAPSHOT_WIDTH_DP.dp.roundToPx() },
        heightPx = with(density) { RideCompDimens.cardTrackPlaceholderHeight.roundToPx() },
        isDark = isDark,
    )
    if (snapshot == null) {
        Box(modifier = modifier.background(RideCompTheme.colors.surfaceAlt))
    } else {
        val accent = RideCompTheme.colors.accent
        Box(modifier = modifier) {
            Image(
                bitmap = snapshot.image,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path()
                snapshot.line.forEachIndexed { index, point ->
                    val x = point.x * size.width
                    val y = point.y * size.height
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path,
                    accent,
                    style = Stroke(width = RideCompDimens.chartStroke.toPx() * ROUTE_LINE_STROKE_SCALE),
                )
            }
        }
    }
}

/** Thicker than the elevation chart's line stroke ([RideCompDimens.chartStroke]) — this one is the
 * whole point of the card, not a secondary detail. */
private const val ROUTE_LINE_STROKE_SCALE = 1.5f

/** A route card is as wide as the screen minus its padding; this is a fixed render size, not measured
 * per device (the share card picks its snapshot size the same way). */
private const val ROUTE_CARD_SNAPSHOT_WIDTH_DP = 400
private const val MIN_SNAPSHOT_POINTS = 2

@StringRes
internal fun GpxError.messageRes(): Int = when (this) {
    GpxError.TOO_LARGE -> R.string.routes_error_too_large
    GpxError.TOO_MANY_POINTS -> R.string.routes_error_too_many_points
    GpxError.DOCTYPE_NOT_ALLOWED, GpxError.MALFORMED -> R.string.routes_error_malformed
    GpxError.NO_POINTS -> R.string.routes_error_no_points
    GpxError.INVALID_VALUE -> R.string.routes_error_invalid_value
}

@ThemePreviews
@Composable
private fun RoutesScreenPreview() {
    RideCompPreview {
        RoutesScreen(
            state = RoutesUiState(
                routes = persistentListOf(Route(1, "Kaliurang loop", "kaliurang.gpx", 42_300.0, 780.0, 0)),
                isLoaded = true,
            ),
            onImport = {},
            onOpenRoute = {},
            onErrorShown = {},
        )
    }
}
