package com.id365.nfcsandbox.nfc.nodes


class DataObject(
    input: ByteArray
): AbstractTag(input) {
    constructor(input: List<Byte>): this(input.toByteArray())
    constructor(input: Array<Byte>): this(input.toByteArray())
    override val name: String
        get() = "DataObject"

    override val children: MutableList<ITag> = mutableListOf()

    init {
        if (len > 0) {
            val childData = input.drop(2)
            val childTag = childData[0].toInt()
            val childLen = childData[1].toInt()
            val childNode = childData.drop(2).take(childLen)
            when(childTag) {
                0x31 -> children.add(SecurityInfos(childNode))
            }
        }
    }
}
