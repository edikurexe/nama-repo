package com.ridecomp.data.repository

import com.ridecomp.core.model.AppTheme
import com.ridecomp.core.model.DataPagesLayout
import com.ridecomp.core.model.RideSettings
import com.ridecomp.core.model.RiderProfile
import com.ridecomp.core.model.SpoofDevices
import com.ridecomp.core.model.TrainingReminderSettings
import com.ridecomp.core.repository.ProfileRepository
import com.ridecomp.core.repository.SettingsRepository
import com.ridecomp.data.db.dao.ProfileDao
import com.ridecomp.data.db.dao.SettingsDao
import com.ridecomp.data.db.entity.SettingEntity
import com.ridecomp.data.json.DataPagesJson
import com.ridecomp.data.mapper.SettingsKeys
import com.ridecomp.data.mapper.toDbValue
import com.ridecomp.data.mapper.toDomain
import com.ridecomp.data.mapper.toEntities
import com.ridecomp.data.mapper.toEntity
import com.ridecomp.data.mapper.toEnumOrNull
import com.ridecomp.data.mapper.toRideSettings
import com.ridecomp.data.mapper.toTrainingReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Room implementation of [ProfileRepository]. */
class ProfileRepositoryImpl(private val dao: ProfileDao) : ProfileRepository {
    override fun observe(): Flow<RiderProfile> = dao.observe().map { it?.toDomain() ?: RiderProfile() }

    override suspend fun get(): RiderProfile = dao.get()?.toDomain() ?: RiderProfile()

    override suspend fun save(profile: RiderProfile) {
        dao.upsert(profile.toEntity())
    }

    override suspend fun hasProfile(): Boolean = dao.get() != null

    override fun observeHasProfile(): Flow<Boolean> = dao.observe().map { it != null }.distinctUntilChanged()
}

/** Room implementation of [SettingsRepository] on the key-value `settings` table (decision D-11). */
class SettingsRepositoryImpl(private val dao: SettingsDao) : SettingsRepository {
    override fun observeRideSettings(): Flow<RideSettings> =
        dao.observeAll().map { it.toRideSettings() }.distinctUntilChanged()

    override suspend fun getRideSettings(): RideSettings = dao.getAll().toRideSettings()

    override suspend fun saveRideSettings(settings: RideSettings) {
        dao.upsertAll(settings.toEntities())
    }

    override fun observeOnboardingDone(): Flow<Boolean> =
        dao.observe(SettingsKeys.ONBOARDING_DONE).map { it.toBoolean() }.distinctUntilChanged()

    override suspend fun setOnboardingDone() {
        dao.upsert(SettingEntity(SettingsKeys.ONBOARDING_DONE, true.toString()))
    }

    override fun observeDataPages(): Flow<DataPagesLayout?> =
        dao.observe(SettingsKeys.DATA_PAGES).map { json -> json?.let(DataPagesJson::decode) }.distinctUntilChanged()

    override fun observeTheme(): Flow<AppTheme> =
        dao.observe(SettingsKeys.THEME).map { it?.toEnumOrNull<AppTheme>() ?: AppTheme.DEFAULT }.distinctUntilChanged()

    override suspend fun setTheme(theme: AppTheme) {
        dao.upsert(SettingEntity(SettingsKeys.THEME, theme.toDbValue()))
    }

    override fun observeMapCacheFilled(): Flow<Boolean> =
        dao.observe(SettingsKeys.MAP_CACHE_FILLED).map { it.toBoolean() }.distinctUntilChanged()

    override suspend fun setMapCacheFilled(isFilled: Boolean) {
        dao.upsert(SettingEntity(SettingsKeys.MAP_CACHE_FILLED, isFilled.toString()))
    }

    override suspend fun saveDataPages(layout: DataPagesLayout?) {
        if (layout == null) {
            dao.delete(SettingsKeys.DATA_PAGES)
        } else {
            dao.upsert(SettingEntity(SettingsKeys.DATA_PAGES, DataPagesJson.encode(layout)))
        }
    }

    override fun observeSpoofDeviceId(): Flow<String> = dao.observe(SettingsKeys.SPOOF_DEVICE_ID)
        .map { it?.takeIf(String::isNotBlank) ?: SpoofDevices.DEFAULT_DEVICE_ID }
        .distinctUntilChanged()

    override suspend fun getSpoofDeviceId(): String =
        dao.get(SettingsKeys.SPOOF_DEVICE_ID)?.takeIf(String::isNotBlank) ?: SpoofDevices.DEFAULT_DEVICE_ID

    override suspend fun setSpoofDeviceId(deviceId: String) {
        val value = deviceId.trim().ifEmpty { SpoofDevices.DEFAULT_DEVICE_ID }
        dao.upsert(SettingEntity(SettingsKeys.SPOOF_DEVICE_ID, value))
    }

    override suspend fun isElevationDemCorrected(activityId: Long): Boolean =
        activityId in parseDemCorrectedIds(dao.get(SettingsKeys.DEM_CORRECTED_ACTIVITY_IDS))

    override suspend fun markElevationDemCorrected(activityId: Long) {
        val ids = parseDemCorrectedIds(dao.get(SettingsKeys.DEM_CORRECTED_ACTIVITY_IDS)).toMutableList()
        if (activityId !in ids) {
            ids += activityId
            val bounded = if (ids.size > MAX_DEM_CORRECTED_IDS) ids.takeLast(MAX_DEM_CORRECTED_IDS) else ids
            dao.upsert(SettingEntity(SettingsKeys.DEM_CORRECTED_ACTIVITY_IDS, bounded.joinToString(",")))
        }
    }

    override fun observeTrainingReminder(): Flow<TrainingReminderSettings> =
        dao.observeAll().map { it.toTrainingReminderSettings() }.distinctUntilChanged()

    override suspend fun getTrainingReminder(): TrainingReminderSettings = dao.getAll().toTrainingReminderSettings()

    override suspend fun saveTrainingReminder(settings: TrainingReminderSettings) {
        dao.upsertAll(settings.toEntities())
    }

    private fun parseDemCorrectedIds(raw: String?): List<Long> = raw
        ?.split(",")
        ?.mapNotNull { it.trim().toLongOrNull() }
        .orEmpty()

    private companion object {
        const val MAX_DEM_CORRECTED_IDS = 1_000
    }
}
