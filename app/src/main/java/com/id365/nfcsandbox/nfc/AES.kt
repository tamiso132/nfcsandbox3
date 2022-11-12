package com.id365.nfcsandbox.nfc

import javax.crypto.Cipher
import javax.crypto.Cipher.DECRYPT_MODE
import javax.crypto.Cipher.ENCRYPT_MODE
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec

class AES(
    val key: ByteArray,
): ICrypto {
    private val _key = object: SecretKey {
        override fun getAlgorithm(): String = "AES"

        override fun getFormat(): String = "RAW"

        override fun getEncoded(): ByteArray = key
    }

    override fun decrypt(encrypted: ByteArray): ByteArray {
        val service = Cipher.getInstance("AES/CBC/NoPadding").also {
            it.init(DECRYPT_MODE, _key, IvParameterSpec(ByteArray(key.size)))
        }
        return service.doFinal(encrypted)
    }

    override fun encrypt(decrypted: ByteArray): ByteArray {
        val service = Cipher.getInstance("AES/CBC/NoPadding").also {
            it.init(ENCRYPT_MODE, _key, IvParameterSpec(ByteArray(key.size)))
        }
        return service.doFinal(decrypted)
    }
}