package com.ridecomp.feature.history.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecomp.core.config.Units
import com.ridecomp.core.model.Activity
import com.ridecomp.core.model.PeriodTotals
import com.ridecomp.core.util.UnitFormatter
import com.ridecomp.feature.history.R
import com.ridecomp.feature.history.viewmodel.HistoryUiEvent
import com.ridecomp.feature.history.viewmodel.HistoryUiState
import com.ridecomp.feature.history.viewmodel.HistoryViewModel
import com.ridecomp.feature.history.viewmodel.RoutePreviewViewModel
import com.ridecomp.ui.R as UiR
import com.ridecomp.ui.component.Badge
import com.ridecomp.ui.component.BadgeTone
import com.ridecomp.ui.component.BigButton
import com.ridecomp.ui.component.BigButtonSize
import com.ridecomp.ui.component.LinkText
import com.ridecomp.ui.component.RideCompCard
import com.ridecomp.ui.component.ScreenScaffold
import com.ridecomp.ui.component.SegmentedTabs
import com.ridecomp.ui.component.StatGrid
import com.ridecomp.ui.component.StatItem
import com.ridecomp.ui.component.TrackSketch
import com.ridecomp.ui.map.MapSource
import com.ridecomp.ui.map.rememberRouteSnapshot
import com.ridecomp.ui.preview.RideCompPreview
import com.ridecomp.ui.preview.ThemePreviews
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Loads the next page when this many rows remain below the visible ones. */
private const val LOAD_MORE_THRESHOLD = 5

/** History list (T1.13, 02-DESIGN §3.7, 13-UI-SCREENS #11, #28). */
@Composable
fun HistoryRoute(
    onStartRide: () -> Unit,
    onOpenActivity: (Long) -> Unit,
    onOpenActivityMap: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onRestore: () -> Unit = {},
    recordsContent: (@Composable () -> Unit)? = null,
    segmentsContent: (@Composable () -> Unit)? = null,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mapSource by viewModel.mapSource.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        mapSource = mapSource,
        onStartRide = onStartRide,
        onOpenActivity = onOpenActivity,
        onOpenActivityMap = onOpenActivityMap,
        onLoadMore = { viewModel.onEvent(HistoryUiEvent.LoadMore) },
        onRestore = onRestore,
        recordsContent = recordsContent,
        segmentsContent = segmentsContent,
        modifier = modifier,
    )
}

/** Tabs of History (13-UI-SCREENS #11): Aktivitas · Rekor · Segmen. Latihan moved to its own screen (T16.6). */
private enum class HistoryTab(@param:StringRes val titleRes: Int) {
    ACTIVITIES(R.string.history_tab_activities),
    RECORDS(R.string.history_tab_records),
    SEGMENTS(R.string.history_tab_segments),
}

/**
 * History with the design's tabs. The records and segments contents come from the training feature through
 * the app (feature modules never depend on each other, ARCH-02); without them the tabs are hidden.
 */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onStartRide: () -> Unit,
    onOpenActivity: (Long) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenActivityMap: (Long) -> Unit = {},
    mapSource: MapSource = MapSource(),
    onRestore: () -> Unit = {},
    recordsContent: (@Composable () -> Unit)? = null,
    segmentsContent: (@Composable () -> Unit)? = null,
) {
    var tab by rememberSaveable { mutableStateOf(HistoryTab.ACTIVITIES) }
    ScreenScaffold(modifier = modifier, title = stringResource(R.string.history_title)) {
        if (recordsContent != null) {
            SegmentedTabs(
                tabs = HistoryTab.entries.map { stringResource(it.titleRes) }.toImmutableList(),
                selectedIndex = tab.ordinal,
                onSelect = { tab = HistoryTab.entries[it] },
                modifier = Modifier.padding(
                    start = RideCompDimens.screenPaddingHorizontal,
                    end = RideCompDimens.screenPaddingHorizontal,
                    bottom = RideCompDimens.cardGap,
                ),
            )
        }
        when (tab) {
            HistoryTab.ACTIVITIES -> ActivitiesTab(
                state,
                mapSource,
                onStartRide,
                onOpenActivity,
                onOpenActivityMap,
                onLoadMore,
                onRestore,
            )
            HistoryTab.RECORDS -> recordsContent?.invoke()
            HistoryTab.SEGMENTS -> segmentsContent?.invoke()
        }
    }
}

