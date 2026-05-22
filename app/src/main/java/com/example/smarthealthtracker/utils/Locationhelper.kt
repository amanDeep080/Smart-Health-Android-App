package com.example.smarthealthtracker.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import java.util.Locale

/**
 * Utility for fetching the device's last known location and
 * converting it to a human-readable address for emergency SMS.
 */
object LocationHelper {

    /**
     * Returns the last known location string or null if unavailable / permission denied.
     * Format: "Lat: 28.6139, Lon: 77.2090 (New Delhi, India)"
     */
    fun getLocationString(context: Context): String? {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location: Location? = try {
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        } catch (e: SecurityException) { null }

        return if (location != null) {
            val lat = "%.4f".format(location.latitude)
            val lon = "%.4f".format(location.longitude)
            val address = reverseGeocode(context, location.latitude, location.longitude)
            if (address != null) "Lat: $lat, Lon: $lon ($address)"
            else "Lat: $lat, Lon: $lon"
        } else null
    }

    private fun reverseGeocode(context: Context, lat: Double, lon: Double): String? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                listOfNotNull(addr.locality, addr.adminArea, addr.countryName)
                    .joinToString(", ")
            } else null
        } catch (e: Exception) { null }
    }

    /** Check whether location permission is granted. */
    fun hasLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    /** Check if GPS or network provider is enabled. */
    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
}