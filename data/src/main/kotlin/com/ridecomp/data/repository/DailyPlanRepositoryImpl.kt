package com.ridecomp.data.repository

import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.PlanReason
import com.ridecomp.core.engine.training.TrainingDayType
import com.ridecomp.core.repository.DailyPlanRepository
import com.ridecomp.data.db.dao.DailyPlanDao
import com.ridecomp.data.db.entity.DailyPlanEntity
import java.time.LocalDate

/** Room implementation of [DailyPlanRepository]; one row per `activity_profile_id` + `date_epoch_day`. */
class DailyPlanRepositoryImpl(private val dao: DailyPlanDao) : DailyPlanRepository {
    override suspend fun get(activityProfileId: Long, date: LocalDate): DailyPlan? =
        dao.get(activityProfileId, date.toEpochDay().toInt())?.toDomain()

    override suspend fun save(plan: DailyPlan) {
        val dateEpochDay = plan.date.toEpochDay().toInt()
        val existing = dao.get(plan.activityProfileId, dateEpochDay)
        val entity = plan.toEntity(id = existing?.id ?: 0, dateEpochDay = dateEpochDay)
        if (existing == null) dao.insert(entity) else dao.update(entity)
    }

    private fun DailyPlanEntity.toDomain() = DailyPlan(
        activityProfileId = activityProfileId,
        date = LocalDate.ofEpochDay(dateEpochDay.toLong()),
        dayType = TrainingDayType.valueOf(dayType.uppercase()),
        targetDurationS = targetDurationS,
        reason = PlanReason.fromStorage(reason),
        generatedAtMs = generatedAt,
    )

    private fun DailyPlan.toEntity(id: Long, dateEpochDay: Int) = DailyPlanEntity(
        id = id,
        activityProfileId = activityProfileId,
        dateEpochDay = dateEpochDay,
        dayType = dayType.name.lowercase(),
        targetDurationS = targetDurationS,
        reason = reason?.storageValue,
        generatedAt = generatedAtMs,
    )
}
