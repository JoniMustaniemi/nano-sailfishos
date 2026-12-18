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
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nano.sailfish.di.LocalNanoViewModelFactory
import com.nano.sailfish.ui.layout.LocalCompactLayout
import com.nano.sailfish.ui.layout.NanoSpacing

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = LocalNanoViewModelFactory.current),
) {
    val state by viewModel.uiState.collectAsState()
    val compact = LocalCompactLayout.current
    val fieldSpacing = if (compact) 8.dp else 12.dp
    val titleStyle = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
    val sectionTitleStyle = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = NanoSpacing.screenHorizontal,
                vertical = NanoSpacing.screenVertical,
            ),
        verticalArrangement = Arrangement.spacedBy(fieldSpacing),
    ) {
        Text(text = "Connection", style = titleStyle)
        Text(
            text = "Nano on your Pi. Enter where the phone can reach it (not localhost). API key matches nano-core .env.",
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.apiBaseUrl,
            onValueChange = viewModel::onApiUrlChange,
            label = { Text("API URL") },
            placeholder = { Text("192.168.1.10:8080") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            enabled = !state.isBusy,
            colors = TextFieldDefaults.colors(),
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.apiKey,
            onValueChange = viewModel::onApiKeyChange,
            label = { Text("API key") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !state.isBusy,
            colors = TextFieldDefaults.colors(),
        )
        Button(
            onClick = viewModel::testAndSave,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.isBusy) "Testing…" else "Test & save")
        }
        if (state.statusMessage.isNotBlank()) {
            val informational = state.statusMessage.contains("cleared", ignoreCase = true)
            val statusColor = when {
                state.isBusy -> MaterialTheme.colorScheme.onSurfaceVariant
                state.statusMessage.startsWith("Connected") || informational ->
                    MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.error
            }
            Text(
                text = state.statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = statusColor,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (state.savedSettings.connectionVerified) {
            Text(
                text = "Saved: ${state.savedSettings.apiBaseUrl}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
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
            style = sectionTitleStyle,
            modifier = Modifier.padding(top = if (compact) 4.dp else 8.dp),
        )
        OutlinedButton(
            onClick = viewModel::clearLocalChatHistory,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Clear local chat history")
        }
        Text(
            text = "Removes messages on the Callback only. Nano on the Pi keeps its own history.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}