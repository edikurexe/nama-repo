package com.ridecomp.data.repository

import com.ridecomp.core.model.Activity
import com.ridecomp.core.repository.ActivityDayRepository
import com.ridecomp.data.db.dao.ActivityDao
import com.ridecomp.data.mapper.toDomain

/** Room implementation of [ActivityDayRepository] (T16.4), kept apart from `ActivityRepository` (TooManyFunctions). */
class ActivityDayRepositoryImpl(private val activityDao: ActivityDao) : ActivityDayRepository {
    override suspend fun finishedOnDate(profileId: Long, dayStartMs: Long, dayEndMs: Long): List<Activity> =
        activityDao.getFinishedOnDate(profileId, dayStartMs, dayEndMs).mapNotNull { it.toDomain() }
}
