package com.ridecomp.feature.routes.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.ridecomp.core.usecase.GetRoutePointsUseCase
import com.ridecomp.core.usecase.ObserveMapTilesUseCase
import com.ridecomp.core.usecase.ObserveOfflineMapsUseCase
import com.ridecomp.core.usecase.ObserveRouteUseCase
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

@Immutable
data class RouteMapDetailUiState(
    val name: String? = null,
    val points: ImmutableList<MapPoint> = persistentListOf(),
    val regionPaths: ImmutableList<String> = persistentListOf(),
)

/** Data of the interactive route map page (Fase 19): the stored route line, tile source and offline regions. */
class RouteMapDetailViewModel(
    routeId: Long,
    getPoints: GetRoutePointsUseCase,
    observeRoute: ObserveRouteUseCase,
    observeMaps: ObserveOfflineMapsUseCase,
    observeMapTiles: ObserveMapTilesUseCase,
) : UdfViewModel<RouteMapDetailUiState, Unit, NoEffect>(RouteMapDetailUiState()) {
    /** Tiles from the network or the cache; watched only while the screen is shown (D-90, T11.11). */
    val mapSource: StateFlow<MapSource> = observeMapTiles()
        .map { MapSource(isOnline = it.isOnline, isCached = it.hasCache) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), MapSource())

    init {
        viewModelScope.launch {
            val points = getPoints(routeId).map { MapPoint(it.latDeg, it.lonDeg) }.toImmutableList()
            updateState { copy(points = points) }
        }
        viewModelScope.launch {
            observeRoute(routeId).collect { route -> updateState { copy(name = route?.name) } }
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
