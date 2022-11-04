package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formattedString


class PACEOid(
    private val input: ByteArray,
): INode {

    override val len: Int
        get() = 10
    override val tag: Int
        get() = 6

    constructor(input: List<Byte>) : this(input.toByteArray())

    override val name: String
        get() = formattedName()

    override fun toString(): String {
        return input.formattedString()
    }

    fun dotNotation(): String {
        return input.joinToString(".") {
            it.toInt().toString()
        }
    }

    fun formattedName(): String {
        return PaceOids[dotNotation()] ?: "Unknown OID"
    }

    companion object {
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
    }
}
