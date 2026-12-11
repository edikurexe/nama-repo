package com.ridecomp.data.repository

import com.ridecomp.core.config.Units
import com.ridecomp.core.repository.ActivityRoutePreviewRepository
import com.ridecomp.core.repository.RoutePoint
import com.ridecomp.data.db.dao.TrackPointDao
import kotlin.math.ceil

/** Room implementation of [ActivityRoutePreviewRepository], kept apart from `ActivityRepository`
 * (TooManyFunctions). */
class ActivityRoutePreviewRepositoryImpl(private val trackPointDao: TrackPointDao) : ActivityRoutePreviewRepository {
    override suspend fun getRoutePreview(activityId: Long, maxPoints: Int): List<RoutePoint> {
        val count = trackPointDao.count(activityId)
        if (count == 0) return emptyList()
        // ~1 sample/second (05-DATA-MODEL §1): the count approximates the ride's duration in seconds.
        val bucketMs = ceil(count.toDouble() / maxPoints).toLong().coerceAtLeast(1) * Units.MS_PER_SECOND
        return trackPointDao.getRoutePreview(activityId, bucketMs).map { RoutePoint(it.lat, it.lon) }
    }
}
