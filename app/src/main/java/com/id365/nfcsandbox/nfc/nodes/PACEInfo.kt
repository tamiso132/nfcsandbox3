package com.id365.nfcsandbox.nfc.nodes


class PACEInfo(
    input: ByteArray
): AbstractNode(input) {
    override val name: String
        get() = this.javaClass.simpleName
    constructor(input: List<Byte>) : this(input.toByteArray())

    val Oid: PACEOid
    val Version: Integer
    val ParameterId: Integer

    init {
        val oidLen = input.take(2).takeLast(1)[0].toInt()
        val oidBytes = input.drop(2).take(oidLen)
        Oid = PACEOid(oidBytes)

        var input = input.drop(2).drop(len)
        Version = Integer(input.take(3))
        ParameterId = Integer(input.takeLast(3))

    }
}
