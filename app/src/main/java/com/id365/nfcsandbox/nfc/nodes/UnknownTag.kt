package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString

class UnknownTag(val data: ByteArray): ITag {
    constructor(data: Array<Byte>): this(data.toByteArray())
    constructor(data: List<Byte>): this(data.toByteArray())
    override val name: String = "UnknownTag"
    override val tag: Int = data[0].toInt()
    override val len: Int = data[1].toInt()
    private val contents = data.drop(2).toByteArray()
    override val bytes: ByteArray = data
    override val children: List<ITag> = emptyList()

    private val tagFormatted = tag.toUByte().toString(radix = 16).padStart(2, '0')
    private val lenFormatted = len.toUByte().toString(radix = 16).padStart(2, '0')

    override fun toString() = "$name: $tagFormatted$lenFormatted: $contents"

    init {
        Log.e(DebugTAG, "Unexpected tag found in list of responses: ${data.formatString}")
    }
}