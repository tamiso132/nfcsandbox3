package com.id365.nfcsandbox.nfc

import org.bouncycastle.crypto.engines.DESEngine
import org.bouncycastle.crypto.macs.ISO9797Alg3Mac
import org.bouncycastle.crypto.paddings.ISO7816d4Padding
import org.bouncycastle.crypto.params.KeyParameter

class Hmac(
    val key: ByteArray,
    val text: ByteArray,
) : ICrypto {

    private val engine = DESEngine()
    private val mac = ISO9797Alg3Mac(engine, 64, ISO7816d4Padding()).apply {
        val _key = KeyParameter(key)
        init(_key)
    }


    override val decrypted: ByteArray
        get() = text

    override val encrypted: ByteArray by lazy {
        val out = ByteArray(8)
        mac.update(text, 0, text.size)
        mac.doFinal(out, 0)
        out
    }
}