package com.id365.nfcsandbox.nfc.nodes

class AuthenticationToken(val data: ByteArray): ITag {
    constructor(input: List<Byte>) : this(input.toByteArray())

    override val tag: Int
        get() = 0x85
    override val len: Int
        get() = data.size
    override val name: String
        get() = this.javaClass.simpleName

    override val bytes: ByteArray = byteArrayOf(tag.toByte(), len.toByte(), *data)

    override val children: List<ITag>
        get() = emptyList()
}