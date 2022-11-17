package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP384r1
import com.id365.nfcsandbox.nfc.domainParameters.Point
import com.id365.nfcsandbox.toHexArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.math.BigInteger
import kotlin.random.Random


@RunWith(RobolectricTestRunner::class)
internal class SecretKeysTest {

    @Test
    fun getPublicKey() {
        val curve = BrainpoolP384r1()
        for(i in 0..1000) {
            val secretKeys = SecretKeys(curve.stdName)
            val size = secretKeys.publicKey.size
            val point = Point(
                curve,
                BigInteger(1, secretKeys.publicKey.take(size / 2).toByteArray()),
                BigInteger(1, secretKeys.publicKey.drop(size / 2).toByteArray())
            )
            val pk = secretKeys.publicKey.formatString
            assertTrue("size: $size, public key: $pk", point.isOnTheCurve())
        }
    }

    @Test
    fun testPublicKey() {
        val curve = BrainpoolP384r1()
        for(i in 0..1000) {
            val sk = BigInteger(1, Random.nextBytes(32))
            val point = curve.g * sk
            assertTrue(point.isOnTheCurve())
        }
    }

    @Test
    fun testPublicKey2() {
        val curve = BrainpoolP384r1()
        for(i in 0..1000) {
            val sk = BigInteger(1, Random.nextBytes(32))
            val point = curve.g * sk
            val pk = point.xbytes
            val pk2 = point.ybytes
            val point2 = Point(curve, BigInteger(1, pk), BigInteger(1, pk2))
            assertTrue(point.isOnTheCurve())
            assertTrue(point2.isOnTheCurve())
            assertEquals(point, point2)

            val pkAlt = point.xbytes.padTo(point.ybytes.size) + point.ybytes.padTo(point.xbytes.size)
            val size = pkAlt.size
            val half = size / 2
            val pkAltX = pkAlt.take(half).toByteArray()
            val pkAltY = pkAlt.drop(half).toByteArray()
            val point3 = Point(curve, BigInteger(1, pkAltX), BigInteger(1, pkAltY))
            assertTrue("$i, $size\n$point\n$point3\n${pk.formatString}\n${pk2.formatString}", point3.isOnTheCurve())
            assertEquals(point, point3)
        }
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
}