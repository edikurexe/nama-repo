package com.ridecomp.platform.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.ridecomp.core.source.Clock
import com.ridecomp.core.source.TrainingReminderScheduler
import java.util.Calendar

/**
 * Alarm for the daily training reminder (Fase 16 §7). Documented exception to BAT-05
 * (09-RELIABILITY-RULES §3): a single user-opted-in local alarm, not a periodic background sync. The
 * receiver that fires it re-schedules the next day (no native daily-repeat for alarms).
 *
 * Uses `setAndAllowWhileIdle` (inexact: may fire a few minutes late in Doze), not
 * `setExactAndAllowWhileIdle`, so no `SCHEDULE_EXACT_ALARM`/"Alarms & reminders" permission is needed
 * (API 31+ gates the exact variant behind that extra permission and a settings redirect, D-165).
 */
class AlarmManagerTrainingReminderScheduler(private val context: Context, private val clock: Clock) :
    TrainingReminderScheduler {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(hour: Int, minute: Int) {
        val triggerAtMs = nextOccurrenceMs(hour, minute)
        alarmManager?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent())
    }

    override fun cancel() {
        alarmManager?.cancel(pendingIntent())
    }

    private fun nextOccurrenceMs(hour: Int, minute: Int): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = clock.nowMs()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= clock.nowMs()) calendar.add(Calendar.DAY_OF_YEAR, 1)
        return calendar.timeInMillis
    }

    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(ACTION_TRAINING_REMINDER).setPackage(context.packageName),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        /** Matches the `<intent-filter>` of `TrainingReminderReceiver` (`:app`, T16.8): :platform has no
         * Koin and cannot reference that class directly (ARCH-02), so the two are wired by this action. */
        const val ACTION_TRAINING_REMINDER = "com.ridecomp.action.TRAINING_REMINDER"
        private const val REQUEST_CODE = 3_001
    }
}
