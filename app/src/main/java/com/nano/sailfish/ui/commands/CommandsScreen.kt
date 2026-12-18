package com.nano.sailfish.ui.commands

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nano.sailfish.di.LocalNanoViewModelFactory
import com.nano.sailfish.domain.model.ToolCommand
import com.nano.sailfish.ui.layout.LocalCompactLayout
import com.nano.sailfish.ui.layout.NanoSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandsScreen(
    viewModel: CommandsViewModel = viewModel(factory = LocalNanoViewModelFactory.current),
) {
    val state by viewModel.uiState.collectAsState()
    val compact = LocalCompactLayout.current

    LaunchedEffect(state.connection.connectionVerified) {
        if (state.connection.connectionVerified && state.groupedCommands.isEmpty()) {
            viewModel.refreshCommands()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = viewModel::refreshCommands,
            modifier = Modifier.weight(1f),
        ) {
            when {
                state.groupedCommands.isEmpty() && !state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Pull down to load quick commands from Nano.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(NanoSpacing.screenHorizontal),
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        state.groupedCommands.forEach { (category, commands) ->
                            item(key = "cat-$category") {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(
                                        horizontal = NanoSpacing.screenHorizontal,
                                        vertical = if (compact) 4.dp else 8.dp,
                                    ),
                                )
                                HorizontalDivider()
                            }
                            items(commands, key = { it.id }) { command ->
                                CommandRow(
                                    command = command,
                                    enabled = !state.isSending,
                                    onClick = { viewModel.runCommand(command) },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.isSending) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(NanoSpacing.chatComposer),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            }
        }

        if (state.statusMessage.isNotBlank()) {
            Text(
                text = state.statusMessage,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = NanoSpacing.screenHorizontal, vertical = 2.dp),
            )
        }
        if (state.lastResultPreview.isNotBlank()) {
            Text(
                text = state.lastResultPreview,
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (compact) 4 else 6,
                modifier = Modifier.padding(
                    horizontal = NanoSpacing.screenHorizontal,
                    vertical = NanoSpacing.chatComposer,
                ),
            )
        }
    }
}

@Composable
private fun CommandRow(
    command: ToolCommand,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val compact = LocalCompactLayout.current
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        headlineContent = {
            Text(
                command.label,
                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                maxLines = 2,
            )
        },
        supportingContent = {
            val detail = command.description.ifBlank { command.message }
            if (!compact && detail.isNotBlank()) {
                Text(detail, maxLines = 2, style = MaterialTheme.typography.bodySmall)
            }
        },
        colors = ListItemDefaults.colors(),
    )
}