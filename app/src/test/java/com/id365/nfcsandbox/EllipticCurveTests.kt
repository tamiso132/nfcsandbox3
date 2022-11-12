package com.id365.nfcsandbox

import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP256r1
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.spongycastle.jce.provider.BouncyCastleProvider
import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.util.stream.Stream

@RunWith(RobolectricTestRunner::class)
class EllipticCurveTests {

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