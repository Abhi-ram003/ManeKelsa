package com.manekelsa.app.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Worker(
    val id: String = "",
    val name: String = "",
    val skill: String = "",
    val rate: Int = 0,
    val phone: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val available: Boolean = false,
    val ratingCount: Int = 0,
    val imageUrl: String = "",
    val distanceKm: Double? = null
) : Parcelable
