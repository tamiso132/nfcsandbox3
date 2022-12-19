package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString


class PACEOid(
    val data: ByteArray,
) : ITag {

    private val contents = data

    override val len: Int
        get() = contents.size
    override val tag: Int
        get() = 0x06
    override val bytes = byteArrayOf(tag.toByte(), len.toByte(), *contents)
    override val children: List<ITag>
        get() = emptyList()

    constructor(input: List<Byte>) : this(input.toByteArray())
    constructor(input: String) : this(
        byteArrayOf(
            *fromDotNotation(input)
        )
    )

    override val name: String
        get() = formattedName()

    override fun toString(): String {
        return data.formatString
    }

    fun dotNotation(): String {
        return contents.joinToString(".") {
            it.toInt().toString()
        }
    }

    val dotNotation: String by lazy { dotNotation() }

    fun formattedName(): String {
        return PaceOids[dotNotation] ?: "Unknown OID"
    }

    companion object {

        fun fromDotNotation(input: String): ByteArray {
            val sanitized = if (input.contains('-')) PaceOidObj.getOrElse(input) {
                throw Exception("No match for input $input")
            }
            else input
            return sanitized.split(".").toTypedArray().map {
                it.toInt().toByte()
            }.toByteArray()
        }

        private val PaceOids = mapOf(
            // PACE Authentication w/ DH
            "4.0.127.0.7.2.2.4.1.1" to "id-PACE-DH-GM-3DES-CBC-CBC",
            "4.0.127.0.7.2.2.4.1.2" to "id-PACE-DH-GM-AES-CBC-CMAC-128",
            "4.0.127.0.7.2.2.4.1.3" to "id-PACE-DH-GM-AES-CBC-CMAC-192",
            "4.0.127.0.7.2.2.4.1.4" to "id-PACE-DH-GM-AES-CBC-CMAC-256",

            // PACE Authentication w/ ECDH
            "4.0.127.0.7.2.2.4.2.1" to "id-PACE-ECDH-GM-3DES-CBC-CBC",
            "4.0.127.0.7.2.2.4.2.2" to "id-PACE-ECDH-GM-AES-CBC-CMAC-128",
            "4.0.127.0.7.2.2.4.2.3" to "id-PACE-ECDH-GM-AES-CBC-CMAC-192",
            "4.0.127.0.7.2.2.4.2.4" to "id-PACE-ECDH-GM-AES-CBC-CMAC-256",

            "4.0.127.0.7.2.2.4.3.1" to "id-PACE-DH-IM-3DES-CBC-CBC",
            "4.0.127.0.7.2.2.4.3.2" to "id-PACE-DH-IM-AES-CBC-CMAC-128",
            "4.0.127.0.7.2.2.4.3.3" to "id-PACE-DH-IM-AES-CBC-CMAC-192",
            "4.0.127.0.7.2.2.4.3.4" to "id-PACE-DH-IM-AES-CBC-CMAC-256",

            "4.0.127.0.7.2.2.4.4.1" to "id-PACE-ECDH-IM-3DES-CBC-CBC",
            "4.0.127.0.7.2.2.4.4.2" to "id-PACE-ECDH-IM-AES-CBC-CMAC-128",
            "4.0.127.0.7.2.2.4.4.3" to "id-PACE-ECDH-IM-AES-CBC-CMAC-192",
            "4.0.127.0.7.2.2.4.4.4" to "id-PACE-ECDH-IM-AES-CBC-CMAC-256",

            "4.0.127.0.7.2.2.4.6.2" to "id-PACE-ECDH-CAM-AES-CBC-CMAC-128",
            "4.0.127.0.7.2.2.4.6.3" to "id-PACE-ECDH-CAM-AES-CBC-CMAC-192",
            "4.0.127.0.7.2.2.4.6.4" to "id-PACE-ECDH-CAM-AES-CBC-CMAC-256",
        )

        val PaceOidObj = mapOf(
            // PACE Authentication w/ DH
            "id-PACE-DH-GM-3DES-CBC-CBC" to "4.0.127.0.7.2.2.4.1.1",
            "id-PACE-DH-GM-AES-CBC-CMAC-128" to "4.0.127.0.7.2.2.4.1.2",
            "id-PACE-DH-GM-AES-CBC-CMAC-192" to "4.0.127.0.7.2.2.4.1.3",
            "id-PACE-DH-GM-AES-CBC-CMAC-256" to "4.0.127.0.7.2.2.4.1.4",

            // PACE Authentication w/ ECDH
            "id-PACE-ECDH-GM-3DES-CBC-CBC" to "4.0.127.0.7.2.2.4.2.1",
            "id-PACE-ECDH-GM-AES-CBC-CMAC-128" to "4.0.127.0.7.2.2.4.2.2",
            "id-PACE-ECDH-GM-AES-CBC-CMAC-192" to "4.0.127.0.7.2.2.4.2.3",
            "id-PACE-ECDH-GM-AES-CBC-CMAC-256" to "4.0.127.0.7.2.2.4.2.4",

            "id-PACE-DH-IM-3DES-CBC-CBC" to "4.0.127.0.7.2.2.4.3.1",
            "id-PACE-DH-IM-AES-CBC-CMAC-128" to "4.0.127.0.7.2.2.4.3.2",
            "id-PACE-DH-IM-AES-CBC-CMAC-192" to "4.0.127.0.7.2.2.4.3.3",
            "id-PACE-DH-IM-AES-CBC-CMAC-256" to "4.0.127.0.7.2.2.4.3.4",

            "id-PACE-ECDH-IM-3DES-CBC-CBC" to "4.0.127.0.7.2.2.4.4.1",
            "id-PACE-ECDH-IM-AES-CBC-CMAC-128" to "4.0.127.0.7.2.2.4.4.2",
            "id-PACE-ECDH-IM-AES-CBC-CMAC-192" to "4.0.127.0.7.2.2.4.4.3",
            "id-PACE-ECDH-IM-AES-CBC-CMAC-256" to "4.0.127.0.7.2.2.4.4.4",

            "id-PACE-ECDH-CAM-AES-CBC-CMAC-128" to "4.0.127.0.7.2.2.4.6.2",
            "id-PACE-ECDH-CAM-AES-CBC-CMAC-192" to "4.0.127.0.7.2.2.4.6.3",
            "id-PACE-ECDH-CAM-AES-CBC-CMAC-256" to "4.0.127.0.7.2.2.4.6.4",
        )
    }
}
