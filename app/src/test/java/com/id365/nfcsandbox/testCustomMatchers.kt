package com.id365.nfcsandbox

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.kotlin.argThat


class TestCustomMatchers {


    interface DummyInterface {
        fun getAnswer(input: String): String
    }

    @Test
    fun testCustomArgumentMatcher() {


        val testMock = mock(DummyInterface::class.java)

        `when`(testMock.getAnswer(argThat{
            return@argThat startsWith("foo")
        })).thenReturn("derp")
        `when`(testMock.getAnswer(argThat{
            return@argThat startsWith("bar")
        })).thenReturn("herp")
        `when`(testMock.getAnswer("asdf")).thenReturn("hjkl")

        val t1 = testMock.getAnswer("foobar")
        val t2 = testMock.getAnswer("barmenone")
        val t3 = testMock.getAnswer("asdf")

        assertEquals(t1, "derp")
        assertEquals(t2, "herp")
        assertEquals(t3, "hjkl")
    }
}