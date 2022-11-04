package com.id365.nfcsandbox.nfc.tags

import android.nfc.tech.NfcA

/**
 * Implements Android API "TagA" using our Interface
 *
 * @param tag: The Android Nfc object describing this tag
 */
internal class NfcTagA(private val tag: NfcA): NfcTag(tag) {

    override fun getChip(): String {
        return standard
    }

    override fun transceive(data: ByteArray): ByteArray {
        return tag.transceive(data)
    }

    override fun getMaxTransceiveLength(): Int = tag.maxTransceiveLength

    override fun isExtendedLengthApduSupported(): ExtendedApduSupport = ExtendedApduSupport.UNKNOWN

    companion object{
        const val standard: String = "ISO 14443-3A"
        val tech: String = NfcA::class.java.name
    }
}