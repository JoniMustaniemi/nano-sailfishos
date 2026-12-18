package com.nano.sailfish.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nano.sailfish.ui.chat.ChatViewModel
import com.nano.sailfish.ui.commands.CommandsViewModel
import com.nano.sailfish.ui.settings.SettingsViewModel

class NanoViewModelFactory(
    private val container: NanoAppContainer,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(
                    container.settingsRepository,
                    container.chatRepository,
                    container.probeConnection,
                ) as T
            modelClass.isAssignableFrom(ChatViewModel::class.java) ->
                ChatViewModel(
                    container.settingsRepository,
                    container.sendAgentMessage,
                    container.chatRepository,
                ) as T
            modelClass.isAssignableFrom(CommandsViewModel::class.java) ->
                CommandsViewModel(
                    container.settingsRepository,
                    container.sendAgentMessage,
                    container.loadToolCommands,
                ) as T
            else -> error("Unknown ViewModel: ${modelClass.name}")
        }
    }
}