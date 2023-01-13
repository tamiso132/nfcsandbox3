package com.id365.nfcsandbox.nfc.nodes

import com.id365.nfcsandbox.toHexArray
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GenericTagTest() {
    @Test
    fun testCreateGenericTag() {
        val tag = "0022C1A40F800A04007F00070202040202830101".toHexArray()

        val genericTag = GenericTag(tag)
        val child = genericTag.children.first()
        assertTrue(child is PACEOid)
    }
}