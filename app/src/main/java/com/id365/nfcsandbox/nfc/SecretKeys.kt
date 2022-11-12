package com.id365.nfcsandbox.nfc

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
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
        curve = when(spec) {
            "brainpoolp256r1" -> BrainpoolP256r1()
            "brainpoolp384r1" -> BrainpoolP384r1()
            else -> throw Exception("No EC for this schema: $spec")
        },
        seed = seed
    )
    constructor(spec: String, generator: Point, seed: ByteArray = Random.nextBytes(32)): this(
        curve = when(spec) {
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

    val publicKey: ByteArray

    fun sharedSecret(publicIC: ByteArray) {
        val x = publicIC.toList().take(publicIC.size/2)
        val y = publicIC.toList().drop(publicIC.size/2)
        val sX = x.formatString
        val sY = y.formatString
        val sPrivateKey = privateKey.formatString
        val icPublicKey = Point(curve, x, y)
        val baPrivateKey = BigInteger(1, privateKey)
        _sharedSecret = icPublicKey * baPrivateKey
    }

    fun sharedSecret(publicIC: List<Byte>) = sharedSecret(publicIC.toByteArray())

    fun createMappedGenerator(nonce: ByteArray) {
        val iNonce = BigInteger(1, nonce)
        if (_sharedSecret != null) {
            _mappedGenerator = generator * iNonce + _sharedSecret as Point
            val sNonce = nonce.formatString
            val sGenerator = generator.toString()
            val sharedSecret = _sharedSecret.toString()
            Log.d(DebugTAG, "generator $sGenerator * $sNonce + $sharedSecret = $_mappedGenerator")
        } else {
            throw Exception("Attempted to map nonce before shared secret was calculated")
        }
    }

    init {
        val sk = BigInteger(1, seed).mod(curve.p)
        val ssk = sk.toByteArray().formatString
        privateKey = (sk).toByteArray()
        val pk = generator * sk
        publicKey = pk.x.toByteArray() + pk.y.toByteArray()
    }
}

