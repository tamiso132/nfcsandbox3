package com.id365.nfcsandbox.nfc

import javax.crypto.Cipher
import javax.crypto.Cipher.ENCRYPT_MODE
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec

class TripleDES(
    val key: ByteArray,
): ICrypto {
    private val _key = object: SecretKey {
        override fun getAlgorithm(): String = "DESede"

        override fun getFormat(): String = "RAW"

        override fun getEncoded(): ByteArray = key
    }

    override fun decrypt(encrypted: ByteArray): ByteArray {
        val service = Cipher.getInstance("DESede/CBC/NoPadding").also {
            it.init(Cipher.DECRYPT_MODE, _key, IvParameterSpec(ByteArray(key.size)))
        }
        return service.doFinal(encrypted)
    }

    override fun encrypt(decrypted: ByteArray): ByteArray {
        val service = Cipher.getInstance("DESede/CBC/NoPadding").also {
            it.init(ENCRYPT_MODE, _key, IvParameterSpec(ByteArray(key.size)))
        }
        return service.doFinal(decrypted)
    }
}