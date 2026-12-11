package com.ridecomp.feature.history.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecomp.feature.history.R
import com.ridecomp.feature.history.viewmodel.ActivityMapDetailViewModel
import com.ridecomp.ui.map.RouteMapDetailScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Full-screen interactive map of a ride with its speed line (Fase 19), opened from the map of a history card. */
@Composable
fun ActivityMapDetailRoute(
    activityId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivityMapDetailViewModel = koinViewModel(key = "activityMapDetail$activityId") {
        parametersOf(activityId)
    },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mapSource by viewModel.mapSource.collectAsStateWithLifecycle()
    RouteMapDetailScreen(
        title = stringResource(R.string.history_map_title),
        route = state.points,
        speedsMps = state.speedsMps,
        mapSource = mapSource,
        regionPaths = state.regionPaths,
        onBack = onBack,
        modifier = modifier,
    )
}
