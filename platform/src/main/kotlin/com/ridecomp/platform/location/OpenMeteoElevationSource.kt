package com.ridecomp.platform.location

import com.ridecomp.core.config.DemConfig
import com.ridecomp.core.source.DemLookupError
import com.ridecomp.core.source.DispatcherProvider
import com.ridecomp.core.source.ElevationDemSource
import com.ridecomp.core.source.ElevationQueryPoint
import com.ridecomp.core.source.Logger
import com.ridecomp.core.util.Outcome
import com.ridecomp.core.util.asFailure
import com.ridecomp.core.util.asSuccess
import com.ridecomp.platform.system.TrafficTags
import com.ridecomp.platform.system.withTrafficTag
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.URL
import java.net.UnknownHostException
import java.nio.charset.StandardCharsets
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/**
 * Fetches ground elevation (Copernicus DEM) from Open-Meteo over HTTPS (no API key, no account).
 * Coordinates are never logged (SEC-LOG). Responses are size-limited and validated as untrusted input.
 */
class OpenMeteoElevationSource(
    private val dispatchers: DispatcherProvider,
    private val logger: Logger,
) : ElevationDemSource {
    override suspend fun elevationsM(
        points: List<ElevationQueryPoint>,
    ): Outcome<List<Double?>, DemLookupError> {
        if (points.isEmpty()) return emptyList<Double?>().asSuccess()
        return withContext(dispatchers.io) {
            withTrafficTag(TrafficTags.ELEVATION_DEM) { fetch(points) }
        }
    }

    private fun fetch(points: List<ElevationQueryPoint>): Outcome<List<Double?>, DemLookupError> {
        val connection = URL(buildUrl(points)).openConnection() as HttpsURLConnection
        return try {
            connection.apply {
                connectTimeout = DemConfig.CONNECT_TIMEOUT_MS
                readTimeout = DemConfig.READ_TIMEOUT_MS
                instanceFollowRedirects = false
                setRequestProperty(ACCEPT, APPLICATION_JSON)
            }
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val body = connection.inputStream.readLimited()
                    ?: return DemLookupError.INVALID_RESPONSE.asFailure()
                parseResponse(body, points.size)
            } else {
                logger.warn(TAG) { "DEM service replied ${connection.responseCode}" }
                DemLookupError.NETWORK.asFailure()
            }
        } catch (error: UnknownHostException) {
            logger.warn(TAG, error) { "DEM lookup offline" }
            DemLookupError.OFFLINE.asFailure()
        } catch (error: ConnectException) {
            logger.warn(TAG, error) { "DEM lookup unreachable" }
            DemLookupError.OFFLINE.asFailure()
        } catch (error: IOException) {
            logger.warn(TAG, error) { "DEM lookup failed" }
            DemLookupError.NETWORK.asFailure()
        } finally {
            connection.disconnect()
        }
    }

    private fun buildUrl(points: List<ElevationQueryPoint>): String {
        val latitudes = points.joinToString(",") { formatCoord(it.latDeg) }
        val longitudes = points.joinToString(",") { formatCoord(it.lonDeg) }
        return "${DemConfig.API_BASE_URL}?latitude=$latitudes&longitude=$longitudes"
    }

    private fun formatCoord(value: Double): String = String.format(Locale.US, COORD_FORMAT, value)

    private fun parseResponse(json: String, expectedCount: Int): Outcome<List<Double?>, DemLookupError> = try {
        val array = JSONObject(json).getJSONArray(KEY_ELEVATION)
        if (array.length() != expectedCount) {
            logger.warn(TAG) { "DEM count mismatch: got ${array.length()}, expected $expectedCount" }
            DemLookupError.INVALID_RESPONSE.asFailure()
        } else {
            val values = (0 until expectedCount).map { index ->
                if (array.isNull(index)) {
                    null
                } else {
                    val value = array.optDouble(index, Double.NaN)
                    val isValid = value.isFinite() &&
                        value in DemConfig.MIN_VALID_ELEVATION_M..DemConfig.MAX_VALID_ELEVATION_M
                    value.takeIf { isValid }
                }
            }
            values.asSuccess()
        }
    } catch (error: JSONException) {
        logger.warn(TAG, error) { "Unreadable DEM response" }
        DemLookupError.INVALID_RESPONSE.asFailure()
    }

    private fun InputStream.readLimited(): String? = use { input ->
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(BUFFER_BYTES)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            out.write(buffer, 0, read)
            if (out.size() > DemConfig.MAX_RESPONSE_BYTES) return null
        }
        out.toString(StandardCharsets.UTF_8.name())
    }

    private companion object {
        const val TAG = "ElevationDem"
        const val ACCEPT = "Accept"
        const val APPLICATION_JSON = "application/json"
        const val KEY_ELEVATION = "elevation"
        const val COORD_FORMAT = "%.5f"
        const val BUFFER_BYTES = 8 * 1024
    }
}
