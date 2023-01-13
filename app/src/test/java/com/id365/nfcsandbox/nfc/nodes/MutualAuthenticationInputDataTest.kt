package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.AESmac
import com.id365.nfcsandbox.nfc.AuthenticationKeys
import com.id365.nfcsandbox.nfc.EphemeralSecretKeys
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP256r1
import com.id365.nfcsandbox.nfc.domainParameters.Point
import com.id365.nfcsandbox.toHexArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.spongycastle.jce.ECNamedCurveTable
import java.math.BigInteger

@RunWith(RobolectricTestRunner::class)
class MutualAuthenticationInputDataTest {

    @Test
    fun getBytes() {
        val oid = PACEOid("04007F00070202040202".toHexArray())
        val ecPoint = EllipticCurvePoint(
            point = 4,
            publicKey = "9E880F842905B8B3181F7AF7CAA9F0EFB743847F44A306D2D28C1D9EC65DF6DB".toHexArray()
                    + "7764B22277A2EDDC3C265A9F018F9CB852E111B768B326904B59A0193776F094".toHexArray()
        )

        val mutualAuthenticationInputData =
            MutualAuthenticationInputData(oid, ecPoint).bytes.formatString
        val expectedBytes =
            "7F494F060A04007F000702020402028641049E880F842905B8B3181F7AF7CAA9F0EFB743847F44A306D2D28C1D9EC65DF6DB7764B22277A2EDDC3C265A9F018F9CB852E111B768B326904B59A0193776F094"
        assertEquals(expectedBytes, mutualAuthenticationInputData)
    }

    @Test
    fun testOidFromString() {
        val testString = "id-PACE-ECDH-GM-AES-CBC-CMAC-128"
        val oid = PACEOid(testString)

        val test = PACEOid.fromDotNotation(testString)

        assertNotEquals("Unknown OID", oid.name)
    }

    @Test
    fun testCreateKeys() {
        val ec = ECNamedCurveTable.getParameterSpec(BrainpoolP256r1().stdName)
        val ephemeralSecretKeys = EphemeralSecretKeys(
            ec = ec,
            generator = ec.curve.createPoint(
                BigInteger(1, "8CED63C91426D4F0EB1435E7CB1D74A46723A0AF21C89634F65A9AE87A9265E2".toHexArray()),
                BigInteger(1, "8C879506743F8611AC33645C5B985C80B5F09A0B83407C1B6A4D857AE76FE522".toHexArray())
            ).normalize(),
            seed = "A73FB703AC1436A18E0CFA5ABB3F7BEC7A070E7A6788486BEE230C4A22762595".toHexArray()
        )
        val point = ephemeralSecretKeys.generator.multiply(BigInteger(1, "107CF58696EF6155053340FD633392BA81909DF7B9706F226F32086C7AFF974A".toHexArray()))
        val ss = ephemeralSecretKeys.sharedSecret(point).normalize()

        val authenticationKeys = AuthenticationKeys(
            PACEInfo(
                oid = PACEOid("id-PACE-ECDH-GM-AES-CBC-CMAC-128"),
                version = Integer(2),
                parameterId = Integer(16)
            ), ss
        )


        val ksMAC = authenticationKeys.KSmac.formatString
        val ksENC = authenticationKeys.KSenc.formatString

        val expectedEnc = "F5F0E35C0D7161EE6724EE513A0D9A7F"
        val expectedMac = "FE251C7858B356B24514B3BD5F4297D1"

        assertEquals(expectedEnc, ksENC)
        assertEquals(expectedMac, ksMAC)
    }

    @Test
    fun testGenerateTokenFromTifdAndMac() {
        val expected = "C2B0BD78D94BA866"

        val mac = "FE251C7858B356B24514B3BD5F4297D1".toHexArray()

        val aesMAC = AESmac(mac)
        val token =
            aesMAC.encrypt("7F494F060A04007F000702020402028641049E880F842905B8B3181F7AF7CAA9F0EFB743847F44A306D2D28C1D9EC65DF6DB7764B22277A2EDDC3C265A9F018F9CB852E111B768B326904B59A0193776F094".toHexArray()).formatString

        assertEquals(expected, token)
    }
}