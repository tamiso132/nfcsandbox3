package com.id365.nfcsandbox.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import org.koin.core.context.GlobalContext.get

@Composable
fun MrzInputView(
    modifier: Modifier = Modifier,
    model: INfcViewModel = get().get()
) {
    val visible by model.inputBoxVisible
    Box(
        modifier = modifier
    ) {
        if (visible) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(color = MaterialTheme.colors.background)
            ) {
                MyTextInput(
                    label = "Document number",
                    text = model.mrzDocNumber,
                    kbType = KeyboardType.Ascii
                )
                MyTextInput(
                    label = "Date of birth (yyMMdd)",
                    text = model.mrzBirthDate,
                    kbType = KeyboardType.Number,
                )
                MyTextInput(
                    label = "Expiry date (yyMMdd)",
                    text = model.mrzExpiryDate,
                    kbType = KeyboardType.Number,
                )
                MyTextInput(
                    label = "Document CAN (6 digits)",
                    text = model.docCANNumber,
                    kbType = KeyboardType.Number,
                )
            }

            Button(
                modifier = Modifier.align(Alignment.BottomCenter),
                onClick = {
                    model.inputBoxVisible.value = false
                    model.handleHide()
                }) {
                Text("Save settings")
            }
        } else {
            Button(
                modifier = Modifier.align(Alignment.BottomCenter),
                onClick = { model.inputBoxVisible.value = true }) {
                Text("Show settings")
            }
        }
    }
}

@Composable
fun MyTextInput(
    label: String,
    kbType: KeyboardType,
    text: MutableState<String>
) {
    var tfValue by remember { mutableStateOf(TextFieldValue(text.value)) }
    TextField(
        value = tfValue,
        onValueChange = {
            text.value = it.text
            tfValue = it
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = kbType),
        placeholder = { Text(text.value) }
    )
}