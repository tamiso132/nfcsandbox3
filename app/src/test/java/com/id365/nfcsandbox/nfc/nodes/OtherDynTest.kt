package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.formatString
import org.junit.Assert.*

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OtherDynTest {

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
}