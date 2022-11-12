package com.id365.nfcsandbox.nfc.nodes

class EphemeralPublicKey(
    data: ByteArray
) : MappingData(data) {
    constructor(input: List<Byte>) : this(input.toByteArray())

    constructor(point: Byte, publicKey: ByteArray) : this(
        byteArrayOf(
            point,
            *publicKey,
        )
    )

    override val tag: Int
        get() = 0x83
}