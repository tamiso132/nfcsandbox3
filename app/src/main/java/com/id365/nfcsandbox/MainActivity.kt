package com.id365.nfcsandbox

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.id365.nfcsandbox.ui.theme.NfcSandboxTheme
import com.id365.nfcsandbox.utils.WithPermission
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import com.id365.nfcsandbox.views.AlertBoxView
import com.id365.nfcsandbox.views.ConsoleView
import com.id365.nfcsandbox.views.MrzInputView
import com.id365.nfcsandbox.views.NfcView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext.get

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NfcSandboxTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colors.background
                ) {
                    WithPermission {
                        NfcView()
                        ConsoleView()
                        AlertBoxView(modifier = Modifier.height(250.dp).fillMaxWidth())
                        MrzInputView()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let {
            CoroutineScope(Dispatchers.IO).launch {
                get().get<INfcViewModel>().handleIntent(it)
            }
        }
    }
}

@Composable
fun Greeting(name: String) {
    Text(text = "Hello $name!")
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    NfcSandboxTheme {
        Greeting("Android")
    }
}