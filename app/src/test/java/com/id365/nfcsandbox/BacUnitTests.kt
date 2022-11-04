package com.id365.nfcsandbox

import com.id365.nfcsandbox.nfc.*
import org.junit.Test

import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(RobolectricTestRunner::class)
class BacUnitTests {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun byteTest() {
        val byte = "a4".toUByte(radix = 16).toByte()
        assertEquals(0xa4.toByte(), byte)
    }


    @Test
    fun testArray() {
        val bytes = "00a4040c07a0000002471001"

        val asHex = bytes.toHexArray()

        val shouldBe = byteArrayOf(
            0x00,
            0xa4.toByte(),
            0x04,
            0x0c,
            0x07,
            0xa0.toByte(),
            0x0,
            0x0,
            0x2,
            0x47,
            0x10,
            0x1
        )


        assertArrayEquals(shouldBe, asHex)
    }

    @Test
    fun testApdu() {
        val expected = "00b01c00".toHexArray()
        val actual = ChipRequest.Apdu(0x00, 0xb0.toByte(), 0x1c, 0x00)

        assertArrayEquals(expected, actual.toByteArray())
    }

    @Test
    fun testApdu2() {
        val expected = "00b01c0000".toHexArray()
        val actual = ChipRequest.Apdu(0x00, 0xb0.toByte(), 0x1c, 0x00, le = 0x00)

        assertArrayEquals(expected, actual.toByteArray())
    }

    @Test
    fun testFoo() {
        val first = "00112233445566778899aabbccddeeff".toHexArray()
        val shouldBe = byteArrayOf(
            0x00,
            0x11,
            0x22,
            0x33,
            0x44,
            0x55,
            0x66,
            0x77,
            0x88.toByte(),
            0x99.toByte(),
            0xaa.toByte(),
            0xbb.toByte(),
            0xcc.toByte(),
            0xdd.toByte(),
            0xee.toByte(),
            0xff.toByte(),
        )

        assertArrayEquals(shouldBe, first)

        val second = first.take(16).toByteArray()

        assertArrayEquals(shouldBe, second)
    }

    @Test
    fun testSha1() {
        val kSeed = "239AB9CB282DAF66231DC5A4DF6BFBAE".toHexArray()
        val c = "00000001".toHexArray()


        val sha1 = Utils.generateSha1(kSeed + c)
        assertArrayEquals("AB94FCEDF2664EDFB9B291F85D7F77F27F2F4A9D".toHexArray(), sha1)
    }

    @Test
    fun testGetEncryptionKeys() {
        val kSeed = "239AB9CB282DAF66231DC5A4DF6BFBAE".toHexArray()
        val c = "00000001".toHexArray()

        val result = Utils.getEncryptionKey(kSeed, c)
        val kA = result.take(8).toByteArray()
        val kB = result.drop(8).take(8).toByteArray()

        val expectedA = "AB94FDECF2674FDF".toHexArray()
        val expectedB = "B9B391F85D7F76F2".toHexArray()

        assertArrayEquals(expectedA, kA)
        assertArrayEquals(expectedB, kB)
    }

    @Test
    fun testGetTripleDESKey() {
        val kSeed = "239AB9CB282DAF66231DC5A4DF6BFBAE".toHexArray()
        val kEnc = Utils.getEncryptionKey(kSeed)

        val expected = "AB94FDECF2674FDFB9B391F85D7F76F2"
        assertEquals(expected, kEnc.formattedString())
    }

    @Test
    fun testGetKmac() {
        val kSeed = "239AB9CB282DAF66231DC5A4DF6BFBAE".toHexArray()
        val kEnc = Utils.getMACcomputationKey(kSeed)

        val expected = "7962D9ECE03D1ACD4C76089DCE131543"
        assertEquals(expected, kEnc.formattedString())
    }

    @Test
    fun testDeriveBasicAccessKeysFromMrz() {
        val sha1 = Utils.generateSha1("L898902C<369080619406236".toByteArray())
        val expected = "239AB9CB282DAF66231DC5A4DF6BFBAEDF477565".toHexArray()

        assertArrayEquals(sha1, expected)
    }

    @Test
    fun testGetCheckedNumber() {
        val testString = "EA0095745"

        val result = Mrz.getCheckedNumber(testString)
        val expected = 6

        assertEquals(expected, result)
    }
    @Test
    fun testGetCheckedNumberDOB() {
        val testString = "880428"

        val result = Mrz.getCheckedNumber(testString)
        val expected = 2

        assertEquals(expected, result)
    }
    @Test
    fun testGetCheckedNumberDOE() {
        val testString = "270331"

        val result = Mrz.getCheckedNumber(testString)
        val expected = 6

        assertEquals(expected, result)
    }

