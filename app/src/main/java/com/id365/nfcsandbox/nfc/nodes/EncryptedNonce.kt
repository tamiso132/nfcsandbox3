package com.id365.nfcsandbox.nfc.nodes

class EncryptedNonce(
    data: ByteArray
): ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())

    val nonce: ByteArray = data
    override val name: String
        get() = javaClass.simpleName
    override val tag: Int
        get() = 0x80
    override val len: Int
        get() = nonce.size
    override val bytes: ByteArray
        get() = byteArrayOf(tag.toByte(), len.toByte(), *nonce)
}