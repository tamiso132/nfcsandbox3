package com.id365.nfcsandbox.viewmodel

import androidx.compose.runtime.mutableStateOf

class ConsoleViewModel {
    val linesOfText = mutableStateOf(listOf<String>())

    fun addLine(line: String) {
        val lines = linesOfText.value.toMutableList()
        lines.add(0, line)
        linesOfText.value = lines
    }
}