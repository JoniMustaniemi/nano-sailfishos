package com.nano.sailfish.domain.mapper

import com.nano.sailfish.data.remote.dto.ToolCommandDto
import com.nano.sailfish.domain.model.ToolCommand

object ToolCommandMapper {
    fun fromDto(dto: ToolCommandDto): ToolCommand? {
        val text = dto.message.trim()
        if (text.isEmpty()) {
            return null
        }
        return ToolCommand(
            id = dto.id.ifBlank { dto.label },
            label = dto.label.ifBlank { dto.id },
            message = text,
            category = dto.category.ifBlank { "Other" },
            description = dto.description,
        )
    }
}