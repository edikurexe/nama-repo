package com.ridecomp.core.usecase

import com.ridecomp.core.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/** Observes the selected dummy export device ID (`AUTO`, `Garmin Edge 530`, `RIDECOMP`, etc.). */
public class ObserveSpoofDeviceUseCase(private val settings: SettingsRepository) {
    public operator fun invoke(): Flow<String> = settings.observeSpoofDeviceId()
}

/** Saves the chosen dummy export device ID for FIT/GPX export and Strava uploads. */
public class SetSpoofDeviceUseCase(private val settings: SettingsRepository) {
    public suspend operator fun invoke(deviceId: String) {
        settings.setSpoofDeviceId(deviceId)
    }
}
