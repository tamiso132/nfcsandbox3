package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.toHexArray
import java.security.MessageDigest
import kotlin.experimental.xor

object Utils {
    fun getEncryptionKey(
        seed: ByteArray,
        c: ByteArray = "00000001".toHexArray()
    ): ByteArray {
        val concatenated = seed + c
        val hash = generateSha1(concatenated)
        val kA = hash.take(8).toByteArray().oddParity()
        val kB = hash.drop(8).take(8).toByteArray().oddParity()

        return kA + kB
    }

    fun getMACcomputationKey(
        seed: ByteArray,
        c: ByteArray = "00000002".toHexArray()
    ) : ByteArray {
        return getEncryptionKey(seed, c)
    }


    fun generateSha1(input: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-1")
        return digest.digest(input)
    }

    fun ByteArray.oddParity(): ByteArray = map {
        it.oddParity()
    }.toByteArray()

    fun Byte.oddParity(): Byte {
        return if (countOneBits().mod(2) == 0) {
            this.xor(1)
        } else
            this
    }
}