package com.id365.nfcsandbox.nfc.domainParameters

import java.math.BigInteger
import kotlin.math.abs

object Utils {

    fun mod_inv(a: BigInteger, p: BigInteger): BigInteger {
        if (a < BigInteger.ZERO) {
            return p - mod_inv(-a, p)
        }
        val (g, x, y) = egcd(a, p)
        if (g != BigInteger.ONE) throw ArithmeticException("Modular inverse does not exist")
        else return x % p
    }

    data class egcdv(val g: BigInteger, val x: BigInteger, val y: BigInteger)

    fun egcd(a: BigInteger, b: BigInteger): egcdv {
        return if (a == BigInteger.ZERO) {
            egcdv(b, BigInteger.ZERO, BigInteger.ONE)
        } else {
            val (g, y, x) = egcd(b.mod(a), a)
            egcdv(g, x - b.div(a) * y, y)
        }
    }

    private operator fun BigInteger.compareTo(i: Int) = compareTo(BigInteger.valueOf(i.toLong()))

    internal fun BigInteger.toBitString(): String {
        val ba = toByteArray()
        val bitString = ba.joinToString("") {
            it.toBinaryString()
        }
        return bitString.dropWhile { it == '0' }.reversed()
    }

    internal fun Byte.toBinaryString(): String {
        var temp = ""
        for(i in 0..7) {
            temp += abs(rotateRight(i) % 2)
        }
        return temp.reversed()
    }
}