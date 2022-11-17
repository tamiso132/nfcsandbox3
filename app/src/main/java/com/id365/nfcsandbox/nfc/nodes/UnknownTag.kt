package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString

class UnknownTag(val data: ByteArray): ITag {
    constructor(data: Array<Byte>): this(data.toByteArray())
    constructor(data: List<Byte>): this(data.toByteArray())
    override val name: String
        get() = "UnknownTag"
    override val tag: Int
        get() = data[0].toInt()
    override val len: Int
        get() = data[1].toInt()
    private val contents = data.drop(2).toByteArray()
    override val bytes: ByteArray
        get() = data

    private val tagFormatted = tag.toUByte().toString(radix = 16).padStart(2, '0')
    private val lenFormatted = len.toUByte().toString(radix = 16).padStart(2, '0')

    override fun toString() = "$name: $tagFormatted$lenFormatted: $contents"

    init {
        Log.e(DebugTAG, "Unexpected tag found in list of responses: ${data.formatString}")
    }
}