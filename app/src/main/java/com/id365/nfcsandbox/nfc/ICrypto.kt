package com.id365.nfcsandbox.nfc

interface ICrypto {
    val decrypted:  ByteArray
    val encrypted: ByteArray
}