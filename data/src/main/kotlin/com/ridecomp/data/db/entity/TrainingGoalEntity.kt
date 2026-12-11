package com.ridecomp.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ridecomp.data.db.DbNames

/**
 * The active training objective of an activity profile (`training_goals`, schema v11, T16.1); deleted with
 * its profile. One row per profile (unique index).
 */
@Entity(
    tableName = DbNames.TABLE_TRAINING_GOALS,
    foreignKeys = [
        ForeignKey(
            entity = ActivityProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["activity_profile_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["activity_profile_id"], unique = true)],
)
data class TrainingGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "activity_profile_id") val activityProfileId: Long,
    /** `endurance|performance|weight_loss|event_prep`. */
    @ColumnInfo(name = "goal") val goal: String,
    @ColumnInfo(name = "event_date") val eventDate: Long?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
