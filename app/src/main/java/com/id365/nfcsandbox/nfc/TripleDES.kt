package com.id365.nfcsandbox.nfc

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formattedString
import javax.crypto.Cipher
import javax.crypto.Cipher.ENCRYPT_MODE
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec

class TripleDES(
    val key: ByteArray,
    val text: ByteArray,
): ICrypto {

    private val _key = object: SecretKey {
        override fun getAlgorithm(): String = "DESede"

        override fun getFormat(): String = "RAW"

        override fun getEncoded(): ByteArray = key
    }

    private val cryptoService = Cipher.getInstance("DESede/CBC/NoPadding").also {
        Log.d(DebugTAG, "Data size: ${text.size}")
        it.init(ENCRYPT_MODE, _key, IvParameterSpec(ByteArray(8)))
        Log.d(DebugTAG, "IV: ${it.iv.formattedString()}")
    }

    override val decrypted: ByteArray
    get() = text

    override val encrypted: ByteArray by lazy {
        cryptoService.doFinal(text)
    }
}