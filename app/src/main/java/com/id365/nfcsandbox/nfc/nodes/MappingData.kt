package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString

open class MappingData(
    data: ByteArray
) : ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())

    constructor(point: Byte, x: ByteArray, y: ByteArray) : this(
        byteArrayOf(
            point,
            *x,
            *y
        )
    )

    constructor(point: Byte, publicKey: ByteArray) : this(
        byteArrayOf(point, *publicKey)
    )


    val ucp = data.take(1).first()
    val x = data.drop(1).take(32).toByteArray()
    val y = data.drop(1).drop(32).toByteArray()
    override val name: String
        get() = javaClass.simpleName
    override val tag: Int
        get() = 0x81
    override val len: Int
        get() = 1 + x.size + y.size
    override val bytes: ByteArray
        get() = byteArrayOf(tag.toByte(), len.toByte(), ucp, *x, *y)

    override fun toString(): String = "$name, point: $ucp x: ${x.formatString}, y: ${y.formatString}"
}

