package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.toHexArray
import kotlinx.serialization.Serializable

/**
 * A single NFC request
 */
@Serializable
internal data class ChipRequest(
    /**
     * The APDU command to be run on an NFC chip
     */
    val apdu: ByteArray,

    /**
     * First checksum byte expected for this apdu
     */
    val sw1: UByte,

    /**
     * Second checksum byte expected for this apdu
     */
    val sw2: UByte
) {

    val formattedString: String by lazy {
        "${apdu.formatString}${sw1.toInt().toString(radix = 16)}${
            sw2.toInt().toString(radix = 16).padStart(2, '0')
        }"
    }

    override fun toString(): String = formattedString

    internal data class Apdu(
        val cla: Byte,
        val ins: Byte,
        val p1: Byte,
        val p2: Byte,
        val lc: Byte? = null,
        val data: ByteArray? = null,
        val le: Byte? = null,
    ) {

        private val formattedString: String by lazy { "$cla$ins$p1$p2$lc${data?.formatString}$le" }

        fun toByteArray(): ByteArray {
            val list = listOf(cla, ins, p1, p2, lc, data, le)
            val arr = MutableList<Byte>(0) { 0 }
            for(item in list) {
                item?.let {
                    if (it is Byte)
                        arr.add(it)
                    if (it is ByteArray)
                        arr.addAll(it.asList())
                }
            }
            return arr.toByteArray()
        }

        override fun toString(): String = formattedString
    }

    constructor(input: String) : this(
        apdu = input.dropLast(4).toHexArray(),
        sw1 = input.takeLast(4).take(2).toUByte(),
        sw2 = input.takeLast(2).toUByte()
    )

    constructor(input: ByteArray) : this(
        apdu = input.dropLast(2).toByteArray(),
        sw1 = input.takeLast(2).take(1)[0].toUByte(),
        sw2 = input.takeLast(1)[0].toUByte()
    )

    constructor(apdu: Apdu, sw1: Byte, sw2: Byte): this(
        apdu = apdu.toByteArray(),
        sw1 = sw1.toUByte(),
        sw2 = sw2.toUByte(),
    )


    /**
     * Auto generated code to enable equality operations
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ChipRequest

        if (!apdu.contentEquals(other.apdu)) return false
        if (sw1 != other.sw1) return false
        if (sw2 != other.sw2) return false

        return true
    }

    /**
     * Auto generated code to enable comparison between objects
     */
    override fun hashCode(): Int {
        var result = apdu.contentHashCode()
        result = 31 * result + sw1.hashCode()
        result = 31 * result + sw2.hashCode()
        return result
    }

    companion object {
        private fun String.toUByte(): UByte {
            val s = takeLast(2)
            return s.toUByte(radix = 16)
        }
    }
}
