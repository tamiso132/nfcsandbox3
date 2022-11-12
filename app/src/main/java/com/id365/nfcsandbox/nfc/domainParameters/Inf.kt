package com.id365.nfcsandbox.nfc.domainParameters

import java.math.BigInteger

class Inf(
    curve: EllipticCurve,
    x: BigInteger = BigInteger.ZERO,
    y: BigInteger = BigInteger.ZERO,
) : Point(curve, x, y) {

    override operator fun plus(other: Point) = if (other is Inf) Inf(curve) else other
    override operator fun plus(other: Inf) = Inf(curve = curve)
    override operator fun minus(other: Point) = other
    override operator fun minus(other: Inf) = Inf(curve = curve)
    override fun equals(other: Any?) = other is Inf && other.curve == curve
}