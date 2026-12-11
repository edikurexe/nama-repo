package com.ridecomp.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.ridecomp.data.db.DbNames
import com.ridecomp.data.db.entity.DailyPlanEntity

/** One recommended day per profile per date (`daily_plans`, T16.1/T16.3); unique on the pair. */
@Dao
interface DailyPlanDao {
    @Query(
        "SELECT * FROM ${DbNames.TABLE_DAILY_PLANS} WHERE activity_profile_id = :activityProfileId " +
            "AND date_epoch_day = :dateEpochDay",
    )
    suspend fun get(activityProfileId: Long, dateEpochDay: Int): DailyPlanEntity?

    @Insert
    suspend fun insert(plan: DailyPlanEntity): Long

    @Update
    suspend fun update(plan: DailyPlanEntity)
}
