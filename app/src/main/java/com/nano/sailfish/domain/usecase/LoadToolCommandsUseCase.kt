package com.nano.sailfish.domain.usecase

import com.nano.sailfish.data.repository.NanoRepository
import com.nano.sailfish.domain.model.ToolCommand

class LoadToolCommandsUseCase(
    private val nanoRepository: NanoRepository,
) {
    suspend operator fun invoke(): List<ToolCommand> = nanoRepository.loadToolCommands()
}