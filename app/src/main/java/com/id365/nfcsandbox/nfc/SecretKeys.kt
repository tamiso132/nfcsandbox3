package com.id365.nfcsandbox.nfc

import org.spongycastle.asn1.teletrust.TeleTrusTObjectIdentifiers
import org.spongycastle.jce.ECNamedCurveTable
import org.spongycastle.jce.spec.ECNamedCurveParameterSpec
import org.spongycastle.math.ec.ECPoint
import java.math.BigInteger
import kotlin.random.Random


open class SecretKeys(
    val ec: ECNamedCurveParameterSpec,
    val generator: ECPoint = ec.g,
    seed: ByteArray = Random.nextBytes(32)
) {
    constructor(spec: String, generator: ECPoint, seed: ByteArray = Random.nextBytes(32)) : this(
        ec = when (spec) {
            "brainpoolp256r1" -> ECNamedCurveTable.getParameterSpec(TeleTrusTObjectIdentifiers.brainpoolP256r1.id)
            "brainpoolp384r1" -> ECNamedCurveTable.getParameterSpec(TeleTrusTObjectIdentifiers.brainpoolP384r1.id)
            else -> throw Exception("No EC for this schema: $spec")
        },
        generator = generator,
        seed = seed
    )

    constructor(spec: String) : this(
        ec = when (spec) {
            "brainpoolp256r1" -> ECNamedCurveTable.getParameterSpec(TeleTrusTObjectIdentifiers.brainpoolP256r1.id)
            "brainpoolp384r1" -> ECNamedCurveTable.getParameterSpec(TeleTrusTObjectIdentifiers.brainpoolP384r1.id)
            else -> throw Exception("No EC for this schema: $spec")
        },
    )

    private val privateKey: BigInteger

    val publicKey: ECPoint

    fun sharedSecret(other: ECPoint): ECPoint = other.multiply(privateKey)

    init {
        privateKey = BigInteger(1, seed)
        publicKey = generator.multiply(privateKey)
    }
}

