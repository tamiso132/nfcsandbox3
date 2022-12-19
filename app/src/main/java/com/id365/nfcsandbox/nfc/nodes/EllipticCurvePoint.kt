package com.id365.nfcsandbox.nfc.nodes

import org.spongycastle.math.ec.ECPoint

class EllipticCurvePoint(
    data: ByteArray
) : MappingData(data) {
    constructor(input: List<Byte>) : this(input.toByteArray())

    constructor(point: Byte, publicKey: ByteArray) : this(
        byteArrayOf(
            point,
            *publicKey,
        )
    )

    constructor(point: Byte, ecpoint: ECPoint) : this(
        point,
        ecpoint.xCoord.toBigInteger().toByteArray().dropWhile { it == 0.toByte() }
            .toByteArray() + ecpoint.yCoord.toBigInteger().toByteArray()
            .dropWhile { it == 0.toByte() }.toByteArray()
    )

    override val tag: Int
        get() = 0x86
    override val children: List<ITag>
        get() = emptyList()
}