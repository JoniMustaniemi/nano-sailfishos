package com.nano.sailfish.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nano.sailfish.di.LocalNanoViewModelFactory

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = LocalNanoViewModelFactory.current),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Connection", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Point at your Nano Core API (Pi). Use the same API_KEY as in nano-core .env.",
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.apiBaseUrl,
            onValueChange = viewModel::onApiUrlChange,
            label = { Text("API URL") },
            placeholder = { Text("https://nano.example.com or http://192.168.1.10:8080") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            enabled = !state.isBusy,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.apiKey,
            onValueChange = viewModel::onApiKeyChange,
            label = { Text("API key") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !state.isBusy,
        )
        Button(
            onClick = viewModel::testAndSave,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.isBusy) "Testing…" else "Test & save")
        }
        OutlinedButton(
            onClick = viewModel::clearConnection,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Clear connection")
        }

        Text(
            text = "On this phone",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        OutlinedButton(
            onClick = viewModel::clearLocalChatHistory,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Clear local chat history")
        }
        Text(
            text = "Removes messages stored on the Callback only. Nano on the Pi keeps its own history.",
            style = MaterialTheme.typography.bodySmall,
        )

        if (state.statusMessage.isNotBlank()) {
            Text(
                text = state.statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (state.savedSettings.connectionVerified) {
            Text(
                text = "Saved: ${state.savedSettings.apiBaseUrl}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}