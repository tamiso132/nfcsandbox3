package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP384r1
import com.id365.nfcsandbox.nfc.domainParameters.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.spongycastle.asn1.teletrust.TeleTrusTObjectIdentifiers.brainpoolP384r1
import org.spongycastle.crypto.agreement.ECDHBasicAgreement
import org.spongycastle.crypto.agreement.ECDHCBasicAgreement
import org.spongycastle.crypto.generators.ECKeyPairGenerator
import org.spongycastle.crypto.params.ECDomainParameters
import org.spongycastle.crypto.params.ECKeyGenerationParameters
import org.spongycastle.crypto.params.ECPrivateKeyParameters
import org.spongycastle.jce.ECNamedCurveTable
import org.spongycastle.jce.provider.BouncyCastleProvider
import org.spongycastle.math.ec.ECPoint
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.security.Security
import java.security.spec.ECGenParameterSpec
import javax.crypto.KeyAgreement
import kotlin.random.Random


@RunWith(RobolectricTestRunner::class)
internal class SecretKeysTest {

    @Test
    fun testPublicKey() {
        val curve = BrainpoolP384r1()
        for (i in 0..100) {
            val sk = BigInteger(1, Random.nextBytes(32))
            val point = curve.g * sk
            assertTrue(point.isOnTheCurve())
        }
    }

    @Test
    fun testPublicKey2() {
        val curve = BrainpoolP384r1()
        for (i in 0..1000) {
            val sk = BigInteger(1, Random.nextBytes(32))
            val point = curve.g * sk
            val pk = point.xbytes
            val pk2 = point.ybytes
            val point2 = Point(curve, BigInteger(1, pk), BigInteger(1, pk2))
            assertTrue(point.isOnTheCurve())
            assertTrue(point2.isOnTheCurve())
            assertEquals(point, point2)

            val pkAlt =
                point.xbytes.padTo(point.ybytes.size) + point.ybytes.padTo(point.xbytes.size)
            val size = pkAlt.size
            val half = size / 2
            val pkAltX = pkAlt.take(half).toByteArray()
            val pkAltY = pkAlt.drop(half).toByteArray()
            val point3 = Point(curve, BigInteger(1, pkAltX), BigInteger(1, pkAltY))
            assertTrue(
                "$i, $size\n$point\n$point3\n${pk.formatString}\n${pk2.formatString}",
                point3.isOnTheCurve()
            )
            assertEquals(point, point3)
        }
    }

    @Test
    fun testKeysFromMyAlg() {
        val keysA = SecretKeys("brainpoolp384r1")
        val keysB = SecretKeys("brainpoolp384r1")

        val secretA = keysA.sharedSecret(keysB.publicKey)
        val secretB = keysB.sharedSecret(keysA.publicKey)

        assertTrue(secretA.equals(secretB))
    }

    @Test
    fun testKeysFromSpongyCastle() {
        Security.addProvider(BouncyCastleProvider())

        val kpgen = KeyPairGenerator.getInstance("ECDH", "BC")

        kpgen.initialize(ECGenParameterSpec(brainpoolP384r1.id), SecureRandom())


        val pairA = kpgen.generateKeyPair()
        val pairB = kpgen.generateKeyPair()

        val keyAgreement = KeyAgreement.getInstance("ECDH", "BC")
        keyAgreement.init(pairA.private)
        keyAgreement.doPhase(pairB.public, true)
        val secret = keyAgreement.generateSecret()

        val ka2 = KeyAgreement.getInstance("ECDH", "BC")
        ka2.init(pairB.private)
        ka2.doPhase(pairA.public, true)
        val secret2 = ka2.generateSecret()

        assertTrue(secret.contentEquals(secret2))
    }

