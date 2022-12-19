package com.id365.nfcsandbox.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import com.id365.nfcsandbox.viewmodel.ConsoleViewModel
import org.koin.core.context.GlobalContext.get

@Composable
fun ConsoleView(
    model: ConsoleViewModel = get().get()
) {
    val lines by model.linesOfText

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        for (line in lines) {
            line.ToText()
        }
    }
}