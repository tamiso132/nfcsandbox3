package com.id365.nfcsandbox.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.id365.nfcsandbox.nfc.nodes.ITag
import com.id365.nfcsandbox.viewmodel.ConsoleLine
import com.id365.nfcsandbox.viewmodel.IConsoleViewModel
import org.koin.core.context.GlobalContext.get

@Composable
fun ConsoleView(
    model: IConsoleViewModel = get().get()
) {
    val lines by model.linesOfText

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        for (line in lines) {
            line.ToText()
        }
    }
    if (lines.isNotEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Button(onClick = { model.clear() }, modifier = Modifier.align(Alignment.BottomEnd)) {
                Text("clear")
            }
        }
    }
}

@Preview
@Composable
fun PreviewConsoleView() {
    ConsoleView(
        model = object : IConsoleViewModel {
            override val linesOfText: MutableState<List<ConsoleLine>>
                get() = mutableStateOf(
                    listOf(
                        ConsoleLine("010203"),
                        ConsoleLine("010203", color = Color.LightGray, prefix = "> "),
                        ConsoleLine("010203"),
                        ConsoleLine("010203", color = Color.LightGray,  prefix = "> ")
                    )
                )
            override val linesOfDataObjects: MutableState<List<ITag>>
                get() = TODO("Not yet implemented")

            override fun addLine(line: ConsoleLine) {
                TODO("Not yet implemented")
            }

            override fun addLine(line: String) {
                TODO("Not yet implemented")
            }

            override fun addLine(line: ByteArray) {
                TODO("Not yet implemented")
            }

            override fun addLine(line: Array<Byte>) {
                TODO("Not yet implemented")
            }

            override fun addLine(line: List<Byte>) {
                TODO("Not yet implemented")
            }

            override fun clear() {
                TODO("Not yet implemented")
            }

        }
    )
}