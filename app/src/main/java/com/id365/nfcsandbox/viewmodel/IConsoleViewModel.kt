package com.id365.nfcsandbox.viewmodel

import androidx.compose.runtime.MutableState
import com.id365.nfcsandbox.nfc.nodes.ITag

interface IConsoleViewModel {
    val linesOfText : MutableState<List<ConsoleLine>>
    val linesOfDataObjects: MutableState<List<ITag>>

    fun addLine(line: ConsoleLine)
    fun addLine(line: String)
    fun addLine(line: ByteArray)
    fun addLine(line: Array<Byte>)
    fun addLine(line: List<Byte>)

    fun clear()
}