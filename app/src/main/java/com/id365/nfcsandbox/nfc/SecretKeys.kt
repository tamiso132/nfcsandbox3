package com.id365.nfcsandbox.nfc

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.Utils.padTo
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP256r1
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP384r1
import com.id365.nfcsandbox.nfc.domainParameters.EllipticCurve
import com.id365.nfcsandbox.nfc.domainParameters.Point
import java.math.BigInteger
import kotlin.random.Random


open class SecretKeys(
    val curve: EllipticCurve,
    private val generator: Point = curve.g,
    seed: ByteArray = Random.nextBytes(32)
) {
    constructor(spec: String, seed: ByteArray = Random.nextBytes(32)) : this(
        curve = when (spec) {
            "brainpoolp256r1" -> BrainpoolP256r1()
            "brainpoolp384r1" -> BrainpoolP384r1()
            else -> throw Exception("No EC for this schema: $spec")
        },
        seed = seed
    )

    constructor(spec: String, generator: Point, seed: ByteArray = Random.nextBytes(32)) : this(
        curve = when (spec) {
            "brainpoolp256r1" -> BrainpoolP256r1()
            "brainpoolp384r1" -> BrainpoolP384r1()
            else -> throw Exception("No EC for this schema: $spec")
        },
        generator = generator,
        seed = seed
    )

    private val privateKey: ByteArray
    private var _sharedSecret: Point? = null
    private var _mappedGenerator: Point? = null

    val mappedGenerator: Point
        get() = _mappedGenerator ?: curve.g

    val sharedSecret: Point
        get() = _sharedSecret ?: generator

    open val sharedSecretBytes: ByteArray
        get() = sharedSecret.x.toByteArray() + sharedSecret.y.toByteArray()

    private val _publicKey: Point
    val publicKey: ByteArray
        get() {
            val x = _publicKey.xbytes
            val y = _publicKey.ybytes
            return if (x.size != y.size) {
                x.padTo(y.size) + y.padTo(x.size)
            } else {
                x + y
            }
        }

    fun sharedSecret(publicKey: Point) {
        val private = BigInteger(1, privateKey)
        val sharedSecret = publicKey * private
        assert(sharedSecret.isOnTheCurve())
        _sharedSecret = sharedSecret
    }

    fun sharedSecret(x: ByteArray, y: ByteArray) =
        sharedSecret(Point(curve, BigInteger(1, x), BigInteger(1, y)))

    fun sharedSecret(publicIC: ByteArray) {
        val x = publicIC.toList().take(publicIC.size / 2)
        val y = publicIC.toList().drop(publicIC.size / 2)
        val sX = x.formatString
        val sY = y.formatString
        val sPrivateKey = privateKey.formatString
        val icPublicKey = Point(curve, x, y)
        val biPrivateKey = BigInteger(1, privateKey)
        val sharedSecret = icPublicKey * biPrivateKey
        assert(sharedSecret.isOnTheCurve())
        _sharedSecret = sharedSecret
    }

    fun sharedSecret(publicIC: List<Byte>) = sharedSecret(publicIC.toByteArray())

    fun createMappedGenerator(nonce: ByteArray): Point {
        val iNonce = BigInteger(1, nonce)
        val sNonce = nonce.formatString
        if (_sharedSecret != null) {
            val mappedGenerator = generator * iNonce + _sharedSecret!!
            assert(mappedGenerator.isOnTheCurve())
            _mappedGenerator = mappedGenerator
            val sNonce = nonce.formatString
            val sGenerator = generator.toString()
            val sharedSecret = _sharedSecret.toString()
            Log.d(DebugTAG, "generator $sGenerator * $sNonce + $sharedSecret = $_mappedGenerator")
            return mappedGenerator
        } else {
            throw Exception("Attempted to map nonce before shared secret was calculated")
        }
    }

    init {
        assert(generator.isOnTheCurve())
        val sk = BigInteger(1, seed).mod(curve.p)
        val ssk = sk.toByteArray().formatString
        privateKey = (sk).toByteArray()
        val pk = generator * sk
        _publicKey = pk
        assert(pk.isOnTheCurve())
    }
}

