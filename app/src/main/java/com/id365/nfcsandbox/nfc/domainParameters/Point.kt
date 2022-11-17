package com.id365.nfcsandbox.nfc.domainParameters

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.Utils.padTo
import com.id365.nfcsandbox.nfc.domainParameters.Utils.mod_inv
import com.id365.nfcsandbox.nfc.domainParameters.Utils.toBitString
import com.id365.nfcsandbox.toHexArray
import java.math.BigInteger

open class Point(
    val curve: EllipticCurve,
    x: BigInteger = curve.spec.generator.affineX,
    y: BigInteger = curve.spec.generator.affineY,
) {

    constructor(curve: EllipticCurve, x: String, y: String): this(curve,
        BigInteger(1, x.toHexArray()),
        BigInteger(1, y.toHexArray())
    )
    constructor(curve: EllipticCurve, x: ByteArray, y: ByteArray): this(curve,
        BigInteger(1, x),
        BigInteger(1, y)
    )
    constructor(curve: EllipticCurve, x: List<Byte>, y: List<Byte>): this(curve,
        BigInteger(1, x.toByteArray()),
        BigInteger(1, y.toByteArray())
    )

    val x: BigInteger = x.mod(curve.p)
    val y: BigInteger = y.mod(curve.p)

    val xbytes: ByteArray
    get() = x.toByteArray().dropWhile { it == 0.toByte() }.toByteArray()

    val ybytes: ByteArray
    get() = y.toByteArray().dropWhile { it == 0.toByte() }.toByteArray()

    val coordinates: ByteArray
    get() = xbytes.padTo(ybytes.size) + ybytes.padTo(xbytes.size)

    private fun _m(p: Point, q: Point): BigInteger {
        return if (p.x == q.x) {
            (BigInteger.valueOf(3) * p.x.pow(2) + curve.a) * mod_inv(
                BigInteger.valueOf(2) * p.y,
                curve.p
            )
        } else {
            (p.y - q.y) * mod_inv(p.x - q.x, curve.p)
        }
    }

    open operator fun plus(other: Point): Point {
        return if (x == other.x && y != other.y) {
            Inf(curve)
        } else if (curve == other.curve) {
            val m = _m(this, other)
            val xR = (m.pow(2) - x - other.x).mod(curve.p)
            val yR = (-(y + m * (xR - x))).mod(curve.p)
            Point(curve, xR, yR)
        } else {
            throw ArithmeticException("Cannot add points belonging to different curves")
        }
    }

    open operator fun minus(other: Point): Point = plus(
        Point(
            other.curve,
            other.x,
            -(other.y.mod(curve.p))
        )
    )

    open operator fun plus(other: Inf): Point = this
    open operator fun minus(other: Inf): Point = this

    operator fun times(other: BigInteger): Point {
        var addend = if (other < BigInteger.ZERO) {
            Point(curve, x, -y.mod(curve.p))
        } else {
            this
        }
        var result: Point = Inf(curve)

        val bitString = other.toBitString()
        for(bit in bitString) {
            if (bit == '1') {
                result += addend
            }
            val sResult = result.toString()
            addend += addend
        }
        if (!result.isOnTheCurve()) {
            Log.w(DebugTAG, "Resulting point $this is not on the curve!")
        }
        return result
    }

    override fun toString(): String = "curve: $curve, x: ${x.toByteArray().formatString}, y: ${y.toByteArray().formatString}"

    override fun equals(other: Any?): Boolean {
        return if (other is Point) {
            curve == other.curve && x == other.x && y == other.y
        } else false
    }

    fun isOnTheCurve(): Boolean = curve.isOnTheCurve(x, y)
}