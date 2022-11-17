package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.domainParameters.Point

class EphemeralPublicKey(
    val point: Byte,
    val x: ByteArray,
    val y: ByteArray,
) : ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())
    constructor(input: ByteArray): this(
        point = input.first(),
        x = input.drop(1).take((input.size-1)/2).toByteArray(),
        y = input.drop(1).drop((input.size-1)/2).toByteArray()
    )

    constructor(point: Byte, publicKey: ByteArray) : this(
        byteArrayOf(point, *publicKey)
    )

    constructor(ucpoint: Byte, point: Point): this(
        byteArrayOf(
            ucpoint,
            *point.coordinates,
        )
    )

    override val name: String
        get() = javaClass.simpleName
    override val tag: Int
        get() = 0x83
    override val len: Int
        get() = 1 + x.size + y.size
    override val bytes: ByteArray
        get() = byteArrayOf(tag.toByte(), len.toByte(), point, *x, *y)

    override fun toString(): String = "$name, point: $point x: ${x.formatString}, y: ${y.formatString}"

    override fun equals(other: Any?): Boolean {
        return if (other is MappingData) {
            point == other.point && x.contentEquals(other.x) && y.contentEquals(other.y)
        } else false
    }
}