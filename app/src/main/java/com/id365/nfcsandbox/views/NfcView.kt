package com.id365.nfcsandbox.views

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.id365.nfcsandbox.getActivity
import com.id365.nfcsandbox.viewmodel.IConsoleViewModel
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import org.koin.core.context.GlobalContext.get
import org.koin.core.parameter.parametersOf

/**
 * This view shows the Nfc view with a Lottie animation.
 * NfcView will only show if NFC is supported in hardware.
 * Lottie animation will play so long as adapterActive is false.
 */
@Composable
internal fun NfcView(
    activity: Activity? = LocalContext.current.getActivity(),
    lfo: LifecycleOwner = LocalLifecycleOwner.current,
    model: INfcViewModel = get().get(parameters = { parametersOf(activity!!, lfo) })
) {
    val context = LocalContext.current
    if (model.nfcSupported) {
        val console: IConsoleViewModel by get().inject()
        val lines by console.linesOfText
        if (lines.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center, modifier = Modifier
                    .fillMaxSize()
                    .background(color = MaterialTheme.colors.background)
            ) {
                Text("Put NFC chip against phone")
            }
        }
        if (!model.nfcEnabled.value)
            Box(
                contentAlignment = Alignment.BottomCenter, modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 50.dp)
            ) {
                Button(
                    onClick = { openSettings(context) },
                ) {
                    Text(
                        text = "Open Settings",
                    )
                }
            }
    } else {
        Text(text = "Wait")
    }
}

/**
 * When user presses the button, open the device settings directly to NFC
 * @param: context: The context is needed to start a new activity
 */
private fun openSettings(context: Context) {
    val intent = Intent(Settings.ACTION_NFC_SETTINGS)
    ContextCompat.startActivity(context, intent, null)
}
