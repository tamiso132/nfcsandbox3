package com.id365.nfcsandbox.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Card
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.id365.nfcsandbox.viewmodel.IAlertBoxViewModel
import org.koin.core.context.GlobalContext.get

/**
 * An Overlay for displaying instructions to the end-user.
 * @param model: An IAlertBoxViewModel to show the current active instruction
 */
@Composable
internal fun AlertBoxView(
    modifier: Modifier = Modifier,
    model: IAlertBoxViewModel = get().get(),
) {
    val visible = model.visible.value
    if (visible == true) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(
                    horizontal = 30.dp,
                    vertical = 30.dp,
                )
        ) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clickable {
                        model.visible.postValue(false)
                    },
                backgroundColor = MaterialTheme.colors.background,
                elevation = 20.dp,
            ) {
                Card(
                    modifier = Modifier
                        .padding(
                            horizontal = 15.dp,
                            vertical = 25.dp,
                        ),
                    backgroundColor = MaterialTheme.colors.surface,
                    elevation = 0.dp
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .padding(vertical = 20.dp)
                    ) {
                        Text(
                            text = model.caption.value,
                            color = MaterialTheme.colors.onSurface,
                            style = MaterialTheme.typography.h6,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 5.dp)
                        )
                        Text(
                            text = model.details.value,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(horizontal = 30.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.body1,
                            color = MaterialTheme.colors.onBackground,
                        )
                        model.progress.value?.let {
                            Spacer(modifier = Modifier.height(10.dp))
                            if (it < 0)
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                )
                            else
                                LinearProgressIndicator(
                                    progress = it,
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                )
                        }
                    }
                }
            }
        }
    }
}
