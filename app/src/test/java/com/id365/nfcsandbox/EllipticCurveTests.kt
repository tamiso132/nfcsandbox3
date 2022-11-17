package com.id365.nfcsandbox

import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP256r1
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP384r1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.spongycastle.jce.provider.BouncyCastleProvider
import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.util.stream.Stream
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class EllipticCurveTests {

    @Test
    fun testBrainpoolP384r1() {
        val ec = BrainpoolP384r1()
        val skIFD = "1BF5513CD30F79261B09A2B8685FF62F33CD59CDED6FD28AA00C363E6C5EF3DD".toByteArray()
        // val skIFD = Random.nextBytes(32)
        // val skIC = Random.nextBytes(32)
        val skIC = "C019070FE1B12864B7E3CDA91C0403712E2542419594D28E8997A5C3F17E5E5E".toByteArray()
        val eskIFD = Random.nextBytes(32)
        val eskIC = Random.nextBytes(32)
        val nonce = Random.nextBytes(16)

        val strSkIFD = skIFD.formatString
        val strSkIC = skIC.formatString
        val strEskIFD = eskIFD.formatString
        val strEskIC = eskIC.formatString
        val strNonce = nonce.formatString

        val publicKeyIFD = ec.g * BigInteger(skIFD)
        assertTrue(publicKeyIFD.isOnTheCurve())

        val publicKeyIC = ec.g * BigInteger(skIC)
        assertTrue(publicKeyIC.isOnTheCurve())

        val sharedSecretIC = publicKeyIFD * BigInteger(skIC)
        val sharedSecretIFD= publicKeyIC * BigInteger(skIFD)
        assertTrue(sharedSecretIC.isOnTheCurve())
        assertTrue(sharedSecretIFD.isOnTheCurve())

        assertEquals(sharedSecretIC, sharedSecretIFD)
        val strSSicX = sharedSecretIC.x.toByteArray().formatString
        val strSSicY = sharedSecretIC.y.toByteArray().formatString

        val generator = ec.g * BigInteger(nonce) + sharedSecretIC
        assertTrue(generator.isOnTheCurve())

        val epkIFD = generator * BigInteger(eskIFD)
        val epkIC = generator * BigInteger(eskIC)
        assertTrue(epkIFD.isOnTheCurve())
        assertTrue(epkIC.isOnTheCurve())

        val essIFD = epkIC * BigInteger(eskIFD)
        val essIC = epkIFD * BigInteger(eskIC)
        assertTrue(essIFD.isOnTheCurve())
        assertTrue(essIC.isOnTheCurve())

        assertEquals(essIC, essIFD)
    }

    @Test
    fun testBrainpoolP384r1_step1() {
        val ec = BrainpoolP384r1()
        val skIFD = "1BF5513CD30F79261B09A2B8685FF62F33CD59CDED6FD28AA00C363E6C5EF3DD".toHexArray()
        val skIFDbi = BigInteger(1, skIFD).mod(ec.p)
        val publicKeyIFD = ec.g * skIFDbi
        assertTrue(publicKeyIFD.isOnTheCurve())
        val strSkIFD = skIFDbi.toByteArray().formatString

        val skIC = "C019070FE1B12864B7E3CDA91C0403712E2542419594D28E8997A5C3F17E5E5E".toHexArray()
        val skICbi = BigInteger(1, skIC).mod(ec.p)
        val publicKeyIC = ec.g * skICbi
        assertTrue(publicKeyIC.isOnTheCurve())
        val strSkIC = skICbi.toByteArray().formatString

        val sharedSecretIFD= publicKeyIC * skIFDbi
        val sharedSecretIC = publicKeyIFD * skICbi
        assertTrue(sharedSecretIC.isOnTheCurve())
        assertTrue(sharedSecretIFD.isOnTheCurve())

        val strSSicX = sharedSecretIC.x.toByteArray().formatString
        val strSSicY = sharedSecretIC.y.toByteArray().formatString

        assertEquals(sharedSecretIC, sharedSecretIFD)
    }

/*
    companion object KDFpiParameters {
        @JvmStatic
        fun testInputIsOnTheCurve(): Stream<Arguments> =
            Stream.of(
                Arguments.of(
                    "7ACF3EFC982EC45565A4B155129EFBC74650DCBFA6362D896FC70262E0C2CC5E".toBigInteger(),
                    "544552DCB6725218799115B55C9BAA6D9F6BC3A9618E70C25AF71777A9C4922D".toBigInteger(),
                ),
                Arguments.of(
                    "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57".toBigInteger(),
                    "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54".toBigInteger(),
                ),
            )
    }
    @Test
    fun testBrainpoolP256r1() {
        val ec = BrainpoolP256r1()
        val left = ec.G.last().modPow(BigInteger.TWO, ec.p)
        val right = (ec.G.first().pow(3) + ec.A * ec.G.first() + ec.B).mod(ec.p)
        assertEquals(left, right)
    }

    @Test
    fun testPrivateKeyYieldsPublicKey() {
        val ec = BrainpoolP256r1()
        val answer = (ec.G.first().pow(3) + ec.A * ec.G.first() + ec.B).mod(ec.p)
        val expected = setOf(
            "7ACF3EFC982EC45565A4B155129EFBC74650DCBFA6362D896FC70262E0C2CC5E".toBigInteger(),
            "544552DCB6725218799115B55C9BAA6D9F6BC3A9618E70C25AF71777A9C4922D".toBigInteger()
        )
        val left = expected.last().modPow(BigInteger.TWO, ec.p)
        val right = (expected.first().pow(3) + ec.A * ec.G.first() + ec.B).mod(ec.p)
        assertEquals(true, true)
    }

    @ParameterizedTest
    @MethodSource("testInputIsOnTheCurve")
    fun testInputIsOnTheCurveFun(x: BigInteger, y: BigInteger) {
        val ec = BrainpoolP256r1()
        assertTrue(ec.isOnTheCurve(x, y))
    }

    @Test
    fun testInputYieldsCoordinates() {
        val ec = BrainpoolP256r1()

        val answers = ec.computeAffineCoordinates("7F4EF07B9EA82FD78AD689B38D0BC78CF21F249D953BC46F4C6E19259C010F99".toBigInteger())

        val x = answers.first().toByteArray().formatString
        val y = answers.last().toByteArray().formatString
        assertEquals(true, true)
    }

    @Test
    fun testFoo() {
        val ec = BrainpoolP256r1()
        val t = BigInteger.valueOf(3)
        val alpha = -(t.modPow(BigInteger.valueOf(2), ec.p))
        val p1 = ec.B/ec.A
        val p2 = BigInteger.ONE + BigInteger.ONE / (alpha + alpha.pow(2))
        val partialResult = -(p1*p2).mod(ec.p)
        val xTwo = -((ec.B/ec.A) * (BigInteger.ONE + BigInteger.ONE.divide(alpha + alpha.pow(2)))).mod(ec.p)
        assertTrue(true)
    }

    @Test
    fun testBar() {
        val ec = BrainpoolP256r1()
        val t = BigInteger.valueOf(3)
        val alpha = -(t.modPow(BigInteger.valueOf(2), ec.p))
        val xTwo = -(ec.B * (BigInteger.ONE + alpha + alpha.pow(2)) * (ec.A * (alpha + alpha.pow(2)))).modPow(ec.p-BigInteger.valueOf(2), ec.p)
        assertTrue(true)
    }

    @Test
    fun testFoobar() {
        val a = AlgorithmParameters.getInstance("EC", BouncyCastleProvider())
        a.init(ECGenParameterSpec("brainpoolp256r1"))
        val p = a.getParameterSpec(ECParameterSpec::class.java)
        val g = p.generator
        val x = g.affineX.toByteArray().formatString
        val y = g.affineY.toByteArray().formatString
        assertTrue(true)
    }
 */
}