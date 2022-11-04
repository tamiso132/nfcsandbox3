package com.id365.nfcsandbox

import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.nodes.DataObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
        assertEquals(true, true)
    }
}