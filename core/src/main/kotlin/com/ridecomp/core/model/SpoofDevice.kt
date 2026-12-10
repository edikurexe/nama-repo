package com.ridecomp.core.model

/**
 * Device metadata written to exported FIT (`file_id` + `device_info`) and GPX (`creator`) files.
 * Ported from FakeStrava's dummy device catalog (`SPOOF_DEVICES`).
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
    public const val ID_AUTO: String = "AUTO"
    public const val ID_RIDECOMP: String = "RIDECOMP"
    public const val DEFAULT_DEVICE_ID: String = ID_AUTO

    private const val FIT_SPORT_RUNNING = 1
    private const val FIT_SPORT_WALKING = 11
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
        SpoofDeviceInfo(
            ID_AUTO,
            "Otomatis Sesuai Olahraga (Sepeda: Edge 530 | Lari: FR 965 | Jalan: FR 265)",
            MANUFACTURER_GARMIN,
            4315,
            "Garmin Forerunner 965",
            "Multi",
        ),
        SpoofDeviceInfo("Garmin Edge 530", "Garmin Edge 530 (Cyclocomp Sepeda Populer)", MANUFACTURER_GARMIN, 3121, "Garmin Edge 530", "Ride"),
        SpoofDeviceInfo("Garmin Edge 540", "Garmin Edge 540 (Cyclocomp Sepeda)", MANUFACTURER_GARMIN, 4061, "Garmin Edge 540", "Ride"),
        SpoofDeviceInfo("Garmin Edge 830", "Garmin Edge 830 (Cyclocomp Sepeda Touchscreen)", MANUFACTURER_GARMIN, 3122, "Garmin Edge 830", "Ride"),
        SpoofDeviceInfo("Garmin Edge 840", "Garmin Edge 840 (Cyclocomp Sepeda)", MANUFACTURER_GARMIN, 4062, "Garmin Edge 840", "Ride"),
        SpoofDeviceInfo("Garmin Edge 1030 Plus", "Garmin Edge 1030 Plus (Cyclocomp Sepeda)", MANUFACTURER_GARMIN, 3570, "Garmin Edge 1030 Plus", "Ride"),
        SpoofDeviceInfo("Garmin Edge 1040", "Garmin Edge 1040 Solar (Cyclocomp Sepeda Flagship)", MANUFACTURER_GARMIN, 3843, "Garmin Edge 1040", "Ride"),
        SpoofDeviceInfo("Wahoo ELEMNT BOLT", "Wahoo ELEMNT BOLT (Cyclocomp Sepeda Wahoo)", MANUFACTURER_WAHOO, 21, "Wahoo ELEMNT BOLT", "Ride"),
        SpoofDeviceInfo("Garmin Forerunner 265", "Garmin Forerunner 265 (Jam Lari AMOLED Populer)", MANUFACTURER_GARMIN, 4257, "Garmin Forerunner 265", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 965", "Garmin Forerunner 965 (Jam Lari / Triathlon Flagship)", MANUFACTURER_GARMIN, 4315, "Garmin Forerunner 965", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 955", "Garmin Forerunner 955 (Jam Lari / Multisport)", MANUFACTURER_GARMIN, 4024, "Garmin Forerunner 955", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 945", "Garmin Forerunner 945 (Jam Lari / Multisport)", MANUFACTURER_GARMIN, 3113, "Garmin Forerunner 945", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 935", "Garmin Forerunner 935 (Jam Lari / Triathlon)", MANUFACTURER_GARMIN, 2691, "Garmin Forerunner 935", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 255", "Garmin Forerunner 255 (Jam Lari)", MANUFACTURER_GARMIN, 3992, "Garmin Forerunner 255", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 245 Music", "Garmin Forerunner 245 Music (Jam Lari)", MANUFACTURER_GARMIN, 3077, "Garmin Forerunner 245 Music", "Run"),
        SpoofDeviceInfo("Garmin Forerunner 165", "Garmin Forerunner 165 (Jam Lari AMOLED)", MANUFACTURER_GARMIN, 4432, "Garmin Forerunner 165", "Run"),
        SpoofDeviceInfo("Garmin Fenix 8 AMOLED", "Garmin fēnix 8 AMOLED (Jam Multisport Terbaru)", MANUFACTURER_GARMIN, 4536, "Garmin fēnix 8", "Multi"),
        SpoofDeviceInfo("Garmin Fenix 7 Pro", "Garmin fēnix 7 Pro (Jam Multisport / Trail / Jalan)", MANUFACTURER_GARMIN, 4375, "Garmin fēnix 7 Pro", "Multi"),
        SpoofDeviceInfo("Garmin Fenix 7", "Garmin fēnix 7 (Jam Multisport / Outdoor)", MANUFACTURER_GARMIN, 3906, "Garmin fēnix 7", "Multi"),
        SpoofDeviceInfo("Garmin Fenix 6 Pro", "Garmin fēnix 6 Pro (Jam Multisport / Outdoor)", MANUFACTURER_GARMIN, 3290, "Garmin fēnix 6 Pro", "Multi"),
        SpoofDeviceInfo("Garmin Fenix 5", "Garmin fēnix 5 (Jam Multisport / Jalan / Lari)", MANUFACTURER_GARMIN, 2697, "Garmin fēnix 5", "Multi"),
        SpoofDeviceInfo("Garmin Epix Pro Gen 2", "Garmin epix Pro Gen 2 (Jam Multisport AMOLED)", MANUFACTURER_GARMIN, 4313, "Garmin epix Pro (Gen 2)", "Multi"),
        SpoofDeviceInfo("Garmin Venu 3", "Garmin Venu 3 (Smartwatch Fitness / Jalan / Lari)", MANUFACTURER_GARMIN, 4260, "Garmin Venu 3", "Walk"),
        SpoofDeviceInfo("Garmin Instinct 2", "Garmin Instinct 2 (Jam Outdoor / Hiking / Jalan)", MANUFACTURER_GARMIN, 3888, "Garmin Instinct 2", "Walk"),
        RIDECOMP,
    )

    private val EDGE_530: SpoofDeviceInfo = ALL.first { it.id == "Garmin Edge 530" }
    private val FORERUNNER_965: SpoofDeviceInfo = ALL.first { it.id == "Garmin Forerunner 965" }
    private val FORERUNNER_265: SpoofDeviceInfo = ALL.first { it.id == "Garmin Forerunner 265" }

    /** Finds the stored choice entry (including [ID_AUTO] and [ID_RIDECOMP]); defaults to [ID_AUTO]. */
    public fun findOption(deviceId: String?): SpoofDeviceInfo {
        val trimmed = deviceId?.trim().orEmpty()
        return ALL.firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) ||
                it.gpxCreatorName.equals(trimmed, ignoreCase = true)
        } ?: ALL.first()
    }

    /** Resolves a concrete device profile for a given FIT sport enum (defaults to cycling → Garmin Edge 530). */
    public fun resolve(deviceId: String?, fitSport: Int = FitSportValues.SPORT_CYCLING): SpoofDeviceInfo {
        val trimmed = deviceId?.trim().orEmpty()
        if (trimmed.equals(ID_RIDECOMP, ignoreCase = true)) return RIDECOMP
        if (trimmed.isNotEmpty() && !trimmed.equals(ID_AUTO, ignoreCase = true)) {
            val matched = ALL.firstOrNull {
                it.id.equals(trimmed, ignoreCase = true) ||
                    it.gpxCreatorName.equals(trimmed, ignoreCase = true)
            }
            if (matched != null && matched.id != ID_AUTO) return matched
        }
        return when (fitSport) {
            FIT_SPORT_RUNNING -> FORERUNNER_965
            FIT_SPORT_WALKING -> FORERUNNER_265
            else -> EDGE_530
        }
    }
}
