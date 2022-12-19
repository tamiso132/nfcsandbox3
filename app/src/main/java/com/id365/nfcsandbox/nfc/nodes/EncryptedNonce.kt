package com.id365.nfcsandbox.nfc.nodes

class EncryptedNonce(
    data: ByteArray
): ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())

    val nonce: ByteArray = data
    override val name: String = javaClass.simpleName
    override val tag: Int = 0x80
    override val len: Int = nonce.size
    override val bytes: ByteArray = byteArrayOf(tag.toByte(), len.toByte(), *nonce)
    override val children: List<ITag>
        get() = emptyList()
}