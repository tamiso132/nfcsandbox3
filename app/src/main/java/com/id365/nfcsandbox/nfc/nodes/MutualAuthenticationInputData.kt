package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.toHexArray

class MutualAuthenticationInputData(
    val oid: PACEOid,
    val ecPoint: EllipticCurvePoint,
) {
    val tag = "7f49".toHexArray()
    val len = (oid.bytes.size + ecPoint.bytes.size).toByte()

    val bytes: ByteArray
    get() = tag + len + oid.bytes + ecPoint.bytes
}