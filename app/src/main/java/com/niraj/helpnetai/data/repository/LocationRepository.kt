package com.niraj.helpnetai.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.*
import java.io.IOException
import java.util.Locale

class LocationRepository(context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val geocoder: Geocoder = Geocoder(context, Locale.getDefault())

    private var locationCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(5000)
            .build()

        fusedLocationClient.getCurrentLocation(request, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    onSuccess(location)
                } else {
                    onFailure(Exception("Unable to get current location"))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    onSuccess(location)
                } else {
                    // Fallback to current location
                    getCurrentLocation(onSuccess, onFailure)
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates(
        intervalMs: Long = 5000,
        onLocationUpdate: (Location) -> Unit
    ) {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMs)
            .setMinUpdateIntervalMillis(intervalMs / 2)
            .setWaitForAccurateLocation(true)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { onLocationUpdate(it) }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
            locationCallback = null
        }
    }

    fun getAddressFromLocation(location: Location): String {
        return try {
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val parts = mutableListOf<String>()
                address.subLocality?.let { parts.add(it) }
                    ?: address.locality?.let { parts.add(it) }
                address.adminArea?.let { parts.add(it) }
                if (parts.isEmpty()) {
                    "${location.latitude}, ${location.longitude}"
                } else {
                    parts.joinToString(", ")
                }
            } else {
                "${location.latitude}, ${location.longitude}"
            }
        } catch (e: IOException) {
            "${location.latitude}, ${location.longitude}"
        }
    }
}
