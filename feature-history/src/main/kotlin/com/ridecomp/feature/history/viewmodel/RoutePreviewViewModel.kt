package com.ridecomp.feature.history.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.ridecomp.core.usecase.LoadRoutePreviewUseCase
import com.ridecomp.ui.map.MapPoint
import com.ridecomp.ui.udf.NoEffect
import com.ridecomp.ui.udf.UdfViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@Immutable
data class RoutePreviewUiState(val points: ImmutableList<MapPoint> = persistentListOf(), val isLoaded: Boolean = false)

/**
 * A history card's track-sketch thumbnail (Fase 18 lanjutan): loaded once per card from
 * [LoadRoutePreviewUseCase], never the ride's whole track (DATA-04). [points] stays empty for an
 * indoor ride or one with no GPS fix — the card keeps its neutral placeholder then.
 */
class RoutePreviewViewModel(activityId: Long, loadPreview: LoadRoutePreviewUseCase) :
    UdfViewModel<RoutePreviewUiState, Unit, NoEffect>(RoutePreviewUiState()) {
    init {
        viewModelScope.launch {
            val points = loadPreview(activityId).map { MapPoint(it.latDeg, it.lonDeg) }.toImmutableList()
            updateState { copy(points = points, isLoaded = true) }
        }
    }

    override fun onEvent(event: Unit) = Unit
}
