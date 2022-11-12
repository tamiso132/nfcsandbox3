package com.id365.nfcsandbox.nfc.domainParameters

import com.id365.nfcsandbox.nfc.domainParameters.Utils.toBinaryString
import org.junit.Assert.assertEquals
import org.junit.Test

internal class UtilsTest {

    @Test
    fun mod_inv() {
    }

    @Test
    fun egcd() {
    }

    @Test
    fun testByteToBinaryString() {
        val b: Byte = 1
        val expected = "00000001"
        val actual = b.toBinaryString()
        assertEquals(expected, actual)

        val b2: Byte = -127
        val expected2 = "10000001"
        val actual2 = b2.toBinaryString()
        assertEquals(expected2, actual2)

        val b3: Byte = 0xAA.toByte()
        val expected3 = "10101010"
        val actual3 = b3.toBinaryString()
        assertEquals(expected3, actual3)

        val b4: Byte = 0x77
        val expected4 = "01110111"
        val actual4 = b4.toBinaryString()
        assertEquals(expected4, actual4)
    }
}