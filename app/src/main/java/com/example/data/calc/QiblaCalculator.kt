package com.example.data.calc

import com.example.data.model.IndonesiaCities
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object QiblaCalculator {
    // Ka'bah exact coordinates (Masjidil Haram, Makkah)
    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206

    /**
     * Returns true great-circle initial bearing from (latitude, longitude) to Ka'bah in [0, 360).
     * Measured clockwise from True North (0°=N, 90°=E, 180°=S, 270°=W).
     */
    fun calculateBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LON)

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun calculateDistanceKm(latitude: Double, longitude: Double): Double {
        return IndonesiaCities.haversineKm(latitude, longitude, KAABA_LAT, KAABA_LON)
    }

    fun cardinalDirection(bearingDeg: Double): String {
        val norm = ((bearingDeg % 360.0) + 360.0) % 360.0
        return when {
            norm < 22.5 || norm >= 337.5 -> "Utara"
            norm < 67.5 -> "Timur Laut"
            norm < 112.5 -> "Timur"
            norm < 157.5 -> "Tenggara"
            norm < 202.5 -> "Selatan"
            norm < 247.5 -> "Barat Daya"
            norm < 292.5 -> "Barat"
            else -> "Barat Laut"
        }
    }
}
