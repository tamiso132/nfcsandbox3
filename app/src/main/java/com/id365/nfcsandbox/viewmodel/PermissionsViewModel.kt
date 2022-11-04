package com.id365.nfcsandbox.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat

/**
 * The permissions view model is used to track camera permission state across several views that
 * rely on knowing this state
 */
internal class PermissionsViewModel(permission: String = Manifest.permission.NFC, ctx: Context) {
    val permission = mutableStateOf(
        ContextCompat.checkSelfPermission(
            ctx, permission
        ) == PackageManager.PERMISSION_GRANTED
    )
}