package com.id365.nfcsandbox.nfc.nodes


abstract class AbstractNode(
    input: ByteArray,
): INode {
    constructor(input: List<Byte>) : this(input.toByteArray())

    override val tag = input.take(1)[0].toInt()
    override val len = input.drop(1).take(1)[0].toInt()
    val contents = input.drop(2)
}
