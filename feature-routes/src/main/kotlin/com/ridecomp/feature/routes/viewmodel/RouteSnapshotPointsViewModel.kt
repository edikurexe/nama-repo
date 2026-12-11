package com.ridecomp.feature.routes.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.ridecomp.core.usecase.GetRoutePointsUseCase
import com.ridecomp.ui.map.MapPoint
import com.ridecomp.ui.udf.NoEffect
import com.ridecomp.ui.udf.UdfViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@Immutable
data class RouteSnapshotPointsUiState(val points: ImmutableList<MapPoint> = persistentListOf())

/**
 * A route card's map-snapshot trail (Fase 18 lanjutan): loaded once per card. Route points are
 * already simplified at import (`RouteConfig.SIMPLIFY_TOLERANCE_M`), so reading all of them per
 * card — unlike a ride's raw GPS track — stays cheap.
 */
class RouteSnapshotPointsViewModel(routeId: Long, getPoints: GetRoutePointsUseCase) :
    UdfViewModel<RouteSnapshotPointsUiState, Unit, NoEffect>(RouteSnapshotPointsUiState()) {
    init {
        viewModelScope.launch {
            val points = getPoints(routeId).map { MapPoint(it.latDeg, it.lonDeg) }.toImmutableList()
            updateState { copy(points = points) }
        }
    }

    override fun onEvent(event: Unit) = Unit
}
