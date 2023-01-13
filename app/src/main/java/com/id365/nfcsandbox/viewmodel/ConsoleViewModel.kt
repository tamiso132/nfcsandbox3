package com.id365.nfcsandbox.viewmodel

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.id365.nfcsandbox.nfc.nodes.DynamicAuthenticationData
import com.id365.nfcsandbox.nfc.nodes.ITag

class ConsoleViewModel: IConsoleViewModel {
    override val linesOfText = mutableStateOf(listOf<ConsoleLine>())
    override val linesOfDataObjects = mutableStateOf(listOf<ITag>())

    override fun addLine(line: ConsoleLine) {
        val lines = linesOfText.value.toMutableList()
        lines.add(0, line)
        linesOfText.value = lines
    }

    override fun addLine(line: String) {
        val lines = linesOfText.value.toMutableList()
        lines.add(0, ConsoleLine(line))
        linesOfText.value = lines
    }

    override fun addLine(line: ByteArray) {
        val lines = linesOfDataObjects.value.toMutableList()
        val dynamicItem = DynamicAuthenticationData(line)
        lines.add(0, dynamicItem)
        linesOfDataObjects.value = lines
    }

    override fun addLine(line: Array<Byte>) = addLine(line.toByteArray())
    override fun addLine(line: List<Byte>) = addLine(line.toByteArray())

    override fun clear() {
        linesOfText.value = emptyList()
        linesOfDataObjects.value = emptyList()
    }
}

data class ConsoleLine(
    val data: String,
    val color: Color = Color.White,
    val prefix: String = "< ",
) {
    @Composable
    fun ToText() {
        Text(text = "$prefix$data", color = color, fontFamily = FontFamily.Monospace)
    }
}