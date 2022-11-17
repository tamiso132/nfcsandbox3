package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.nfc.nodes.PACEInfo

class AuthenticationKeys(
    info: PACEInfo,
    sharedSecret: ByteArray
) {
    val KSmac: ByteArray = when(info.Oid.name) {
        "id-PACE-ECDH-GM-AES-CBC-CMAC-128" -> Utils.kdfAES128mac(sharedSecret)
        "id-PACE-ECDH-GM-AES-CBC-CMAC-256" -> Utils.kdfAES256mac(sharedSecret)
        else -> throw Exception("Unhandled encryption key scheme: ${info.Oid.name}")
    }

    val KSenc: ByteArray = when(info.Oid.name) {
        "id-PACE-ECDH-GM-AES-CBC-CMAC-128" -> Utils.kdfAES128(sharedSecret)
        "id-PACE-ECDH-GM-AES-CBC-CMAC-256" -> Utils.kdfAES256(sharedSecret)
        else -> throw Exception("Unhandled encryption key scheme: ${info.Oid.name}")
    }
}