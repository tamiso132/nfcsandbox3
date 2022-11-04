package com.id365.nfcsandbox.nfc.nodes


class DataObject(
    input: ByteArray
): AbstractNode(input) {
    override val name: String
        get() = "DataObject"

    val children: MutableList<INode> = mutableListOf()

    init {
        if (len > 0) {
            val input = input.drop(2)
            val childTag = input[0].toInt()
            val childLen = input[1].toInt()
            val childNode = input.drop(2).take(childLen)
            when(childTag) {
                0x31 -> {
                    children.add(SecurityInfos(childNode))
                }
            }
        }
    }
}
