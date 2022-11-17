package com.id365.nfcsandbox

import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.nodes.DataObject
import com.id365.nfcsandbox.nfc.nodes.PACEInfo
import com.id365.nfcsandbox.nfc.nodes.SecurityInfos
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.stream.Stream

@RunWith(RobolectricTestRunner::class)
class OidUnitTests {

    @Test
    fun testOid() {
        val testString = "4.0.127.0.7.2.2.4.2.4"
        val oid = PaceObjectIdentifiers(testString)

        assertEquals(testString, oid.toString())
    }

    @Test
    fun testNode2() {
        val testString = "532a31283012060a04007f000702020402040201020201103012060a04007f000702020406040201020201109000".toHexArray()
        val node = DataObject(testString)
        assertEquals("DataObject", node.name)
        assertEquals(1, node.children.size)

        assertTrue(node.children[0] is SecurityInfos)
        val securityInfos = node.children[0] as SecurityInfos
        assertEquals("SecurityInfos", securityInfos.name)
        assertEquals(2, securityInfos.children.size)
        val paceInfo1 = securityInfos.children[0] as PACEInfo
        val paceInfo2 = securityInfos.children[1] as PACEInfo
        assertEquals("PACEInfo", paceInfo1.name)
        assertEquals("PACEInfo", paceInfo2.name)
    }

/*
    companion object KDFpiParameters {
        @JvmStatic
        fun testKDFpiArguments(): Stream<Arguments> =
            Stream.of(
                Arguments.of(
                    "T22000129",
                    "640812",
                    "101031",
                    "7E2D2A41C74EA0B38CD36F863939BFA8E9032AAD",
                    "89DED1B26624EC1E634C1989302849DD"
                ),
                Arguments.of(
                    "C11T002JM",
                    "960812",
                    "231031",
                    "894D03F148C6265E89845B218856EA34D00EF8E8",
                    "4E6F6FBF7BE748B932C7B74161BBA9DF"
                ),
            )
    }

    @ParameterizedTest
    @MethodSource("testKDFpiArguments")
    fun testKDFpiParameterized(
        doc: String, dob: String, doe: String,
        expectedSha1: String, expectedKey: String) {
        val concatenated = Mrz(doc, dob, doe).toString()
        val sha1 = Utils.generateSha1(concatenated.toByteArray())
        val kPI = Utils.kdfPI(sha1)
        val sha1String = sha1.formatString
        val skPI = kPI.formatString
        assertEquals(expectedSha1, sha1String)
        assertEquals(expectedKey, skPI)
    }

    @Test
    fun testDecryptEncryptedNonce() {
        val decrypted = "3F00C4D39D153F2B2A214A078D899B22".toHexArray()
        val key = "89DED1B26624EC1E634C1989302849DD".toHexArray()

        val encrypted = AES(key, decrypted).encrypted.formatString

        val expectedEncryptedNonce = "95A3A016522EE98D01E76CB6B98B42C3"
        assertEquals(expectedEncryptedNonce, encrypted)
    }
 */
}