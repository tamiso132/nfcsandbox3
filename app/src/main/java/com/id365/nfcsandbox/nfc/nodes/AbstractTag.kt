package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString


abstract class AbstractTag(
    input: ByteArray,
): ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())
    constructor(input: Array<Byte>) : this(input.toByteArray())

    override val name: String
        get() = javaClass.simpleName
    override val tag = input.take(1)[0].toInt()
    private val contents = input.drop(2)
    final override val len = contents.size
    override val bytes: ByteArray
        get() = byteArrayOf(tag.toByte(), len.toByte(), *contents.toByteArray())

    init {
        if (len < contents.size) {
            Log.d(DebugTAG, "Status bytes at the end? ${contents.drop(len).formatString}")
        }
    }
}
