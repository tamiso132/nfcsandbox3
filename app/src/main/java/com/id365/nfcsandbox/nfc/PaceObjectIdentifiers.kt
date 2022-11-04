package com.id365.nfcsandbox.nfc


open class Oids(
    private val oid: ByteArray
) {
    override fun toString(): String {
        return oid.joinToString(".") {
            it.toInt().toString()
        }
    }

}

class PaceObjectIdentifiers(
    oid: ByteArray
): Oids(oid) {

    constructor(oid: String) : this(oid = oid.split('.').map {
        it.toUByte().toByte()
    }.toByteArray())

    companion object {
        
        val PaceOids = mapOf(
            // PACE Authentication w/ DH
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.1.1") to "id-PACE-DH-GM-3DES-CBC-CBC",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.1.2") to "id-PACE-DH-GM-AES-CBC-CMAC-128",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.1.3") to "id-PACE-DH-GM-AES-CBC-CMAC-192",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.1.4") to "id-PACE-DH-GM-AES-CBC-CMAC-256",

            // PACE Authentication w/ ECDH
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.2.1") to "id-PACE-ECDH-GM-3DES-CBC-CBC",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.2.2") to "id-PACE-ECDH-GM-AES-CBC-CMAC-128",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.2.3") to "id-PACE-ECDH-GM-AES-CBC-CMAC-192",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.2.4") to "id-PACE-ECDH-GM-AES-CBC-CMAC-256",

            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.3.1") to "id-PACE-DH-IM-3DES-CBC-CBC",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.3.2") to "id-PACE-DH-IM-AES-CBC-CMAC-128",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.3.3") to "id-PACE-DH-IM-AES-CBC-CMAC-192",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.3.4") to "id-PACE-DH-IM-AES-CBC-CMAC-256",

            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.4.1") to "id-PACE-ECDH-IM-3DES-CBC-CBC",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.4.2") to "id-PACE-ECDH-IM-AES-CBC-CMAC-128",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.4.3") to "id-PACE-ECDH-IM-AES-CBC-CMAC-192",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.4.4") to "id-PACE-ECDH-IM-AES-CBC-CMAC-256",

            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.6.2") to "id-PACE-ECDH-CAM-AES-CBC-CMAC-128",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.6.3") to "id-PACE-ECDH-CAM-AES-CBC-CMAC-192",
            PaceObjectIdentifiers("4.0.127.0.7.2.2.4.6.4") to "id-PACE-ECDH-CAM-AES-CBC-CMAC-256",
        )
    }
}

class ChipAuthenticationOids(oid: ByteArray): Oids(oid) {

    constructor(oid: String) : this(oid = oid.split('.').map {
        it.toUByte().toByte()
    }.toByteArray())

    companion object {
        val CAOids = mapOf(

            ChipAuthenticationOids("2.2.1.1") to "id-PK-DH",
            ChipAuthenticationOids("2.2.1.2") to "id-PK-ECDH",

            // Chip Authentication w/ DH
            ChipAuthenticationOids("2.2.3.1.1") to "id-CA-DH-3DES-CBC-CBC",
            ChipAuthenticationOids("2.2.3.1.2") to "id-CA-DH-AES-CBC-CMAC-128",
            ChipAuthenticationOids("2.2.3.1.3") to "id-CA-DH-AES-CBC-CMAC-192",
            ChipAuthenticationOids("2.2.3.1.4") to "id-CA-DH-AES-CBC-CMAC-256",

            // Chip Authentication w/ ECDH
            ChipAuthenticationOids("2.2.3.2.1") to "id-CA-ECDH-3DES-CBC-CBC",
            ChipAuthenticationOids("2.2.3.2.2") to "id-CA-ECDH-AES-CBC-CMAC-128",
            ChipAuthenticationOids("2.2.3.2.3") to "id-CA-ECDH-AES-CBC-CMAC-192",
            ChipAuthenticationOids("2.2.3.2.4") to "id-CA-ECDH-AES-CBC-CMAC-256",

            )
    }
}

class TerminalAuthenticationOids(oid: ByteArray): Oids(oid) {

    constructor(oid: String) : this(oid = oid.split('.').map {
        it.toUByte().toByte()
    }.toByteArray())

    companion object {
        val TAOids = mapOf(
            // Terminal Authentication w/ RSA
            PaceObjectIdentifiers("2.2.2.1.4") to "id-TA-RSA-PSS-SHA-256",
            PaceObjectIdentifiers("2.2.2.1.6") to "id-TA-RSA-PSS-SHA-512",

            // Terminal Authentication w/ ECDSA
            PaceObjectIdentifiers("2.2.2.2.2") to "id-TA-ECDSA-SHA-224",
            PaceObjectIdentifiers("2.2.2.2.3") to "id-TA-ECDSA-SHA-256",
            PaceObjectIdentifiers("2.2.2.2.4") to "id-TA-ECDSA-SHA-384",
            PaceObjectIdentifiers("2.2.2.2.5") to "id-TA-ECDSA-SHA-512",
        )
    }
}