package com.ridecomp.core.source

import com.ridecomp.core.util.Outcome

/** Geographic coordinate for a DEM elevation lookup. */
public data class ElevationQueryPoint(val latDeg: Double, val lonDeg: Double)

/** Why a DEM elevation lookup failed. */
public enum class DemLookupError { OFFLINE, NETWORK, INVALID_RESPONSE }

/**
 * Looks up ground elevation (meters above sea level) for GPS coordinates from a Digital Elevation
 * Model service. Implemented in :platform (ARCH-03).
 */
public interface ElevationDemSource {
    /**
     * Returns one elevation in meters per input point (null when a point has no DEM value, e.g. ocean).
     * Never throws for network errors; returns [Outcome.Failure] instead.
     */
    public suspend fun elevationsM(points: List<ElevationQueryPoint>): Outcome<List<Double?>, DemLookupError>
}
