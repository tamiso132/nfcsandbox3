package com.id365.nfcsandbox.nfc

import org.junit.Assert.*
import org.junit.Test

class MrzTest {
    @Test
    fun testCheckedNumber() {
        val input = "XA0000002"
        val result = Mrz.getCheckedNumber(input)
        val expected = 3
        assertEquals(expected, result)
    }

    @Test
    fun testCheckedNumber2() {
        val input = "EA0010042200704036839"
        val result = Mrz.getCheckedNumber(input)
        val expected = 5
        assertEquals(expected, result)
    }

    @Test
    fun testSveaSpecimen() = testMrzToString("XA0000002", "820821", "270101", "XA0000002382082152701013")
    @Test
    fun testTD2Mrz() = testMrzToString("D23145890734", "340712", "950712", "D23145890734934071279507122")
    @Test
    fun testTD2Mrz2() = testMrzToString("L898902C<", "690806", "940623", "L898902C<369080619406236")
    @Test
    fun testTD1Mrz() = testMrzToString("D23145890734", "340712", "950712", "D23145890734934071279507122")
    @Test
    fun testTD1Mrz2() = testMrzToString("L898902C<", "690806", "940623", "L898902C<369080619406236")

    //@Test
    //fun testNBH() = testMrzToString("EA0010042200704036839", "070403", "270110", "")

    private fun testMrzToString(doc: String, dob: String, doe: String, expected: String) {
        val mrz = Mrz(doc, dob, doe).toString()
        assertEquals(expected, mrz)
    }
}