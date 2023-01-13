package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import kotlin.math.absoluteValue

class GenericTag(
    override val bytes: ByteArray
): ITag {
    override val tag: Int
        get() = bytes[0].toUInt().toInt()
    override val len: Int
        get() = bytes.size
    override val name: String
        get() = when(tag) {
            0x10 -> "CommandChaining"
            0x7C -> "DynamicAuthenticationData"
            0x80 -> "EncryptedNonce"

            else -> "UnknownTag"
        }

    override val children: MutableList<ITag> = mutableListOf()

    init {
        when(tag) {
            0x00,
            0x10 -> {
                val data = bytes.drop(5)
                val innerTag = data.first().toInt().absoluteValue
                when(innerTag) {
                    0x7C -> children.add(DynamicAuthenticationData(data.drop(2)))
                    0x80 -> children.add(PACEOid(data.drop(2)))
                }
            }
            0x7C -> children.add(DynamicAuthenticationData(bytes.drop(2)))
            else -> Log.d("GenericTag", "derp")
        }
    }
}