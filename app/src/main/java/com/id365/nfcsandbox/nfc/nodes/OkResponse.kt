package com.id365.nfcsandbox.nfc.nodes

class OkResponse: ITag {
    override val name: String
        get() = "OkResponse"
    override val tag: Int
        get() = 0x90
    override val len: Int
        get() = 0x00
    override val bytes: ByteArray
        get() = byteArrayOf(tag.toByte(), len.toByte())
    override val children: List<ITag>
        get() = emptyList()
}