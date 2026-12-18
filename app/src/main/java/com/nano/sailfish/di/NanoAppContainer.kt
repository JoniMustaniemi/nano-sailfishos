package com.nano.sailfish.di

import android.content.Context
import com.nano.sailfish.data.local.AppDatabase
import com.nano.sailfish.data.repository.ChatRepository
import com.nano.sailfish.data.repository.NanoRepository
import com.nano.sailfish.data.repository.SettingsRepository
import com.nano.sailfish.domain.usecase.LoadToolCommandsUseCase
import com.nano.sailfish.domain.usecase.ProbeConnectionUseCase
import com.nano.sailfish.domain.usecase.SendAgentMessageUseCase

class NanoAppContainer(context: Context) {
    val settingsRepository = SettingsRepository(context)
    val chatRepository = ChatRepository(AppDatabase.get(context).chatMessageDao())
    val nanoRepository = NanoRepository(settingsRepository)

    val sendAgentMessage = SendAgentMessageUseCase(chatRepository, nanoRepository)
    val probeConnection = ProbeConnectionUseCase(nanoRepository, settingsRepository)
    val loadToolCommands = LoadToolCommandsUseCase(nanoRepository)
}