    @Test
    fun testTripleDESEncrypt() {
        val exc = "72C29C2371CC9BDB65B779B8E8D37B29ECC154AA56A8799FAE2F498F76ED92F2"
        val s = "781723860C06C2264608F919887022120B795240CB7049B01C19B33E32804F0B"
        val kEnc = "AB94FDECF2674FDFB9B391F85D7F76F2"

        assertEquals(exc, TripleDES(kEnc.toHexArray(), s.toHexArray()).encrypted.formattedString())
    }

    @Test
    fun testGenerateEifd() {
        val rndIc = "4608F91988702212".toHexArray()

        val rndIfd = "781723860C06C226".toHexArray()
        val kIfd = "0B795240CB7049B01C19B33E32804F0B".toHexArray()

        val s = rndIfd + rndIc + kIfd

        val expectedS = "781723860C06C2264608F919887022120B795240CB7049B01C19B33E32804F0B".toHexArray()
        assertArrayEquals(expectedS, s)

        val mrzInfo = Mrz(
            doc = "L898902C<",
            dob = "690806",
            doe = "940623",
        ).toString()
        val expectedMrz = "L898902C<369080619406236"
        assertEquals(expectedMrz, mrzInfo)

        val hSha1 = Utils.generateSha1(mrzInfo.toByteArray())
        val expectedHash = "239AB9CB282DAF66231DC5A4DF6BFBAEDF477565"
        assertEquals(expectedHash, hSha1.formattedString())

        val kSeed = hSha1.take(16).toByteArray()
        val _kEnc = Utils.getEncryptionKey(kSeed)
        val expectedkEnc = "AB94FDECF2674FDFB9B391F85D7F76F2".toHexArray()
        assertArrayEquals(expectedkEnc, _kEnc)

        val kEnc = _kEnc + _kEnc.take(8)


        val eifd = TripleDES(kEnc, s).encrypted
        val expected = "72C29C2371CC9BDB65B779B8E8D37B29ECC154AA56A8799FAE2F498F76ED92F2".toHexArray()

        assertArrayEquals(expected, eifd)
    }

    @Test
    fun testGenerateMifd() {
        val kSeed = "239AB9CB282DAF66231DC5A4DF6BFBAE".toHexArray()
        val kMac = Utils.getMACcomputationKey(kSeed)
        val expectedkMac = "7962D9ECE03D1ACD4C76089DCE131543".toHexArray()
        assertArrayEquals(expectedkMac, kMac)

        val eIfd = "72C29C2371CC9BDB65B779B8E8D37B29ECC154AA56A8799FAE2F498F76ED92F2".toHexArray()
        val mIfd = Hmac(kMac, eIfd).encrypted.formattedString()
        val mIfdexpected = "5F1448EEA8AD90A7"
        assertEquals(mIfdexpected, mIfd)
    }

    @Test
    fun testCreateExternalAuthenticateCommand() {
        val eIfd = "72C29C2371CC9BDB65B779B8E8D37B29ECC154AA56A8799FAE2F498F76ED92F2"
        val mIfd = "5F1448EEA8AD90A7"

        val expectedCmdData = "72C29C2371CC9BDB65B779B8E8D37B29ECC154AA56A8799FAE2F498F76ED92F25F1448EEA8AD90A7"

        assertEquals(expectedCmdData, eIfd + mIfd)
    }

    @Test
    fun testBACExternalAuthenticate() {
        val mrzInfo = Mrz(
            doc = "L898902C<",
            dob = "690806",
            doe = "940623",
        ).toString()
        val rndIfd = "781723860C06C226".toHexArray()
        val kIfd = "0B795240CB7049B01C19B33E32804F0B".toHexArray()
        val bac = BAC(
            rndIc = "4608F91988702212".toHexArray(),
            mrzInfo = mrzInfo,
        )
        val result = bac.getChallengeResponse(
            rndIfd = rndIfd,
            kIfd = kIfd,
        ).formattedString()

        val expected = "008200002872C29C2371CC9BDB65B779B8E8D37B29ECC154AA56A8799FAE2F498F76ED92F25F1448EEA8AD90A7289000"
        assertEquals(expected, result)
    }
}