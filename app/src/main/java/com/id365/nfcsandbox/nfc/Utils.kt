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

    fun generateSha256(input: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(input)
    }

    fun kdfPI(
        seed: ByteArray,
        c: ByteArray = "00000003".toHexArray()
    ): ByteArray {
        val concatenated = seed + c
        val hash = generateSha1(concatenated)
        val kA = hash.take(8).toByteArray()
        val kB = hash.drop(8).take(8).toByteArray()

        return kA + kB
    }

    fun kdfAES128(
        seed: ByteArray,
        c: ByteArray = "00000001".toHexArray()
    ): ByteArray {
        val concatenated = seed + c
        val hash = generateSha1(concatenated)
        return hash.take(16).toByteArray()
    }

    fun kdfAES128mac(
        seed: ByteArray,
        c: ByteArray = "00000002".toHexArray()
    ): ByteArray {
        return kdfAES128(seed, c)
    }

    fun kdfAES192(
        seed: ByteArray,
        c: ByteArray = "00000001".toHexArray()
    ): ByteArray {
        val concatenated = seed + c
        val hash = generateSha1(concatenated)
        return hash.take(24).toByteArray()
    }

    fun kdfAES256(
        seed: ByteArray,
        c: ByteArray = "00000001".toHexArray()
    ): ByteArray {
        val concatenated = seed + c
        val hash = generateSha256(concatenated)
        return hash.take(16).toByteArray()
    }

    fun kdfAES256mac(
        seed: ByteArray,
        c: ByteArray = "00000002".toHexArray()
    ): ByteArray {
        val concatenated = seed + c
        val hash = generateSha256(concatenated)
        return hash.take(16).toByteArray()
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

    fun ByteArray.padTo(n: Int): ByteArray {
        return if (n - size > 0) ByteArray(n - size) { 0 } + this
        else this
    }
}