@Composable
private fun ActivitiesTab(
    state: HistoryUiState,
    mapSource: MapSource,
    onStartRide: () -> Unit,
    onOpenActivity: (Long) -> Unit,
    onOpenActivityMap: (Long) -> Unit,
    onLoadMore: () -> Unit,
    onRestore: () -> Unit,
) {
    if (state.isLoaded && state.rides.isEmpty()) {
        EmptyHistory(onStartRide, onRestore)
    } else {
        val listState = rememberLazyListState()
        val isNearEnd by remember {
            derivedStateOf {
                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                last >= listState.layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
            }
        }
        LaunchedEffect(isNearEnd, state.rides.size) { if (isNearEnd && state.hasMore) onLoadMore() }
        val formatter = remember(state.unitSystem) { UnitFormatter(state.unitSystem) }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = RideCompDimens.screenPaddingHorizontal,
                end = RideCompDimens.screenPaddingHorizontal,
                bottom = RideCompDimens.screenPaddingBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(RideCompDimens.cardGap),
        ) {
            item { MonthCard(state.month, formatter) }
            items(state.rides, key = { it.id }) { ride ->
                ActivityCard(
                    ride,
                    formatter,
                    state.nowMs,
                    mapSource = mapSource,
                    isOnStrava = ride.id in state.onStrava,
                    onOpenMap = { onOpenActivityMap(ride.id) },
                    onClick = { onOpenActivity(ride.id) },
                )
            }
        }
    }
}

/**
 * "BULAN INI · RIDE · TANJAKAN" (13-UI-SCREENS #11, T18.2 lanjutan — redesign: [StatGrid] (sama
 * komponen dipakai di Latihan "MINGGU INI") menggantikan `Row`+label/value ad hoc, biar konsisten
 * 1 sistem dan unit satuan tidak lagi disambung manual ke teks (celah pembungkusan di layar sempit
 * dari audit T13.1 #2 — [StatGrid]'s `unit` sudah menangani ini).
 */
@Composable
private fun MonthCard(month: PeriodTotals, format: UnitFormatter) {
    Column(verticalArrangement = Arrangement.spacedBy(RideCompDimens.spacingXs)) {
        Text(
            text = stringResource(R.string.history_month_summary_title).uppercase(),
            style = RideCompTheme.typography.dataLabel,
            color = RideCompTheme.colors.textSecondary,
        )
        StatGrid(
            items = persistentListOf(
                StatItem(
                    label = stringResource(R.string.history_month),
                    value = format.distance(month.distanceM),
                    unit = format.distanceUnit,
                ),
                StatItem(label = stringResource(R.string.history_month_rides), value = month.rides.toString()),
                StatItem(
                    label = stringResource(R.string.history_month_ascent),
                    value = format.elevation(month.ascentM),
                    unit = format.elevationUnit,
                ),
            ),
            columns = MONTH_STAT_COLUMNS,
        )
    }
}

private const val MONTH_STAT_COLUMNS = 3

/** Ride card: name, export status, relative time, distance · time · climbing (13-UI-SCREENS #11). */
@Composable
private fun ActivityCard(
    ride: Activity,
    format: UnitFormatter,
    nowMs: Long,
    mapSource: MapSource,
    isOnStrava: Boolean,
    onOpenMap: () -> Unit,
    onClick: () -> Unit,
) {
    val colors = RideCompTheme.colors
    // On Strava says more than "FIT exported": the ride is where most riders want it.
    val isExported = isOnStrava || ride.fitExportedAtMs != null
    RideCompCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = ride.name,
                style = RideCompTheme.typography.cardTitle,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            // Only good news here: a ride that was not exported is normal, not a warning (D-86).
            if (isExported) {
                Badge(
                    text = stringResource(
                        if (isOnStrava) R.string.history_on_strava else R.string.history_fit_exported,
                    ),
                    tone = BadgeTone.OK,
                )
            }
        }
        Text(
            text = relativeTime(ride.startedAtMs, nowMs),
            style = RideCompTheme.typography.caption,
            color = colors.textSecondary,
        )
        RideTrackPreview(activityId = ride.id, mapSource = mapSource, onOpenMap = onOpenMap)
        Row(horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingM)) {
            CardStat(format.distance(ride.totals.distanceM), format.distanceUnit)
            CardStat(
                format.duration(ride.totals.movingS * Units.MS_PER_SECOND),
                stringResource(R.string.history_moving),
            )
            CardStat(
                format.elevation(ride.totals.ascentM),
                stringResource(R.string.history_ascent_unit, format.elevationUnit),
            )
        }
    }
}

/**
 * A ride card's map snapshot (Fase 18 lanjutan, owner's explicit choice over the lighter
 * [TrackSketch] used at first — see the Route card's [RouteCardMap] in `:feature-routes`, same
 * pattern): loaded lazily per card from [RoutePreviewViewModel], which reads only a handful of
 * points, never the whole ride (DATA-04). [rememberRouteSnapshot] cancels its render when the card
 * scrolls off (09 §1), so this never keeps a snapshotter running for an off-screen row. Falls back
 * to [TrackSketch] when there are no tiles (offline, nothing cached/downloaded), and to the neutral
 * placeholder for an indoor ride or one with no GPS fix (fewer than 2 points).
 */
