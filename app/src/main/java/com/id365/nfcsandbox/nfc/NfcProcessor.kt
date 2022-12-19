package com.id365.nfcsandbox.nfc

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.NfcB
import android.content.Intent
import android.nfc.NfcManager
import android.nfc.TagLostException
import android.nfc.tech.IsoDep
import android.nfc.tech.NfcA
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.communication.ICommunicator
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.tags.NfcTagA
import com.id365.nfcsandbox.nfc.tags.NfcTagB
import com.id365.nfcsandbox.nfc.tags.NfcTagIsoDep
import com.id365.nfcsandbox.nfc.tags.NfcTag
import com.id365.nfcsandbox.viewmodel.ConsoleLine
import com.id365.nfcsandbox.viewmodel.ConsoleViewModel
import kotlinx.coroutines.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import org.koin.core.parameter.parametersOf
import java.io.IOException



/**
 * This implements communication with NFC chips using Android APIs.
 */
internal class NfcProcessor(
    val activity: Activity,
    lfo: LifecycleOwner,
    override val callback: ((status: String, index: Int, length: Int, response: Array<Byte>) -> Unit),
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val nfcAdapter: NfcAdapter? =
        (activity.getSystemService(Context.NFC_SERVICE) as NfcManager).defaultAdapter
): INfcProcessor, LifecycleEventObserver, KoinComponent {

    private val communicator : ICommunicator by inject()
    private val console: ConsoleViewModel by inject()
    private var latestCommand: ProcessResponse = ProcessResponse()

    /**
     * For each detected tag, identify the tag and parse if we support it
     */
    internal suspend fun processTag(tag: Tag){
        Log.d(DebugTAG, "Processing tag $tag")
        for(tech in tag.techList){
            val processableTag : NfcTag = when(tech) {
                NfcB::class.java.name -> get<NfcTagB>(parameters = { parametersOf(NfcB.get(tag)) })
                NfcA::class.java.name -> get<NfcTagA>(parameters = { parametersOf(NfcA.get(tag)) })
                IsoDep::class.java.name -> get<NfcTagIsoDep>(parameters = { parametersOf(IsoDep.get(tag)) })
                else -> {
                    Log.w(DebugTAG, "Not processing unsupported tag type $tech")
                    continue
                }
            }
            Log.d(DebugTAG, "Processing detected tag type $tech")
            onChipDetected(processableTag)
            return
        }
        Log.e(DebugTAG, "No supported techs available on the NFC chip!")
    }

    init {
        // if NFC is not supported on this device
        if (nfcAdapter == null)
            throw Exception("No NFC Adapter available on device, can't run sandbox")
        // Register this to a Lifecycle
        lfo.lifecycle.addObserver(this)
    }

    override fun close() {
        disableNfcForegroundDispatch()
    }

    /**
     * Used for logging
     */
    private fun ByteArray.toHex(): String = joinToString(separator = " ") { eachByte ->
        String.format("%02x", eachByte)
    }

    /**
     * Run a single command against the tag and catch errors
     */
    private fun executeCommand(tag: NfcTag, request: ChipRequest): ByteArray {

        val apduBytes = request.apdu
        Log.v(DebugTAG, "Command: ${apduBytes.toHex()}")
        return try {
            if (!tag.isConnected()) {
                Log.v(DebugTAG, "Connecting tag")
                tag.connect()
                Log.v(DebugTAG, "Tag connected")
            }
            val chipResponse = tag.transceive(apduBytes)
            Log.v(DebugTAG, "Response: ${chipResponse.toHex()}")
            chipResponse
        } catch(e: TagLostException) {
            Log.e(DebugTAG, "command failed: $e")
            tag.close()
            return ByteArray(0)
        } catch(e: IOException){
            Log.e(DebugTAG, "Command failed: $e")
            tag.close()
            return ByteArray(0)
        }
    }

    /**
     * Send a status message back to user interface for showing what is happening
     */
    private fun reportStatus(status: String, index: Int, length: Int, response: Array<Byte>) {
        callback(status, index, length, response)
    }

    /**
     * When android detects an NFC chip, an intent is generated, sent and caught by the activity
     * who should send the intent here
     */
    override suspend fun resolveIntent(intent: Intent) {
        Log.d(DebugTAG, "Handling intent: $intent")
        when(intent.action){
            NfcAdapter.ACTION_TAG_DISCOVERED -> {
                val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
                if(tag != null){
                    processTag(tag)
                }
            }
            else -> {
                Log.w(DebugTAG, "Received unexpected intent (${intent.action}). Is the activity configured correctly?")
            }
        }
    }

    /**
     * When we detect an NFC chip, request commands to be run from the backend.
     * Continue to request more commands to run until the "isCompleted" flag is true.
     *
     * @param tag: The detected tag
     */
    private suspend fun onChipDetected(tag: NfcTag) {
        val detectedChip = tag.getChip()
        var request = ProcessRequest(
            state = latestCommand.state,
            chipStandard = detectedChip,
            extendedApduSupported = tag.isExtendedLengthApduSupported()
        )

        val job = commsWrapper {
            if (latestCommand.state.isEmpty())
                latestCommand = communicator.processNfc(request)

            while(!latestCommand.isCompleted) {
                val responses = processRequest(tag, latestCommand)
                request = ProcessRequest(
                    state = latestCommand.state,
                    chipStandard = request.chipStandard,
                    responses = responses.second.toList(),
                    extendedApduSupported = tag.isExtendedLengthApduSupported(),
                )
                // Because we did not upload all responses that were requested, we throw here so
                // that the process can start over when the tag is rediscovered
                if (responses.first != latestCommand.requests.size) {
                    val nextCommand = communicator.processNfc(request)
                    latestCommand = nextCommand
                    enableNfcForegroundDispatch()
                    reportStatus("Connection failed", 0, 0, emptyArray())
                    break
                }
                val nextCommand = communicator.processNfc(request)
                latestCommand = nextCommand
            }
        }
        job.invokeOnCompletion {
            if (latestCommand.isCompleted) {
                onComplete()
            }
        }
        job.join()
    }

    private fun commsWrapper(networkCall: suspend () -> Unit): Job {
        val job = CoroutineScope(coroutineDispatcher).launch {
            try {
                networkCall.invoke()
            } catch (e: Exception) {
                Log.e("NfcProcessor", "lol derp $e")
                throw e
            }
        }
        return job
    }

    /**
     * Called on Nfc process completion, either due to [ProcessResponse.isCompleted] or on
     * backend communication error
     */
    private fun onComplete() {
        latestCommand = ProcessResponse()
    }

    /**
     * Each request processed will be broken up into individual commands and executed
     * one by one.
     *
     * @param tag: The tag communicated with
     * @param fromServer: The commands currently being processed
     *
     * @return A Pair with number of successfully processed messages and the messages themselves
     */
    private suspend fun processRequest(tag: NfcTag, fromServer: ProcessResponse): Pair<Int, Array<Array<Byte>>> {
        val nRequests = fromServer.requests.size
        val responses = mutableListOf<Array<Byte>>()
        for((index, request: ChipRequest) in fromServer.requests.withIndex())
        {

            delay(10L)
            console.addLine(ConsoleLine(request.formattedString, color = Color.LightGray, prefix = "> "))
            console.addLine(request.apdu)
            val (expected, response) = runCommand(tag, request)
            reportStatus(fromServer.status, index, nRequests, response)

            if (!expected) {
                Log.e(DebugTAG, "Incorrect tag response!")
                return if (response.isNotEmpty()){
                    responses.add(response)
                    Pair(index, responses.toTypedArray())
                } else {
                    Pair(index, responses.toTypedArray())
                }
            } else {
                responses.add(response)
            }
        }
        return Pair(nRequests, responses.toTypedArray())
    }

    /**
     * Run one NFC command and verify the response is valid.
     *
     * @param tag: The tag to communicate with
     * @param request: The request containing the apdu command to run, sw1 and sw2 checksum bytes
     *
     * @return: The response if it was OK, otherwise empty
     */
    private fun runCommand(tag: NfcTag, request: ChipRequest): Pair<Boolean, Array<Byte>> {
        val response = executeCommand(tag, request).toTypedArray()
        val ok = verifyResponse(response, request.sw1.toByte(), request.sw2.toByte())
        return Pair(ok, response)
    }

    /**
     * Verify a single response item against checksums
     * @param response: The response to verify
     * @param sw1: First checksum byte
     * @param sw2: Second checksum byte
     *
     * @return: true if OK, otherwise false
     */
    private fun verifyResponse(response: Array<Byte>, sw1: Byte, sw2: Byte): Boolean {
        try {
            if (response.size < 2) return false
        } catch(e: ClassCastException) {
            Log.e(DebugTAG, "wtf: $e")
        }
        val sw = response.takeLast(2)
        val ch = arrayOf(sw1, sw2)

        val incorrectChecksum = sw[0] != ch[0] || sw[1] != ch[1]
        if (incorrectChecksum) {
            val actual = byteArrayOf(sw1, sw2).formatString
            val expect = sw.formatString
            Log.e(DebugTAG, "Checksum verification failed. Got $actual, expected $expect")
            return false
        }
        return true
    }

    /**
     * Register to the system that we want this activity to receive NFC intents
     */
    private fun enableNfcForegroundDispatch() {
        try {
            val intent = Intent(activity, activity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            // requestCode can be made unique if we want to manage and track many requests...
            val rc = 0
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE
                        else 0
            val pendingIntent = PendingIntent.getActivity(activity, rc, intent, flags)
            nfcAdapter?.enableForegroundDispatch(activity, pendingIntent, null, null)
        } catch(ex: IllegalStateException) {
            Log.e(DebugTAG, "Error enabling NFC foreground dispatch", ex)
        }
    }

    /**
     * Unregister to the system so that we no longer receive NFC intents
     */
    private fun disableNfcForegroundDispatch() {
        try {
            nfcAdapter?.disableForegroundDispatch(activity)
        } catch(ex: IllegalStateException) {
            Log.e(DebugTAG, "Error disabling NFC foreground dispatch", ex)
        }
    }

    /**
     * LifecycleEventObserver implementation. This is used to make sure we receive NFC events
     * even if the user "pauses" the Nfc task by switching away from this activity, turning the
     * phone screen off etc.
     *
     * @param source: The Lifecycle owner that will generate events. Typically NfcView.
     * @param event: The event generated.
     */
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when(event) {
            Lifecycle.Event.ON_RESUME -> enableNfcForegroundDispatch()
            Lifecycle.Event.ON_PAUSE -> disableNfcForegroundDispatch()
            else -> {} /* no-op */
        }
    }
}