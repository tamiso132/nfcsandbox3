package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.nfc.nodes.PACEInfo
import com.id365.nfcsandbox.toUByteArray
import org.spongycastle.math.ec.ECPoint

class AuthenticationKeys(
        info: PACEInfo,
        sharedSecret: ECPoint
    ) {

    val KSmac: ByteArray = when(info.Oid.name) {
        "id-PACE-ECDH-GM-AES-CBC-CMAC-128" -> Utils.kdfAES128mac(sharedSecret.affineXCoord.toBigInteger().toUByteArray())
        "id-PACE-ECDH-GM-AES-CBC-CMAC-256" -> Utils.kdfAES256mac(sharedSecret.affineXCoord.toBigInteger().toUByteArray())
        else -> throw Exception("Unhandled encryption key scheme: ${info.Oid.name}")
    }

    val KSenc: ByteArray = when(info.Oid.name) {
        "id-PACE-ECDH-GM-AES-CBC-CMAC-128" -> Utils.kdfAES128(sharedSecret.affineXCoord.toBigInteger().toUByteArray())
        "id-PACE-ECDH-GM-AES-CBC-CMAC-256" -> Utils.kdfAES256(sharedSecret.affineXCoord.toBigInteger().toUByteArray())
        else -> throw Exception("Unhandled encryption key scheme: ${info.Oid.name}")
    }
}