package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.toHexArray
import org.junit.Assert.*

import org.junit.Test

class PACEOidTest {

    @Test
    fun getBytes() {
        val paceoid = PACEOid("04007F00070202040202".toHexArray()).bytes.formatString
        val expected = "060A04007F00070202040202"

        assertEquals(expected, paceoid)
    }
}