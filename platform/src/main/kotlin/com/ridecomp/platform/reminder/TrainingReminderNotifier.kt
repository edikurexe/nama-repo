package com.ridecomp.platform.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import com.ridecomp.core.config.Units
import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.TrainingDayType
import com.ridecomp.core.util.UnitFormatter
import com.ridecomp.platform.R

/**
 * The daily training reminder notification (Fase 16 §7): a one-line summary of today's recommendation,
 * separate from the silent `ride_recording` channel so it can alert normally.
 */
class TrainingReminderNotifier(private val context: Context) {
    private val manager: NotificationManager? = context.getSystemService(NotificationManager::class.java)

    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_training_reminder),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_training_reminder_description)
        }
        manager?.createNotificationChannel(channel)
    }

    fun show(plan: DailyPlan?, formatter: UnitFormatter) {
        createChannel()
        val notification = build(plan, formatter)
        manager?.notify(NOTIFICATION_ID, notification)
    }

    private fun build(plan: DailyPlan?, formatter: UnitFormatter): Notification =
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_ride)
            .setContentTitle(context.getString(R.string.notification_title_training_reminder))
            .setContentText(body(plan, formatter))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openAppIntent())
            .build()

    private fun body(plan: DailyPlan?, formatter: UnitFormatter): String = when {
        plan == null -> context.getString(R.string.notification_body_training_no_plan)
        plan.dayType == TrainingDayType.REST -> context.getString(R.string.notification_body_training_rest)
        else -> context.getString(
            R.string.notification_body_training_session,
            formatter.duration(plan.targetDurationS * Units.MS_PER_SECOND),
        )
    }

    /** Opens the app's launcher activity; explicit and immutable (SEC-PLT-02). */
    private fun openAppIntent(): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        return PendingIntent.getActivity(
            context,
            0,
            launch,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    companion object {
        const val CHANNEL_ID = "training_reminder"
        const val NOTIFICATION_ID = 2_001
    }
}
