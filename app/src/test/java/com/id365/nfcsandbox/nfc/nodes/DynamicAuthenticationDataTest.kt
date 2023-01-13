package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.SecretKeys
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP384r1
import com.id365.nfcsandbox.nfc.domainParameters.Point
import com.id365.nfcsandbox.toHexArray
import net.bytebuddy.utility.JavaConstant.Dynamic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.spongycastle.jce.ECNamedCurveTable
import java.math.BigInteger
import java.security.spec.ECPoint
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class DynamicAuthenticationDataTest {

    @Test
    fun testDynamicAuthenticationDataCanBeCreated() {
        val dynamicAuthenticationData =
            DynamicAuthenticationData("8141047ACF3EFC982EC45565A4B155129EFBC74650DCBFA6362D896FC70262E0C2CC5E544552DCB6725218799115B55C9BAA6D9F6BC3A9618E70C25AF71777A9C4922D".toHexArray())
        assertEquals(0x7c, dynamicAuthenticationData.tag)
        assertEquals(0x43, dynamicAuthenticationData.len)
        assertEquals("8141047ACF3EFC982EC45565A4B155129EFBC74650DCBFA6362D896FC70262E0C2CC5E544552DCB6725218799115B55C9BAA6D9F6BC3A9618E70C25AF71777A9C4922D", dynamicAuthenticationData.children.first().bytes.formatString)
        assertTrue(dynamicAuthenticationData.children.first() is MappingData)
    }

    @Test
    fun getBytes() {
        val authToken = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)
        val dynamicAuthenticationData = DynamicAuthenticationData(
            AuthenticationToken(authToken)
        )
        val expectedBytes = "7C0A85080102030405060708"
        val actual = dynamicAuthenticationData.bytes.formatString

        assertEquals(expectedBytes, actual)
    }

    @Test
    fun getBytes2() {
        val authToken = AuthenticationToken(byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)).bytes
        val dynamicAuthenticationData = DynamicAuthenticationData(
            authToken
        )
        val expectedBytes = "7C0A85080102030405060708"
        val actual = dynamicAuthenticationData.bytes.formatString

        assertEquals(expectedBytes, actual)
    }

    @Test
    fun getBytesAuthToken() {
        val authToken = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)
        val token = AuthenticationToken(authToken)
        val expectedBytes = "85080102030405060708"
        val actual = token.bytes.formatString
        assertEquals(expectedBytes, actual)
    }

    @Test
    fun getBytesMappingData() {
        val curve = BrainpoolP384r1()
        val secretKey = Random.nextBytes(32)
        val ecCurve = ECNamedCurveTable.getParameterSpec(curve.stdName)
        val publicKey = ecCurve.g.multiply(BigInteger(1, secretKey)).normalize()
        // val publicKey = curve.g * BigInteger(1, secretKey)
        val secretKeys = SecretKeys(ECNamedCurveTable.getParameterSpec(curve.stdName), seed = secretKey)
        val mappingData = MappingData(4, secretKeys.publicKey.normalize())

        val dynamicAuthenticationDataBytes = DynamicAuthenticationData(mappingData).bytes

        val parsed = DynamicAuthenticationData(dynamicAuthenticationDataBytes.drop(2))
        assertTrue(parsed.children.first() is MappingData)
        val parsedMd = parsed.children.first() as MappingData
        assertEquals(mappingData, parsedMd)
        val pointFromMd = ecCurve.curve.createPoint(parsedMd.x, parsedMd.y).normalize()
        val pkX = publicKey.xCoord.encoded.formatString
        val pkY = publicKey.yCoord.encoded.formatString
        assertEquals(publicKey, pointFromMd)
    }
}