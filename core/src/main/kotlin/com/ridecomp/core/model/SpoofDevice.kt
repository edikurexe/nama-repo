package com.ridecomp.core.model

/**
 * Device metadata written to exported FIT (`file_id` + `device_info`) and GPX (`creator`) files.
 * Ported from FakeStrava's dummy device catalog (`SPOOF_DEVICES`), tailored for RideComp cycling.
 */
public data class SpoofDeviceInfo(
    val id: String,
    val displayLabel: String,
    val manufacturerId: Int,
    val productId: Int,
    val gpxCreatorName: String,
    val category: String,
    val isSpoofed: Boolean = true,
)

/** Built-in dummy device profiles for FIT/GPX export and Strava uploads. */
public object SpoofDevices {
    public const val ID_RIDECOMP: String = "RIDECOMP"
    public const val DEFAULT_DEVICE_ID: String = "Garmin Edge 530"

    private const val MANUFACTURER_GARMIN = 1
    private const val MANUFACTURER_WAHOO = 32
    private const val MANUFACTURER_DEVELOPMENT = 255
    private const val PRODUCT_RIDECOMP = 1

    public val RIDECOMP: SpoofDeviceInfo = SpoofDeviceInfo(
        id = ID_RIDECOMP,
        displayLabel = "RideComp (Asli / Tanpa Dummy Device)",
        manufacturerId = MANUFACTURER_DEVELOPMENT,
        productId = PRODUCT_RIDECOMP,
        gpxCreatorName = "RideComp",
        category = "Default",
        isSpoofed = false,
    )

    public val ALL: List<SpoofDeviceInfo> = listOf(
        SpoofDeviceInfo("Garmin Edge 530", "Garmin Edge 530 (Cyclocomp Populer)", MANUFACTURER_GARMIN, 3121, "Garmin Edge 530", "Cyclocomp"),
        SpoofDeviceInfo("Garmin Edge 540", "Garmin Edge 540 (Cyclocomp)", MANUFACTURER_GARMIN, 4061, "Garmin Edge 540", "Cyclocomp"),
        SpoofDeviceInfo("Garmin Edge 830", "Garmin Edge 830 (Cyclocomp Touchscreen)", MANUFACTURER_GARMIN, 3122, "Garmin Edge 830", "Cyclocomp"),
        SpoofDeviceInfo("Garmin Edge 840", "Garmin Edge 840 (Cyclocomp)", MANUFACTURER_GARMIN, 4062, "Garmin Edge 840", "Cyclocomp"),
        SpoofDeviceInfo("Garmin Edge 1030 Plus", "Garmin Edge 1030 Plus (Cyclocomp)", MANUFACTURER_GARMIN, 3570, "Garmin Edge 1030 Plus", "Cyclocomp"),
        SpoofDeviceInfo("Garmin Edge 1040", "Garmin Edge 1040 Solar (Cyclocomp Flagship)", MANUFACTURER_GARMIN, 3843, "Garmin Edge 1040", "Cyclocomp"),
        SpoofDeviceInfo("Wahoo ELEMNT BOLT", "Wahoo ELEMNT BOLT (Cyclocomp Wahoo)", MANUFACTURER_WAHOO, 21, "Wahoo ELEMNT BOLT", "Cyclocomp"),
        SpoofDeviceInfo("Garmin Fenix 8 AMOLED", "Garmin fēnix 8 AMOLED (Multisport Terbaru)", MANUFACTURER_GARMIN, 4536, "Garmin fēnix 8", "Multisport"),
        SpoofDeviceInfo("Garmin Fenix 7 Pro", "Garmin fēnix 7 Pro (Multisport / Outdoor)", MANUFACTURER_GARMIN, 4375, "Garmin fēnix 7 Pro", "Multisport"),
        SpoofDeviceInfo("Garmin Fenix 7", "Garmin fēnix 7 (Multisport / Outdoor)", MANUFACTURER_GARMIN, 3906, "Garmin fēnix 7", "Multisport"),
        SpoofDeviceInfo("Garmin Fenix 6 Pro", "Garmin fēnix 6 Pro (Multisport / Outdoor)", MANUFACTURER_GARMIN, 3290, "Garmin fēnix 6 Pro", "Multisport"),
        SpoofDeviceInfo("Garmin Fenix 5", "Garmin fēnix 5 (Multisport)", MANUFACTURER_GARMIN, 2697, "Garmin fēnix 5", "Multisport"),
        SpoofDeviceInfo("Garmin Epix Pro Gen 2", "Garmin epix Pro Gen 2 (Multisport AMOLED)", MANUFACTURER_GARMIN, 4313, "Garmin epix Pro (Gen 2)", "Multisport"),
        SpoofDeviceInfo("Garmin Forerunner 965", "Garmin Forerunner 965 (Triathlon Flagship)", MANUFACTURER_GARMIN, 4315, "Garmin Forerunner 965", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 955", "Garmin Forerunner 955 (Multisport)", MANUFACTURER_GARMIN, 4024, "Garmin Forerunner 955", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 945", "Garmin Forerunner 945 (Multisport)", MANUFACTURER_GARMIN, 3113, "Garmin Forerunner 945", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 935", "Garmin Forerunner 935 (Triathlon)", MANUFACTURER_GARMIN, 2691, "Garmin Forerunner 935", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 265", "Garmin Forerunner 265 (AMOLED)", MANUFACTURER_GARMIN, 4257, "Garmin Forerunner 265", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 255", "Garmin Forerunner 255", MANUFACTURER_GARMIN, 3992, "Garmin Forerunner 255", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 245 Music", "Garmin Forerunner 245 Music", MANUFACTURER_GARMIN, 3077, "Garmin Forerunner 245 Music", "Smartwatch"),
        SpoofDeviceInfo("Garmin Forerunner 165", "Garmin Forerunner 165 (AMOLED)", MANUFACTURER_GARMIN, 4432, "Garmin Forerunner 165", "Smartwatch"),
        SpoofDeviceInfo("Garmin Venu 3", "Garmin Venu 3 (Smartwatch Fitness)", MANUFACTURER_GARMIN, 4260, "Garmin Venu 3", "Smartwatch"),
        SpoofDeviceInfo("Garmin Instinct 2", "Garmin Instinct 2 (Outdoor)", MANUFACTURER_GARMIN, 3888, "Garmin Instinct 2", "Smartwatch"),
        RIDECOMP,
    )

    private val DEFAULT_DEVICE: SpoofDeviceInfo = ALL.first { it.id == DEFAULT_DEVICE_ID }

    /** Finds the stored choice entry; unknown or legacy `AUTO` falls back to [DEFAULT_DEVICE_ID]. */
    public fun findOption(deviceId: String?): SpoofDeviceInfo {
        val trimmed = deviceId?.trim().orEmpty()
        return ALL.firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) ||
                it.gpxCreatorName.equals(trimmed, ignoreCase = true)
        } ?: DEFAULT_DEVICE
    }

    /** Resolves a concrete device profile (legacy `AUTO` or blank resolves to Garmin Edge 530). */
    public fun resolve(deviceId: String?, @Suppress("UNUSED_PARAMETER") fitSport: Int = FitSportValues.SPORT_CYCLING): SpoofDeviceInfo {
        val trimmed = deviceId?.trim().orEmpty()
        if (trimmed.equals(ID_RIDECOMP, ignoreCase = true)) return RIDECOMP
        if (trimmed.isEmpty()) return DEFAULT_DEVICE
        return ALL.firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) ||
                it.gpxCreatorName.equals(trimmed, ignoreCase = true)
        } ?: DEFAULT_DEVICE
    }
}
