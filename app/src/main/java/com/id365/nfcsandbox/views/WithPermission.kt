package com.id365.nfcsandbox.utils

import android.Manifest
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.id365.nfcsandbox.viewmodel.PermissionsViewModel
import org.koin.core.context.GlobalContext.get
import org.koin.core.parameter.parametersOf


/**
 * Checks if we have permission to use camera and renders different views based on the result
 *
 * @onDenied: A @Composable that will be drawn when permission haven't yet been granted
 * @content: The @Composable to be drawn when permission is granted
 */
@Composable
internal fun WithPermission(
    permission: String = Manifest.permission.NFC,
    model: PermissionsViewModel = get().get(parameters = { parametersOf(permission) }),
    onDenied: @Composable (requester: () -> Unit) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val permissionGranted by model.permission

    if (permissionGranted) {
        content.invoke()
    } else {
        val launcher: ManagedActivityResultLauncher<String, Boolean> =
            rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                model.permission.value = it
            }
        onDenied {
            launcher.launch(permission)
        }
    }
}
