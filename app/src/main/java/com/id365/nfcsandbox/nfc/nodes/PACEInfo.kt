package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import org.spongycastle.jce.ECNamedCurveTable
import org.spongycastle.jce.spec.ECNamedCurveParameterSpec


class PACEInfo(
    input: ByteArray
) : ITag {
    override val name: String
        get() = this.javaClass.simpleName
    override val tag: Int = 0x30
    private val contents: ByteArray = input.drop(2).toByteArray()
    override val len: Int = contents.size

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
    override val children: List<ITag>
        get() = emptyList()

    val domainParameters: ECNamedCurveParameterSpec
        get() = sdpMap[ParameterId.value.toInt()] ?: ECNamedCurveTable.getParameterSpec("unknown")

    init {
        val oidLen = input.take(2).takeLast(1)[0].toInt()
        val oidBytes = input.drop(2).take(oidLen)
        Oid = PACEOid(oidBytes)
        Log.d(DebugTAG, "PACEInfo: ${Oid.formattedName()}")

        val remainingInput = input.drop(2).drop(oidLen)
        Version = Integer(remainingInput.take(3))
        ParameterId = Integer(remainingInput.takeLast(3))
    }

    override val bytes: ByteArray
        get() = byteArrayOf(
            tag.toByte(),
            len.toByte(),
            *Oid.bytes,
            *Version.bytes,
            *ParameterId.bytes
        )

    companion object {
        val sdpMap = mapOf(
            13 to ECNamedCurveTable.getParameterSpec("brainpoolp256r1"),
            16 to ECNamedCurveTable.getParameterSpec("brainpoolp384r1")
        )
    }
}
