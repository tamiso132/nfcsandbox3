package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.nfc.domainParameters.StandardizedDomainParameters


class PACEInfo(
    input: ByteArray
) : ITag {
    override val name: String
        get() = this.javaClass.simpleName
    override val tag: Int
        get() = 0x30
    private val contents: ByteArray = input.drop(2).toByteArray()
    override val len: Int
        get() = contents.size

    constructor(input: List<Byte>) : this(input.toByteArray())

    constructor(oid: PACEOid, version: Integer, parameterId: Integer) : this(
        byteArrayOf(
            *oid.bytes,
            *version.bytes,
            *parameterId.bytes
        )
    )

    val Oid: PACEOid
    val Version: Integer
    val ParameterId: Integer

    val domainParameters: StandardizedDomainParameters
        get() = StandardizedDomainParameters(ParameterId)

    init {
        val oidLen = input.take(2).takeLast(1)[0].toInt()
        val oidBytes = input.drop(2).take(oidLen)
        Oid = PACEOid(oidBytes)
        Log.d(DebugTAG, "PACEInfo: ${Oid.formattedName()}")

        val remainingInput = input.drop(2).drop(oidLen)
        Version = Integer(remainingInput.take(3))
        ParameterId = Integer(remainingInput.takeLast(3))

        val parameter = StandardizedDomainParameters(ParameterId).ec.stdName
        Log.d(DebugTAG, "Parameters to use: $parameter")
    }

    override val bytes: ByteArray
        get() = byteArrayOf(
            tag.toByte(),
            len.toByte(),
            *Oid.bytes,
            *Version.bytes,
            *ParameterId.bytes
        )
}
