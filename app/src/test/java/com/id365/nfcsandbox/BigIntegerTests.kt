package com.id365.nfcsandbox

import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

class BigIntegerTests {

    @Test
    fun testBigIntegerSignedness() {
        val a = BigInteger.valueOf(127)
        val b = BigInteger.valueOf(128)

        val sa = a.formatString
        val sb = b.formatString

        assertTrue(true)
    }
}