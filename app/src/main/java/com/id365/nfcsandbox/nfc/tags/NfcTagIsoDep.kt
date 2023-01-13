package com.id365.nfcsandbox.nfc.tags

import android.nfc.tech.IsoDep
import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG

/**
 * Implements Android API "IsoDep" using our Interface
 *
 * @param tag: The Android Nfc object describing this tag
 */
internal class NfcTagIsoDep(private val tag: IsoDep): NfcTag(tag) {

    override fun getChip(): String {
        return standard
    }

    override fun connect() {
        super.connect()
    }

    override fun transceive(data: ByteArray): ByteArray {
        //tag.timeout = 2000
        Log.d(DebugTAG, "transceive timeout: ${tag.timeout}")
        return tag.transceive(data)
    }

    override fun getMaxTransceiveLength(): Int = tag.maxTransceiveLength

    override fun isExtendedLengthApduSupported(): ExtendedApduSupport
        = try {
        when (tag.isExtendedLengthApduSupported) {
            true -> ExtendedApduSupport.AVAILABLE
            false -> ExtendedApduSupport.UNAVAILABLE
        }
    } catch(se: SecurityException) {
        Log.e(DebugTAG, "Security exception: $se")
        ExtendedApduSupport.UNKNOWN
    }

    companion object{
        const val standard: String = "ISO 14443-4"
        val tech: String = IsoDep::class.java.name
    }
}