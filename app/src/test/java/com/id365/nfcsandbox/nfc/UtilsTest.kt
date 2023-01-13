package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.Utils.getMatchingChildren
import com.id365.nfcsandbox.nfc.Utils.kdfAES128
import com.id365.nfcsandbox.nfc.Utils.kdfAES128mac
import com.id365.nfcsandbox.nfc.nodes.DynamicAuthenticationData
import com.id365.nfcsandbox.nfc.nodes.EncryptedNonce
import com.id365.nfcsandbox.nfc.nodes.MappingData
import com.id365.nfcsandbox.toHexArray
import net.bytebuddy.utility.JavaConstant.Dynamic
import org.junit.Assert.*

import org.junit.Test
import java.math.BigInteger

class UtilsTest {

    @Test
    fun testkdfAES128() {
        val sharedSecret = "28768D20701247DAE81804C9E780EDE582A9996DB4A315020B2733197DB84925".toHexArray()
        val expectedResult = "F5F0E35C0D7161EE6724EE513A0D9A7F"

        val hashed = kdfAES128(seed = sharedSecret).formatString

        assertEquals(expectedResult, hashed)
    }

    @Test
    fun testkdfAES128mac() {
        val sharedSecret = "28768D20701247DAE81804C9E780EDE582A9996DB4A315020B2733197DB84925".toHexArray()
        val expectedResult = "FE251C7858B356B24514B3BD5F4297D1"

        val hashed = kdfAES128mac(seed = sharedSecret).formatString

        assertEquals(expectedResult, hashed)
    }

    @Test
    fun testGetMatchingChildren() {
        val testData = listOf(
            DynamicAuthenticationData(EncryptedNonce("0102030405060708".toHexArray()).bytes),
            DynamicAuthenticationData(MappingData(
                4,
                BigInteger(1, "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57".toHexArray()),
                BigInteger(1, "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54".toHexArray())
            ).bytes),
        )
        val encryptedNonce: EncryptedNonce = testData.getMatchingChildren()
        val mappingData: MappingData = testData.getMatchingChildren()

        assertTrue(encryptedNonce is EncryptedNonce)
        assertTrue(mappingData is MappingData)
    }
}