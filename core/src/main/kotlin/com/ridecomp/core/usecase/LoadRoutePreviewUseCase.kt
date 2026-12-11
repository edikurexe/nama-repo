package com.ridecomp.core.usecase

import com.ridecomp.core.config.ActivityConfig
import com.ridecomp.core.repository.ActivityRoutePreviewRepository
import com.ridecomp.core.repository.RoutePoint

/**
 * Loads a ride's track-sketch thumbnail line (history/route cards, Fase 18 lanjutan): a handful of
 * points, never the full track — the repository aggregates in the database, so a scrolling list of
 * cards never downsamples a whole ride in app memory per row (DATA-04).
 */
public class LoadRoutePreviewUseCase(private val repository: ActivityRoutePreviewRepository) {
    public suspend operator fun invoke(
        activityId: Long,
        maxPoints: Int = ActivityConfig.ROUTE_PREVIEW_MAX_POINTS,
    ): List<RoutePoint> = repository.getRoutePreview(activityId, maxPoints)
}
