package com.ridecomp.data.repository

import com.ridecomp.core.model.TrainingGoal
import com.ridecomp.core.model.TrainingGoalType
import com.ridecomp.core.repository.TrainingGoalRepository
import com.ridecomp.data.db.dao.TrainingGoalDao
import com.ridecomp.data.db.entity.TrainingGoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room implementation of [TrainingGoalRepository]; one row per `activity_profile_id` (unique index). */
class TrainingGoalRepositoryImpl(private val dao: TrainingGoalDao) : TrainingGoalRepository {
    override suspend fun get(activityProfileId: Long): TrainingGoal? = dao.get(activityProfileId)?.toDomain()

    override fun observe(activityProfileId: Long): Flow<TrainingGoal?> =
        dao.observe(activityProfileId).map { it?.toDomain() }

    override suspend fun set(goal: TrainingGoal) {
        val existing = dao.get(goal.activityProfileId)
        val entity = goal.toEntity(id = existing?.id ?: 0)
        if (existing == null) dao.insert(entity) else dao.update(entity)
    }

    private fun TrainingGoalEntity.toDomain() = TrainingGoal(
        activityProfileId = activityProfileId,
        goal = TrainingGoalType.valueOf(goal.uppercase()),
        eventDateEpochMs = eventDate,
        updatedAtMs = updatedAt,
    )

    private fun TrainingGoal.toEntity(id: Long) = TrainingGoalEntity(
        id = id,
        activityProfileId = activityProfileId,
        goal = goal.name.lowercase(),
        eventDate = eventDateEpochMs,
        updatedAt = updatedAtMs,
    )
}
