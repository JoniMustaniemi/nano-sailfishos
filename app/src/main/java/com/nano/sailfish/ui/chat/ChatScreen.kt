package com.nano.sailfish.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nano.sailfish.di.LocalNanoViewModelFactory
import com.nano.sailfish.ui.components.MessageBubble
import com.nano.sailfish.ui.layout.LocalCompactLayout
import com.nano.sailfish.ui.layout.NanoSpacing

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = viewModel(factory = LocalNanoViewModelFactory.current),
) {
    val messages by viewModel.messages.collectAsState()
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val compact = LocalCompactLayout.current

    LaunchedEffect(messages.size, state.isSending) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = NanoSpacing.screenHorizontal),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        ) {
            if (messages.isEmpty() && !state.isSending) {
                item {
                    Text(
                        text = if (compact) {
                            "Ask Nano: timers, calendar, lights, or What can you do?"
                        } else {
                            "Ask Nano anything: timers, calendar, lights, or type What can you do?"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = if (compact) 6.dp else 12.dp),
                    )
                }
            }
            items(messages, key = { it.id }) { message ->
                MessageBubble(message)
            }
            if (state.isSending) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(4.dp),
                            strokeWidth = 2.dp,
                        )
                        Text("Nano is thinking…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (state.errorMessage.isNotBlank()) {
            Text(
                text = state.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                modifier = Modifier.padding(horizontal = NanoSpacing.screenHorizontal, vertical = 2.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NanoSpacing.chatComposer),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
        ) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = state.draft,
                onValueChange = viewModel::onDraftChange,
                label = { Text("Message") },
                singleLine = compact,
                minLines = 1,
                maxLines = if (compact) 2 else 4,
                enabled = !state.isSending,
                textStyle = MaterialTheme.typography.bodyMedium,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = { if (!state.isSending) viewModel.sendDraft() },
                ),
                colors = TextFieldDefaults.colors(),
            )
            Button(
                onClick = viewModel::sendDraft,
                enabled = !state.isSending && state.draft.isNotBlank(),
                contentPadding = if (compact) {
                    ButtonDefaults.ButtonWithIconContentPadding
                } else {
                    ButtonDefaults.ContentPadding
                },
            ) {
                Text("Send", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}