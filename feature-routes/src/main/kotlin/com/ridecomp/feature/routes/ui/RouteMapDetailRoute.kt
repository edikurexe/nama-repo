package com.ridecomp.feature.routes.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecomp.feature.routes.R
import com.ridecomp.feature.routes.viewmodel.RouteMapDetailViewModel
import com.ridecomp.ui.map.RouteMapDetailScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Full-screen interactive map of a route (Fase 19), opened from the map of a route card. */
@Composable
fun RouteMapDetailRoute(
    routeId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RouteMapDetailViewModel = koinViewModel(key = "routeMapDetail$routeId") { parametersOf(routeId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mapSource by viewModel.mapSource.collectAsStateWithLifecycle()
    RouteMapDetailScreen(
        title = state.name ?: stringResource(R.string.route_map_description),
        route = state.points,
        mapSource = mapSource,
        regionPaths = state.regionPaths,
        onBack = onBack,
        modifier = modifier,
    )
}
