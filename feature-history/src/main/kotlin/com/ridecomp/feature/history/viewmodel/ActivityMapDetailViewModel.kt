package com.ridecomp.feature.history.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.ridecomp.core.config.ActivityConfig
import com.ridecomp.core.source.DispatcherProvider
import com.ridecomp.core.usecase.ChartPoint
import com.ridecomp.core.usecase.LoadRideChartUseCase
import com.ridecomp.core.usecase.ObserveMapTilesUseCase
import com.ridecomp.core.usecase.ObserveOfflineMapsUseCase
import com.ridecomp.ui.map.MapPoint
import com.ridecomp.ui.map.MapSource
import com.ridecomp.ui.udf.NoEffect
import com.ridecomp.ui.udf.UdfViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ActivityMapDetailUiState(
    val points: ImmutableList<MapPoint> = persistentListOf(),
    /** Speed (m/s) at each of [points], for the speed-colored line. */
    val speedsMps: ImmutableList<Double> = persistentListOf(),
    val regionPaths: ImmutableList<String> = persistentListOf(),
)

/**
 * Data of the interactive ride map page (Fase 19): the ride's GPS line reduced to
 * [ActivityConfig.MAP_DETAIL_MAX_POINTS] by the chart loader (bounded chunks, DATA-04), with speeds.
 */
class ActivityMapDetailViewModel(
    activityId: Long,
    loadChart: LoadRideChartUseCase,
    observeMaps: ObserveOfflineMapsUseCase,
    observeMapTiles: ObserveMapTilesUseCase,
    dispatchers: DispatcherProvider,
) : UdfViewModel<ActivityMapDetailUiState, Unit, NoEffect>(ActivityMapDetailUiState()) {
    /** Tiles from the network or the cache; watched only while the screen is shown (D-90, T11.11). */
    val mapSource: StateFlow<MapSource> = observeMapTiles()
        .map { MapSource(isOnline = it.isOnline, isCached = it.hasCache) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), MapSource())

    init {
        viewModelScope.launch {
            val chart = loadChart(activityId, ActivityConfig.MAP_DETAIL_MAX_POINTS)
            val (points, speeds) = withContext(dispatchers.default) { chart.toLineWithSpeeds() }
            updateState { copy(points = points, speedsMps = speeds) }
        }
        viewModelScope.launch {
            observeMaps().collect { maps -> updateState { copy(regionPaths = maps.map { it.path }.toImmutableList()) } }
        }
    }

    override fun onEvent(event: Unit) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** Points with a GPS fix and their speed; a point without speed takes the one before it (0 at the start). */
internal fun List<ChartPoint>.toLineWithSpeeds(): Pair<ImmutableList<MapPoint>, ImmutableList<Double>> {
    val points = ArrayList<MapPoint>(size)
    val speeds = ArrayList<Double>(size)
    var last = 0.0
    forEach { point ->
        val lat = point.latDeg
        val lon = point.lonDeg
        if (lat == null || lon == null) return@forEach
        last = point.speedMps ?: last
        points += MapPoint(lat, lon)
        speeds += last
    }
    return points.toImmutableList() to speeds.toImmutableList()
}
