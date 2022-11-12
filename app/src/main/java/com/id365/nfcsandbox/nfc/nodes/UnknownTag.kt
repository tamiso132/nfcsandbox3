package com.id365.nfcsandbox.nfc.nodes

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString

class UnknownTag(data: ByteArray): AbstractTag(data) {
    constructor(data: Array<Byte>): this(data.toByteArray())
    constructor(data: List<Byte>): this(data.toByteArray())
    override val name: String
        get() = "UnknownTag: ${tag.toUInt().toString(radix = 16)}"

    init {
        Log.e(DebugTAG, "Unexpected tag found in list of responses: ${data.formatString}")
    }
}