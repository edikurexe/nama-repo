package com.ridecomp.core.engine.export

import com.ridecomp.core.engine.export.FitBaseType.ENUM
import com.ridecomp.core.engine.export.FitBaseType.SINT32
import com.ridecomp.core.engine.export.FitBaseType.SINT8
import com.ridecomp.core.engine.export.FitBaseType.UINT16
import com.ridecomp.core.engine.export.FitBaseType.UINT32
import com.ridecomp.core.engine.export.FitBaseType.UINT32Z
import com.ridecomp.core.engine.export.FitBaseType.UINT8

/** FIT message definitions used by [FitActivityWriter]. */
internal object FitActivityDefinitions {
    private val TS = FitField(FitProfile.Common.TIMESTAMP, UINT32)
    private val INDEX = FitField(FitProfile.Common.MESSAGE_INDEX, UINT16)
    private val EVENT_FIELD = FitField(FitProfile.Event.FIELD_EVENT, ENUM)
    private val EVENT_TYPE_FIELD = FitField(FitProfile.Event.FIELD_EVENT_TYPE, ENUM)

    val FILE_ID = FitMessageDefinition(
        0,
        FitProfile.Message.FILE_ID,
        listOf(
            FitField(FitProfile.FileId.TYPE, ENUM),
            FitField(FitProfile.FileId.MANUFACTURER, UINT16),
            FitField(FitProfile.FileId.PRODUCT, UINT16),
            FitField(FitProfile.FileId.SERIAL_NUMBER, UINT32Z),
            FitField(FitProfile.FileId.TIME_CREATED, UINT32),
        ),
    )

    val EVENT = FitMessageDefinition(1, FitProfile.Message.EVENT, listOf(TS, EVENT_FIELD, EVENT_TYPE_FIELD))

    val RECORD = FitMessageDefinition(
        2,
        FitProfile.Message.RECORD,
        listOf(
            TS,
            FitField(FitProfile.Record.POSITION_LAT, SINT32),
            FitField(FitProfile.Record.POSITION_LONG, SINT32),
            FitField(FitProfile.Record.HEART_RATE, UINT8),
            FitField(FitProfile.Record.CADENCE, UINT8),
            FitField(FitProfile.Record.DISTANCE, UINT32),
            FitField(FitProfile.Record.POWER, UINT16),
            FitField(FitProfile.Record.TEMPERATURE, SINT8),
            FitField(FitProfile.Record.ENHANCED_SPEED, UINT32),
            FitField(FitProfile.Record.ENHANCED_ALTITUDE, UINT32),
        ),
    )

    val LAP = FitMessageDefinition(
        3,
        FitProfile.Message.LAP,
        listOf(
            TS,
            INDEX,
            EVENT_FIELD,
            EVENT_TYPE_FIELD,
            FitField(FitProfile.Lap.START_TIME, UINT32),
            FitField(FitProfile.Lap.TOTAL_ELAPSED_TIME, UINT32),
            FitField(FitProfile.Lap.TOTAL_TIMER_TIME, UINT32),
            FitField(FitProfile.Lap.TOTAL_DISTANCE, UINT32),
            FitField(FitProfile.Lap.AVG_HEART_RATE, UINT8),
            FitField(FitProfile.Lap.MAX_HEART_RATE, UINT8),
            FitField(FitProfile.Lap.AVG_CADENCE, UINT8),
            FitField(FitProfile.Lap.AVG_POWER, UINT16),
            FitField(FitProfile.Lap.MAX_POWER, UINT16),
            FitField(FitProfile.Lap.TOTAL_ASCENT, UINT16),
            FitField(FitProfile.Lap.LAP_TRIGGER, ENUM),
            FitField(FitProfile.Lap.ENHANCED_AVG_SPEED, UINT32),
            FitField(FitProfile.Lap.ENHANCED_MAX_SPEED, UINT32),
        ),
    )

    val SESSION = FitMessageDefinition(
        4,
        FitProfile.Message.SESSION,
        listOf(
            TS,
            INDEX,
            EVENT_FIELD,
            EVENT_TYPE_FIELD,
            FitField(FitProfile.Session.START_TIME, UINT32),
            FitField(FitProfile.Session.SPORT, ENUM),
            FitField(FitProfile.Session.SUB_SPORT, ENUM),
            FitField(FitProfile.Session.TOTAL_ELAPSED_TIME, UINT32),
            FitField(FitProfile.Session.TOTAL_TIMER_TIME, UINT32),
            FitField(FitProfile.Session.TOTAL_DISTANCE, UINT32),
            FitField(FitProfile.Session.TOTAL_CALORIES, UINT16),
            FitField(FitProfile.Session.AVG_HEART_RATE, UINT8),
            FitField(FitProfile.Session.MAX_HEART_RATE, UINT8),
            FitField(FitProfile.Session.AVG_CADENCE, UINT8),
            FitField(FitProfile.Session.AVG_POWER, UINT16),
            FitField(FitProfile.Session.MAX_POWER, UINT16),
            FitField(FitProfile.Session.TOTAL_ASCENT, UINT16),
            FitField(FitProfile.Session.TOTAL_DESCENT, UINT16),
            FitField(FitProfile.Session.FIRST_LAP_INDEX, UINT16),
            FitField(FitProfile.Session.NUM_LAPS, UINT16),
            FitField(FitProfile.Session.NORMALIZED_POWER, UINT16),
            FitField(FitProfile.Session.ENHANCED_AVG_SPEED, UINT32),
            FitField(FitProfile.Session.ENHANCED_MAX_SPEED, UINT32),
        ),
    )

    val ACTIVITY = FitMessageDefinition(
        5,
        FitProfile.Message.ACTIVITY,
        listOf(
            TS,
            FitField(FitProfile.Activity.TOTAL_TIMER_TIME, UINT32),
            FitField(FitProfile.Activity.NUM_SESSIONS, UINT16),
            FitField(FitProfile.Activity.TYPE, ENUM),
            FitField(FitProfile.Activity.EVENT, ENUM),
            FitField(FitProfile.Activity.EVENT_TYPE, ENUM),
            FitField(FitProfile.Activity.LOCAL_TIMESTAMP, UINT32),
        ),
    )

    val FILE_CREATOR = FitMessageDefinition(
        6,
        FitProfile.Message.FILE_CREATOR,
        listOf(
            FitField(FitProfile.FileCreator.SOFTWARE_VERSION, UINT16),
            FitField(FitProfile.FileCreator.HARDWARE_VERSION, UINT8),
        ),
    )

    val DEVICE_INFO = FitMessageDefinition(
        7,
        FitProfile.Message.DEVICE_INFO,
        listOf(
            TS,
            FitField(FitProfile.DeviceInfo.SERIAL_NUMBER, UINT32Z),
            FitField(FitProfile.DeviceInfo.MANUFACTURER, UINT16),
            FitField(FitProfile.DeviceInfo.PRODUCT, UINT16),
            FitField(FitProfile.DeviceInfo.SOFTWARE_VERSION, UINT16),
            FitField(FitProfile.DeviceInfo.DEVICE_INDEX, UINT8),
            FitField(FitProfile.DeviceInfo.DEVICE_TYPE, UINT8),
            FitField(FitProfile.DeviceInfo.SOURCE_TYPE, ENUM),
        ),
    )

    val BASE_DEFINITIONS = listOf(FILE_ID, EVENT, RECORD, LAP, SESSION, ACTIVITY)
    val SPOOF_DEFINITIONS = listOf(FILE_CREATOR, DEVICE_INFO)
}
