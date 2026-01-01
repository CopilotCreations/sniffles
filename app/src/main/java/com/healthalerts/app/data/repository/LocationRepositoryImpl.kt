package com.healthalerts.app.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.healthalerts.app.domain.model.MovementState
import com.healthalerts.app.domain.model.TimeOfDay
import com.healthalerts.app.domain.model.UserContext
import com.healthalerts.app.domain.model.UserLocation
import com.healthalerts.app.domain.repository.LocationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : LocationRepository {

    private var lastKnownLocation: UserLocation? = null

    @SuppressLint("MissingPermission")
    override fun observeLocation(): Flow<UserLocation> = callbackFlow {
        if (!hasLocationPermission()) {
            close(SecurityException("Location permission not granted"))
            return@callbackFlow
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            30_000L  // Update every 30 seconds
        ).apply {
            setMinUpdateIntervalMillis(15_000L)
            setMaxUpdateDelayMillis(60_000L)
        }.build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    val userLocation = UserLocation(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy,
                        timestamp = location.time
                    )
                    lastKnownLocation = userLocation
                    trySend(userLocation)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            callback,
            Looper.getMainLooper()
        )

        awaitClose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<UserLocation> {
        if (!hasLocationPermission()) {
            return Result.failure(SecurityException("Location permission not granted"))
        }

        return suspendCancellableCoroutine { continuation ->
            val cancellationToken = com.google.android.gms.tasks.CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    val userLocation = UserLocation(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy,
                        timestamp = location.time
                    )
                    lastKnownLocation = userLocation
                    continuation.resume(Result.success(userLocation))
                } else {
                    // Fall back to last known location
                    lastKnownLocation?.let {
                        continuation.resume(Result.success(it))
                    } ?: continuation.resume(
                        Result.failure(Exception("Unable to get location"))
                    )
                }
            }.addOnFailureListener { exception ->
                lastKnownLocation?.let {
                    continuation.resume(Result.success(it))
                } ?: continuation.resume(Result.failure(exception))
            }

            continuation.invokeOnCancellation {
                cancellationToken.cancel()
            }
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun getLastKnownLocation(): UserLocation? {
        if (!hasLocationPermission()) return lastKnownLocation

        return suspendCancellableCoroutine { continuation ->
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        val userLocation = UserLocation(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            accuracy = location.accuracy,
                            timestamp = location.time
                        )
                        lastKnownLocation = userLocation
                        continuation.resume(userLocation)
                    } else {
                        continuation.resume(lastKnownLocation)
                    }
                }
                .addOnFailureListener {
                    continuation.resume(lastKnownLocation)
                }
        }
    }

    override suspend fun getUserContext(): UserContext {
        val location = getLastKnownLocation() ?: UserLocation(0.0, 0.0)
        return UserContext(
            location = location,
            movementState = MovementState.UNKNOWN,
            likelyIndoors = null,
            timeOfDay = TimeOfDay.fromCurrentTime()
        )
    }

    override fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun hasBackgroundLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}