    @Test
    fun testSpongyCastleGetFirstSecret() {

        // Second step: Use secret to create a new generator
        val curve = ECNamedCurveTable.getParameterSpec(brainpoolP384r1.id).curve
        val ecSpec = ECNamedCurveTable.getParameterSpec(brainpoolP384r1.id)
        val domainParameters = ECDomainParameters(
            curve,
            ecSpec.g,
            curve.order,
            curve.cofactor
        )

        val kpGen = ECKeyPairGenerator()
        kpGen.init(ECKeyGenerationParameters(domainParameters, SecureRandom()))

        val pairA = kpGen.generateKeyPair()
        val pairB = kpGen.generateKeyPair()
        val ka = ECDHBasicAgreement()
        val kac = ECDHCBasicAgreement()
        ka.init(pairA.private)
        val answer = ka.calculateAgreement(pairB.public)

        ka.init(pairB.private)
        val answer2 = ka.calculateAgreement(pairA.public)
        val sAnswer = answer.toByteArray()
        val sAnswer2 = answer2.toByteArray()
        assertEquals(answer, answer2)
    }

    @Test
    fun testSpongyCastleTestBasicECOperations() {
        val ec = ECNamedCurveTable.getParameterSpec(brainpoolP384r1.id)
        val sk = BigInteger(1, Random.nextBytes(32))
        val point = ec.g
        val pk = (point * sk).normalize()
        val x = pk.xCoord.encoded.formatString
        val y = pk.yCoord.encoded.formatString

        val curve = BrainpoolP384r1()
        val pk2 = curve.g * sk
        val mx = pk2.x.toByteArray().formatString
        val my = pk2.y.toByteArray().formatString

        assertEquals(x, mx)
        assertEquals(y, my)
    }

    operator fun ECPoint.times(other: BigInteger): ECPoint = multiply(other)

    @Test
    fun testEphemeralKeysFromSpongyCastle() {
        /*
        // First step: Generate keys, and produce a secret
        Security.addProvider(BouncyCastleProvider())
        val kpGen = KeyPairGenerator.getInstance("ECDH", "BC")
        kpGen.initialize(ECGenParameterSpec(brainpoolP384r1.id), SecureRandom())

        val pairA = kpGen.generateKeyPair()
        val pairB = kpGen.generateKeyPair()
        val nonce = Random.nextBytes(16)
        val ka = KeyAgreement.getInstance("ECDH", "BC")
        ka.init(pairA.private)
        ka.doPhase(pairB.public, true)
        val secret = ka.generateSecret()
        val x = secret.take(secret.size / 2).toByteArray()
        val y = secret.drop(secret.size / 2).toByteArray()

        // Second step: Use secret to create a new generator
        val curve = ECNamedCurveTable.getParameterSpec(brainpoolP384r1.id).curve
        val ecSpec = ECNamedCurveTable.getParameterSpec(brainpoolP384r1.id)
        val h = curve.validatePoint(BigInteger(1, x), BigInteger(1, y))
        val ecPoint = ecSpec.g.multiply(BigInteger(1, nonce)).add(h)
        val domainParameters = ECDomainParameters(
            curve,
            ecPoint,
            curve.order,
            curve.cofactor
        )

        val ekpGen = ECKeyPairGenerator()
        ekpGen.init(ECKeyGenerationParameters(domainParameters, SecureRandom()))
        val ePairA = ekpGen.generateKeyPair()
        val ePairB = ekpGen.generateKeyPair()

        val eka = ECDHCBasicAgreement()
        eka.init(ePairA.private)
        val answer = eka.calculateAgreement(ePairB.public)

        val eka2 = ECDHBasicAgreement()
        eka2.init(ePairB.private)
        val answer2 = eka2.calculateAgreement(ePairA.public)

        assertEquals(answer, answer2)*/
    }

    @Test
    fun testKeysFromOpenSSL() {
        //val keys =
    }

    @Test
    fun getParameterSpec() {
    }

    @Test
    fun sharedSecret() {
    }


    private fun ByteArray.padTo(n: Int): ByteArray {
        return if (n - size > 0) ByteArray(n - size) { 0 } + this
        else this
    }

    private val ECPoint.size: Int
    get() {
        val x = xCoord.toBigInteger().toByteArray()
        val y = yCoord.toBigInteger().toByteArray()
        return (x+y).size
    }
}