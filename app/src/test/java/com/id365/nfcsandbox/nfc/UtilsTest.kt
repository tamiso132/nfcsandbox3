package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.Utils.kdfAES128
import com.id365.nfcsandbox.nfc.Utils.kdfAES128mac
import com.id365.nfcsandbox.toHexArray
import org.junit.Assert.*

import org.junit.Test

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
}