package com.id365.nfcsandbox.nfc.nodes


interface ITag {
    val name: String
    val tag: Int
    val len: Int

    val bytes: ByteArray

    val children: List<ITag>
}
