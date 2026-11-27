package com.example.pr01.utils

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

class CameraPermissionState(
    val hasPermission: Boolean,
    private val launcher: ActivityResultLauncher<String>
) {
    fun launchPermissionRequest() {
        if (!hasPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
}

@Composable
fun rememberCameraPermissionHelper(
    onGranted: () -> Unit,
    onDenied: () -> Unit = {}
): CameraPermissionState {
    val context = LocalContext.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) onGranted() else onDenied()
    }

    return remember(hasPermission, launcher) {
        CameraPermissionState(
            hasPermission = hasPermission,
            launcher = launcher
        )
    }
}
