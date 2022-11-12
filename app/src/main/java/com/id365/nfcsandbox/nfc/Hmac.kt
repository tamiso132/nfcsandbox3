package com.id365.nfcsandbox.nfc

import org.bouncycastle.crypto.engines.DESEngine
import org.bouncycastle.crypto.macs.ISO9797Alg3Mac
import org.bouncycastle.crypto.paddings.ISO7816d4Padding
import org.bouncycastle.crypto.params.KeyParameter

class Hmac(
    private val key: ByteArray,
) : ICrypto {

    private val engine = DESEngine()
    private val mac = ISO9797Alg3Mac(engine, 64, ISO7816d4Padding()).apply {
        val _key = KeyParameter(key)
        init(_key)
    }

    override fun decrypt(encrypted: ByteArray): ByteArray {
        val mac = ISO9797Alg3Mac(engine, 64, ISO7816d4Padding()).apply {
            val _key = KeyParameter(key)
            init(_key)
        }
        return byteArrayOf()
    }

    override fun encrypt(decrypted: ByteArray): ByteArray {
        val mac = ISO9797Alg3Mac(engine, 64, ISO7816d4Padding()).apply {
            val _key = KeyParameter(key)
            init(_key)
        }
        val out = ByteArray(8)
        mac.update(decrypted, 0, decrypted.size)
        mac.doFinal(out, 0)
        return out
    }
}