@Composable
private fun RideTrackPreview(
    activityId: Long,
    mapSource: MapSource,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: RoutePreviewViewModel =
        koinViewModel(key = "routePreview$activityId") { parametersOf(activityId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val trail = state.points
    val cardModifier = modifier
        .fillMaxWidth()
        .height(RideCompDimens.cardTrackPlaceholderHeight)
        .clip(RoundedCornerShape(RideCompDimens.cornerRadiusCard))
        // The map opens the interactive page (Fase 19); the rest of the card still opens the ride.
        .clickable(
            enabled = trail.size >= MIN_PREVIEW_POINTS,
            onClickLabel = stringResource(R.string.history_open_map),
            onClick = onOpenMap,
        )
    if (trail.size < MIN_PREVIEW_POINTS) {
        Box(modifier = cardModifier.background(RideCompTheme.colors.surfaceAlt))
        return
    }
    if (!mapSource.hasTiles) {
        TrackSketch(
            points = trail,
            description = stringResource(R.string.history_track_description),
            hasEndpoints = true,
            modifier = cardModifier,
        )
        return
    }
    val density = LocalDensity.current
    val isDark = RideCompTheme.colors.isDark
    val snapshot = rememberRouteSnapshot(
        trail = trail,
        isOnline = mapSource.isOnline,
        regionPaths = persistentListOf(),
        widthPx = with(density) { TRACK_PREVIEW_WIDTH_DP.dp.roundToPx() },
        heightPx = with(density) { RideCompDimens.cardTrackPlaceholderHeight.roundToPx() },
        isDark = isDark,
    )
    if (snapshot == null) {
        Box(modifier = cardModifier.background(RideCompTheme.colors.surfaceAlt))
    } else {
        val accent = RideCompTheme.colors.accent
        Box(modifier = cardModifier) {
            Image(
                bitmap = snapshot.image,
                contentDescription = stringResource(R.string.history_track_description),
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
                    style = Stroke(
                        width =
                        RideCompDimens.chartStroke.toPx() * TRACK_LINE_STROKE_SCALE,
                    ),
                )
            }
        }
    }
}

/** A ride card is as wide as the screen minus its padding; this is a fixed render size, not measured
 * per device (the share card picks its snapshot size the same way, see `:feature-routes` RouteCardMap). */
private const val TRACK_PREVIEW_WIDTH_DP = 400
private const val TRACK_LINE_STROKE_SCALE = 1.5f
private const val MIN_PREVIEW_POINTS = 2

@Composable
private fun CardStat(value: String, unit: String) {
    val colors = RideCompTheme.colors
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) { append(value) }
            append(" ")
            append(unit)
        },
        style = RideCompTheme.typography.body,
        color = colors.textTertiary,
    )
}

/** "Hari ini · 05:31", "Kemarin · 16:40", "Selasa · 16:40" within a week, then the date. */
@Composable
private fun relativeTime(startedAtMs: Long, nowMs: Long): String {
    val zone = ZoneId.systemDefault()
    val locale = LocalConfiguration.current.locales[0]
    val start = Instant.ofEpochMilli(startedAtMs).atZone(zone)
    val days = ChronoUnit.DAYS.between(start.toLocalDate(), Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate())
    val day = when {
        days == 0L -> stringResource(R.string.history_today)
        days == 1L -> stringResource(R.string.history_yesterday)
        days in 2 until DAYS_PER_WEEK -> start.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
        else -> DATE_FORMAT.format(start)
    }
    return stringResource(R.string.history_when, day, TIME_FORMAT.format(start))
}

private const val DAYS_PER_WEEK = 7L
private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** Empty history (13-UI-SCREENS #28): bike drawing, first-ride button, restore link. */
@Composable
private fun EmptyHistory(onStartRide: () -> Unit, onRestore: () -> Unit) {
    val colors = RideCompTheme.colors
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = RideCompDimens.screenPaddingHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RideCompDimens.blockGap, Alignment.CenterVertically),
    ) {
        Icon(
            painter = painterResource(UiR.drawable.ic_empty_bike),
            contentDescription = null,
            tint = colors.disabled,
            modifier = Modifier.size(
                width = RideCompDimens.emptyIllustrationWidth,
                height = RideCompDimens.emptyIllustrationHeight,
            ),
        )
        Text(
            text = stringResource(R.string.history_empty_title),
            style = RideCompTheme.typography.title,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.history_empty),
            style = RideCompTheme.typography.body,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        BigButton(
            text = stringResource(R.string.history_empty_action),
            onClick = onStartRide,
            size = BigButtonSize.SECONDARY,
            modifier = Modifier.fillMaxWidth(),
        )
        LinkText(stringResource(R.string.history_empty_restore), onClick = onRestore)
    }
}

@ThemePreviews
@Composable
private fun HistoryEmptyPreview() {
    RideCompPreview {
        HistoryScreen(state = HistoryUiState(isLoaded = true), onStartRide = {}, onOpenActivity = {}, onLoadMore = {})
    }
}
