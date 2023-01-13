package com.id365.nfcsandbox.viewmodel

import android.content.Intent
import androidx.compose.runtime.MutableState
import com.id365.nfcsandbox.nfc.Mrz
import java.io.Closeable

/**
 * Describes the ViewModel used by the NfcView.
 */
interface INfcViewModel {

    /**
     * If the adapter is active or not.
     */
    val adapterActive: MutableState<Boolean>

    /**
     * Check if Nfc is even supported on this hardware
     */
    val nfcSupported: Boolean

    /**
     * Check if Nfc is enabled on this device
     */
    val nfcEnabled: MutableState<Boolean>

    /**
     * Receives intents from an Activity
     */
    suspend fun handleIntent(intent: Intent)

    fun handleHide()

    /**
     * Close the view model and clean up any stray resources
     */
    fun close()

    val mrzDocNumber: MutableState<String>
    val mrzBirthDate: MutableState<String>
    val mrzExpiryDate:MutableState<String>
    val docCANNumber: MutableState<String>
    val unlockMethod: MutableState<Boolean>

    val mrz: Mrz

    val inputBoxVisible: MutableState<Boolean>
}