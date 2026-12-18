package com.nano.sailfish.domain.mapper

import com.nano.sailfish.data.remote.dto.ToolCommandDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ToolCommandMapperTest {
    @Test
    fun fromDto_skipsBlankMessage() {
        assertNull(
            ToolCommandMapper.fromDto(ToolCommandDto(id = "x", label = "X", message = "  ")),
        )
    }

    @Test
    fun fromDto_mapsFields() {
        val command = ToolCommandMapper.fromDto(
            ToolCommandDto(
                id = "capabilities",
                label = "What can you do?",
                message = "What can you do?",
                category = "System",
            ),
        )
        requireNotNull(command)
        assertEquals("What can you do?", command.message)
        assertEquals("System", command.category)
    }
}