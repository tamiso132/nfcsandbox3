package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.nfc.domainParameters.Point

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

    constructor(ucpoint: Byte, point: Point): this(
        byteArrayOf(
            ucpoint,
            *point.coordinates,
        )
    )

    override val tag: Int
        get() = 0x86
}