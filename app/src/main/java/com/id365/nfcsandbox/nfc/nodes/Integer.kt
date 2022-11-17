package com.id365.nfcsandbox.nfc.nodes


class Integer(
    private val input: ByteArray,
): ITag {
    override val name: String
        get() = "Integer"
    constructor(input: List<Byte>) : this(input.toByteArray())
    constructor(value: Byte): this(byteArrayOf(2, 1, value))

    override val tag = input[0].toInt()
    override val len = input[1].toInt()
    val value = input[2]
    override val bytes: ByteArray
        get() = input
}
