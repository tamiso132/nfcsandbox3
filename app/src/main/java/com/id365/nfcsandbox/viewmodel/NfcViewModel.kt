package com.id365.nfcsandbox.viewmodel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.nfc.NfcManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.INfcProcessor
import com.id365.nfcsandbox.nfc.Mrz
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import org.koin.core.error.ClosedScopeException
import org.koin.core.parameter.parametersOf
import java.io.Closeable

/**
 * The NfcViewModel provides access to NfcProcessor when the NfcView is active
 */
internal class NfcViewModel(
    val activity: Activity,
    val lfo: LifecycleOwner,
) : INfcViewModel, LifecycleEventObserver, KoinComponent {

    private val alert : IAlertBoxViewModel by inject()
    private val consoleViewModel: IConsoleViewModel by inject()

    val updateMessage : ((status: String, index: Int, length: Int, response: Array<Byte>) -> Unit) = {
            status, index, length, response ->
        alert.setText(
            caption = "Caption",
            details = status
        )
        when(length) {
            0 -> {
                adapterActive.value = false
            }
            1 -> {
                adapterActive.value = true
                // alert.setProgress(-1F) // Single message
            }
            else -> {
                adapterActive.value = true
                alert.setProgress(index.toFloat() / length)
            }
        }
        nfcEnabled.value = adapter != null && adapter.isEnabled
        if (response.isNotEmpty()) {
            consoleViewModel.addLine(response.formatString)
            //consoleViewModel.addLine(response)
        }
    }

    private val adapter = (activity.getSystemService(Context.NFC_SERVICE) as NfcManager).defaultAdapter
    override val adapterActive: MutableState<Boolean> = mutableStateOf(false)
    override val nfcSupported: Boolean = adapter != null
    override val nfcEnabled = mutableStateOf(adapter != null && adapter.isEnabled)

    val nfcProcessor: INfcProcessor = get(parameters = { parametersOf(activity, lfo, updateMessage) })

    override suspend fun handleIntent(intent: Intent) {
        nfcProcessor.resolveIntent(intent)
    }

    override fun handleHide() {
        val prefs = activity.getSharedPreferences("365id_NfcSandbox_SharedPrefs", Context.MODE_PRIVATE)

        prefs.edit().putString("mrzDocNumber", mrzDocNumber.value).apply()
        prefs.edit().putString("mrzDateOfBirth", mrzBirthDate.value).apply()
        prefs.edit().putString("mrzDateOfExpiry", mrzExpiryDate.value).apply()
        prefs.edit().putString("mrzCANnumber", docCANNumber.value).apply()
        prefs.edit().putBoolean("unlockMethodPref", unlockMethod.value).apply()
    }

    override val mrzDocNumber = mutableStateOf("XA0000002")
    override val mrzBirthDate = mutableStateOf("820821")
    override val mrzExpiryDate= mutableStateOf("270101")
    override val docCANNumber = mutableStateOf("123456")
    override val unlockMethod = mutableStateOf(false)

    init {
        lfo.lifecycle.addObserver(this)
        val prefs = activity.getSharedPreferences("365id_NfcSandbox_SharedPrefs", Context.MODE_PRIVATE)
        val doc = prefs.getString("mrzDocNumber", "XA0000002")
        val dob = prefs.getString("mrzDateOfBirth", "820821")
        val doe = prefs.getString("mrzDateOfExpiry", "270101")
        val can = prefs.getString("mrzCANnumber", "123456")
        val unlockPref = prefs.getBoolean("unlockMethodPref", false)

        mrzDocNumber.value = doc ?: "XA0000002"
        mrzBirthDate.value = dob ?: "820821"
        mrzExpiryDate.value = doe ?: "270101"
        docCANNumber.value = can ?: "123456"
        unlockMethod.value = unlockPref
    }

    /**
     * LifecycleEventObserver implementation. This updates the text in the text box
     * accordingly based on if NFC is enabled or not.
     * It currently does not trigger if the user disables or enables NFC using pulldown menu.
     *
     * @param source: The Lifecycle owner that will generate events. Typically NfcView.
     * @param event: The event generated.
     */
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when(event) {
            Lifecycle.Event.ON_RESUME -> {
                if (adapter?.isEnabled == true) {
                    alert.setText(
                        caption = "enabled",
                        details = "ok to scan",
                    )
                    nfcEnabled.value = true
                } else {
                    alert.setText(
                        caption = "adapter disabled",
                        details = "enable nfc?",
                    )
                    nfcEnabled.value = false
                }
            }
            else -> {} /* no-op */
        }
    }

    override val mrz: Mrz
        get() {
            val docNumber = mrzDocNumber.value
            val dob = mrzBirthDate.value
            val doe = mrzExpiryDate.value
            return Mrz(docNumber, dob, doe)
        }

    override fun close() {
        Log.d(DebugTAG, "Closing NfcViewModel")
        CoroutineScope(Dispatchers.Main).launch {
            lfo.lifecycle.removeObserver(this@NfcViewModel)
        }
    }

    override val inputBoxVisible = mutableStateOf(false)
}
