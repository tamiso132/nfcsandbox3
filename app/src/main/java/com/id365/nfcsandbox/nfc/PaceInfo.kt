package com.id365.nfcsandbox.nfc

data class PaceInfo(
    val data: ByteArray
) {

    constructor() : this(data = byteArrayOf(0))
}

enum class Identifiers {
    id_PACE_DH_GM_3DES_CBC_CBC
}