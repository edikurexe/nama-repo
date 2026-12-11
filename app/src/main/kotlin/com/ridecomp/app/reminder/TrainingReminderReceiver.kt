package com.ridecomp.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ridecomp.core.repository.SettingsRepository
import com.ridecomp.core.source.DispatcherProvider
import com.ridecomp.core.source.Logger
import com.ridecomp.core.usecase.GetTrainingReminderContentUseCase
import com.ridecomp.core.usecase.RearmTrainingReminderUseCase
import com.ridecomp.core.util.UnitFormatter
import com.ridecomp.core.util.runCatchingCancellable
import com.ridecomp.platform.reminder.TrainingReminderNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Fires once at the reminder time (Fase 16 §7, T16.8), shows the notification, then re-schedules
 * tomorrow's alarm (alarms do not repeat natively). Not exported; the app never sends this intent to
 * other apps.
 */
class TrainingReminderReceiver :
    BroadcastReceiver(),
    KoinComponent {
    private val loadContent: GetTrainingReminderContentUseCase by inject()
    private val rearm: RearmTrainingReminderUseCase by inject()
    private val settings: SettingsRepository by inject()
    private val dispatchers: DispatcherProvider by inject()
    private val logger: Logger by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val notifier = TrainingReminderNotifier(context.applicationContext)
        val pending = goAsync()
        CoroutineScope(dispatchers.io).launch {
            runCatchingCancellable {
                val plan = loadContent()
                val unitSystem = settings.getRideSettings().unitSystem
                notifier.show(plan, UnitFormatter(unitSystem))
                rearm()
            }.onFailure { logger.warn(TAG, it) { "Training reminder failed" } }
            pending.finish()
        }
    }

    private companion object {
        const val TAG = "TrainingReminderReceiver"
    }
}
