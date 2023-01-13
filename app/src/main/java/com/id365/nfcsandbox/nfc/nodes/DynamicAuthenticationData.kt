package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString

class DynamicAuthenticationData(
    val data: ByteArray
) : ITag {
    constructor(data: ITag) : this(data.bytes)
    constructor(data: List<Byte>) : this(data.toByteArray())
    constructor(data: Array<Byte>) : this(data.toByteArray())

    override val name: String
        get() = "DynamicAuthenticationData: ${bytes.formatString}"
    override val tag: Int
        get() = 0x7C
    override val len: Int
        get() = children.sumOf { it.len } + children.size * 2
    override val children: List<ITag>

    init {
        val tag = data[0].toUByte().toInt()
        val tagLen = data[1].toUByte().toInt()
        val data = data.drop(2).take(tagLen)
        val remaining = data.drop(2).drop(tagLen)
        val contents = when (tag) {
            0x80 -> EncryptedNonce(data)
            0x81,
            0x82 -> MappingData(data)
            0x83,
            0x84 -> EphemeralPublicKey(data)
            0x85,
            0x86 -> AuthenticationToken(data)
            0x90 -> OkResponse()
            else -> UnknownTag(data)
        }
        children = listOf(contents)
        if (remaining.size == 2 && remaining.formatString != "9000") {
            Log.w(DebugTAG, "Error: ${remaining.formatString}")
        }

    }

    override val bytes: ByteArray = byteArrayOf(tag.toByte(), len.toByte(), *children.joinTags())
}

private fun List<ITag>.joinTags(): ByteArray = toTypedArray().map { it.bytes }.join()

private fun List<ByteArray>.join(): ByteArray {
    var e = first()
    for(item in this.drop(1)) {
        e += item
    }
    return e
}
