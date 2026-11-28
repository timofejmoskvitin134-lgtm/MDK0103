package com.example.pr01.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class LocationPermissionState(
    val hasPermission: Boolean,
    private val launcher: ActivityResultLauncher<Array<String>>,
    private val permissions: Array<String>
) {
    fun launchPermissionRequest() {
        if (!hasPermission) {
            launcher.launch(permissions)
        }
    }
}

@Composable
fun rememberLocationPermissionHelper(
    onGranted: () -> Unit,
    onDenied: () -> Unit = {}
): LocationPermissionState {
    val context = LocalContext.current

    val locationPermissions = remember {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    var hasPermission by remember(context) {
        mutableStateOf(
            locationPermissions.any { permission ->
                ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val currentOnGranted by rememberUpdatedState(onGranted)
    val currentOnDenied by rememberUpdatedState(onDenied)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        val fineGranted = permissionsMap[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissionsMap[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        val isGranted = fineGranted || coarseGranted

        hasPermission = isGranted
        if (isGranted) currentOnGranted() else currentOnDenied()
    }

    return remember(hasPermission, launcher) {
        LocationPermissionState(
            hasPermission = hasPermission,
            launcher = launcher,
            permissions = locationPermissions
        )
    }
}

@SuppressLint("MissingPermission")
fun getCurrentDeviceLocation(
    context: Context,
    onSuccess: (Location) -> Unit,
    onError: (String) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    val cancellationTokenSource = CancellationTokenSource()

    fusedLocationClient.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        cancellationTokenSource.token
    ).addOnSuccessListener { location: Location? ->
        if (location != null) {
            onSuccess(location)
        } else {
            onError("Не удалось определить координаты. Включите GPS на устройстве.")
        }
    }.addOnFailureListener { exception ->
        onError(exception.localizedMessage ?: "Ошибка получения геолокации")
    }
}

suspend fun getAddressFromCoordinates(
    context: Context,
    latitude: Double,
    longitude: Double
): String? = withContext(Dispatchers.IO) {
    if (!Geocoder.isPresent()) return@withContext null

    val geocoder = Geocoder(context, Locale.getDefault())

    try {
        val addresses: List<Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(latitude, longitude, 1) { result ->
                    continuation.resume(result)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, 1)
        }

        val address = addresses?.firstOrNull() ?: return@withContext null


        address.getAddressLine(0) ?: listOfNotNull(
            address.thoroughfare,
            address.subThoroughfare,
            address.locality ?: address.subAdminArea,
            address.postalCode,
            address.countryName
        ).joinToString(", ")
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
