package com.manekelsa.app.util

import android.location.Location
import kotlin.math.roundToInt

object DistanceUtils {
    fun distanceKm(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Double {
        val results = FloatArray(1)
        Location.distanceBetween(fromLat, fromLng, toLat, toLng, results)
        return results[0] / 1000.0
    }

    fun formatKm(value: Double?): String {
        if (value == null) return "-- km"
        return if (value < 1) "${(value * 1000).roundToInt()} m" else String.format("%.1f km", value)
    }
}
