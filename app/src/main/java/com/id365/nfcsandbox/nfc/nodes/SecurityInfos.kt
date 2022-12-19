package com.id365.nfcsandbox.nfc.nodes


class SecurityInfos(
    input: ByteArray
): AbstractTag(input) {
    override val name: String
        get() = "SecurityInfos"
    constructor(input: List<Byte>) : this(input.toByteArray())

    override val children: MutableList<ITag> = mutableListOf()

    init {
        var remainder = input.toList()

        while(remainder.isNotEmpty()) {
            val childTag = remainder[0].toInt()
            val childLen = remainder[1].toInt()
            val child = remainder.drop(2).take(childLen)
            remainder = remainder.drop(2).drop(childLen)

            when(childTag) {
                0x30 -> {
                    children.add(PACEInfo(child))
                }
            }
        }
    }
}