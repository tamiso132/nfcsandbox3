package com.id365.nfcsandbox.nfc

import org.bouncycastle.crypto.engines.AESEngine
import org.bouncycastle.crypto.macs.CMac
import org.bouncycastle.crypto.params.KeyParameter

class AESmac(
    private val key: ByteArray,
) : ICrypto {

    private val engine = AESEngine()
    private val mac = CMac(engine, 64)

    override fun decrypt(encrypted: ByteArray): ByteArray {
        return byteArrayOf()
    }

    override fun encrypt(decrypted: ByteArray): ByteArray {
        mac.init(KeyParameter(key))
        val out = ByteArray(8)
        mac.update(decrypted, 0, decrypted.size)
        mac.doFinal(out, 0)
        return out
    }

}