package com.ridecomp.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ridecomp.data.db.DbNames

/**
 * The recommended training day of an activity profile for one calendar day (`daily_plans`, schema v11,
 * T16.1); deleted with its profile. One row per day per profile (unique index), re-generated whenever a
 * ride is saved or deleted (12-FEATURE-SPECS §10).
 */
@Entity(
    tableName = DbNames.TABLE_DAILY_PLANS,
    foreignKeys = [
        ForeignKey(
            entity = ActivityProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["activity_profile_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["date_epoch_day", "activity_profile_id"], unique = true),
        Index(value = ["activity_profile_id"]),
    ],
)
data class DailyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "activity_profile_id") val activityProfileId: Long,
    @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Int,
    /** `rest|easy|tempo|interval`. */
    @ColumnInfo(name = "day_type") val dayType: String,
    @ColumnInfo(name = "target_duration_s") val targetDurationS: Int,
    @ColumnInfo(name = "reason") val reason: String?,
    @ColumnInfo(name = "generated_at") val generatedAt: Long,
)
