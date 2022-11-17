package com.id365.nfcsandbox.nfc.domainParameters


import org.spongycastle.jce.provider.BouncyCastleProvider
import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.spec.ECFieldFp
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec


abstract class EllipticCurve {

    val spec: ECParameterSpec by lazy {
        val a = AlgorithmParameters.getInstance("EC", BouncyCastleProvider())
        a.init(ECGenParameterSpec(stdName))
        a.getParameterSpec(ECParameterSpec::class.java)
    }

    val p by lazy { (spec.curve.field as ECFieldFp).p }
    val a by lazy { spec.curve.a }
    val b by lazy { spec.curve.b }
    val field by lazy { spec.curve.field }
    val g: Point
    get() = Point(this)

    abstract val stdName: String

    fun isOnTheCurve(x: BigInteger, y: BigInteger): Boolean {
        val left = y.modPow(BigInteger.valueOf(2), p)
        val right = (x.pow(3) + spec.curve.a * x + spec.curve.b).mod(p)
        return left == right
    }

    override fun equals(other: Any?): Boolean {
        return if (other is EllipticCurve) {
            a == other.a && b == other.b && field == other.field
        } else {
            false
        }
    }

    override fun toString(): String = stdName
}
