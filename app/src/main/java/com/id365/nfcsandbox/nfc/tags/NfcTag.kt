package com.id365.nfcsandbox.nfc.tags

import android.nfc.tech.TagTechnology
import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import java.io.IOException


/**
 * Provides a generic interface for communicating with any NFC Tag, cross-platform
 */
abstract class NfcTag(private val tag: TagTechnology) {
    /**
     * Get the full identifier of this chip
     *
     * @return The high-level identifier
     */
    abstract fun getChip() : String

    /**
     * Establish a connection to the chip
     *
     * @throws IOException when the operation fails for any reason
     */
    @Throws(IOException::class)
    open fun connect() {
        tag.connect()
    }

    /**
     * Close the connection to the chip
     *
     * @throws IOException when the operation fails for any reason
     */
    @Throws(IOException::class)
    fun close() {
        try {
            tag.close()
        } catch(se: SecurityException) {
            Log.e(DebugTAG, "Error closing tag: $se")
        }
    }

    /**
     * Helper function checks if tag is already connected
     */
    fun isConnected() : Boolean {
        return tag.isConnected
    }

    /**
     * Send and receive data
     *
     * @param data The data being sent
     * @return The data received from the chip
     */
    @Throws(IOException::class)
    abstract fun transceive(data: ByteArray) : ByteArray

    /**
     * Calls the equivalent function to provide the maximum number of bytes that can be handled
     * by [tag].transceive
     */
    abstract fun getMaxTransceiveLength(): Int

    /**
     * For the tags that provide this function, return ExtendedApduSupport availability.
     * Tag techs that do not provide [isExtendedLengthApduSupported] should return UNKNOWN
     */
    abstract fun isExtendedLengthApduSupported(): ExtendedApduSupport

    /**
     * enum that provides info about ExtendedApduSupport for this tag tech.
     */
    enum class ExtendedApduSupport {
        AVAILABLE,
        UNAVAILABLE,
        UNKNOWN,
    }
}