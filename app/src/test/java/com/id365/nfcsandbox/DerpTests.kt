package com.id365.nfcsandbox

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DerpTests {
    @Test
    fun testTryCatch() {
        val (a, b) =
            try {
                "asdf,hjkl".split(',')
            } catch (e: IndexOutOfBoundsException) {
                listOf("", "")
            }
        assertEquals("asdf", a)
        assertEquals("hjkl", b)
    }

    @Test
    fun testTryCatch2() = runBlocking {
        val (a, b) =
            try {
                "asdf,hjkl".split(',')
            } catch (e: IndexOutOfBoundsException) {
                listOf("", "")
            }
        assertEquals("asdf", a)
        assertEquals("hjkl", b)
    }

    @Test
    fun testTryCatch3() {
        val testString = ""
        val (a, b) = if (testString.contains(',')) {
            testString.split(',')
        } else {
            listOf("", "")
        }
            /*try {
                "".split(',', limit = 2)
            } catch (e: IndexOutOfBoundsException) {
                listOf("", "")
            } catch(e: Exception) {
                listOf("", "")
            }*/
        assertEquals("", a)
        assertEquals("", b)
    }
}