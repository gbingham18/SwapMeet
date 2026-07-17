package com.grantbingham.swapmeet.data

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class GeocodingResult(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
)

class GeocodingRepository {

    suspend fun geocode(context: Context, locationName: String): GeocodingResult? =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val results = geocoder.getFromLocationName(locationName, 1)
                val address = results?.firstOrNull() ?: return@withContext null
                GeocodingResult(
                    latitude = address.latitude,
                    longitude = address.longitude,
                    displayName = buildDisplayName(address),
                )
            } catch (_: Exception) {
                null
            }
        }

    suspend fun searchLocations(context: Context, query: String): List<GeocodingResult> =
        withContext(Dispatchers.IO) {
            if (query.length < 2) return@withContext emptyList()
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val results = geocoder.getFromLocationName(query, 5)
                results?.mapNotNull { address ->
                    if (address.hasLatitude() && address.hasLongitude()) {
                        GeocodingResult(
                            latitude = address.latitude,
                            longitude = address.longitude,
                            displayName = buildDisplayName(address),
                        )
                    } else {
                        null
                    }
                } ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }

    private fun buildDisplayName(address: android.location.Address): String {
        val parts = listOfNotNull(
            address.locality,
            address.adminArea,
        )
        return if (parts.isNotEmpty()) parts.joinToString(", ") else address.getAddressLine(0) ?: ""
    }

    companion object {
        fun distanceMiles(
            lat1: Double, lon1: Double,
            lat2: Double, lon2: Double,
        ): Double {
            val earthRadiusMiles = 3958.8
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
            val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
            return earthRadiusMiles * c
        }
    }
}
