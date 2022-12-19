package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.toUByteArray
import org.spongycastle.math.ec.ECPoint
import java.math.BigInteger

open class MappingData(
    val point: Byte,
    val x: BigInteger,
    val y: BigInteger,
) : ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())
    constructor(input: ByteArray): this(
        point = input.first(),
        x = BigInteger(1, input.drop(1).take((input.size-1)/2).toByteArray()),
        y = BigInteger(1, input.drop(1).drop((input.size-1)/2).toByteArray())
    )

    constructor(point: Byte, publicKey: ByteArray) : this(
        byteArrayOf(point, *publicKey)
    )

    constructor(point: Byte, publicKey: ECPoint) : this(
        point = point,
        x = publicKey.xCoord.toBigInteger(),
        y = publicKey.yCoord.toBigInteger(),
    )

    override val name: String = javaClass.simpleName
    override val tag: Int = 0x81
    override val len: Int = 1 + x.toUByteArray().size + y.toUByteArray().size
    override val bytes: ByteArray = byteArrayOf(tag.toByte(), len.toByte(), point, *x.toUByteArray(), *y.toUByteArray())
    override val children: List<ITag>
        get() = emptyList()

    override fun toString(): String = "$name, point: $point x: ${x.formatString}, y: ${y.formatString}"

    override fun equals(other: Any?): Boolean {
        return if (other is MappingData) {
            point == other.point && x == other.x && y == other.y
        } else false
    }

    override fun hashCode(): Int {
        var result = point.toInt()
        result = 31 * result + x.hashCode()
        result = 31 * result + y.hashCode()
        return result
    }
}

