package com.id365.nfcsandbox.views

import android.app.Activity
import android.content.Intent
import android.widget.ToggleButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import com.id365.nfcsandbox.getActivity
import com.id365.nfcsandbox.nfc.Mrz
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import org.koin.core.context.GlobalContext.get
import org.koin.core.parameter.parametersOf

@Composable
fun MrzInputView(
    modifier: Modifier = Modifier,
    activity: Activity? = LocalContext.current.getActivity(),
    lfo: LifecycleOwner = LocalLifecycleOwner.current,
    model: INfcViewModel = get().get(parameters = { parametersOf(activity!!, lfo) })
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
                UnlockMethod(toggle = model.unlockMethod)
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
fun UnlockMethod(toggle: MutableState<Boolean>) {
    val state by toggle
    IconToggleButton(checked = state, onCheckedChange = {
        toggle.value = it
    }) {
        val color = if (state) Color.Green else Color.Red
        Row(modifier = Modifier
            .background(
                color = color
                    .copy(alpha = 0.3f)
                    .compositeOver(Color.LightGray)
            )
            .width(280.dp)
            .height(50.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (state) Icons.Filled.Check else Icons.Default.Close,
                contentDescription = "Icon"
            )
            val text = if (state) "Will use CAN to unlock" else "Will use MRZ to unlock"
            Text(text)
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

@Preview
@Composable
fun MrzInputViewPreview() {
    val model: INfcViewModel = object: INfcViewModel {
        override val adapterActive: MutableState<Boolean>
            get() = TODO("Not yet implemented")
        override val nfcSupported: Boolean
            get() = TODO("Not yet implemented")
        override val nfcEnabled: MutableState<Boolean>
            get() = TODO("Not yet implemented")

        override suspend fun handleIntent(intent: Intent) {
            TODO("Not yet implemented")
        }

        override fun handleHide() {
            TODO("Not yet implemented")
        }

        override fun close() {
            TODO("Not yet implemented")
        }

        override val mrzDocNumber = remember { mutableStateOf("XA0000001") }
        override val mrzBirthDate = remember { mutableStateOf("820821") }
        override val mrzExpiryDate = remember { mutableStateOf("270101") }
        override val docCANNumber = remember { mutableStateOf("123456") }
        override val unlockMethod = remember { mutableStateOf(false) }
        override val mrz: Mrz
            get() = TODO("Not yet implemented")
        override val inputBoxVisible: MutableState<Boolean>
            get() = mutableStateOf(true)

    }
    MrzInputView(model = model)
}