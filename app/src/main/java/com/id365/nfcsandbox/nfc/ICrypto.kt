package com.id365.nfcsandbox.nfc

interface ICrypto {
    fun decrypt(encrypted: ByteArray):  ByteArray
    fun encrypt(decrypted: ByteArray): ByteArray
}