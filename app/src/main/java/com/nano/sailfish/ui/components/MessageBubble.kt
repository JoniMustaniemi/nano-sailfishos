package com.nano.sailfish.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nano.sailfish.data.local.ChatMessageEntity
import com.nano.sailfish.domain.model.MessageRole
import com.nano.sailfish.ui.layout.LocalCompactLayout

@Composable
fun MessageBubble(message: ChatMessageEntity) {
    val isUser = MessageRole.fromStorage(message.role) == MessageRole.USER
    val compact = LocalCompactLayout.current
    val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    val colors = if (isUser) {
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val bubbleWidth = when {
        compact && isUser -> 0.9f
        compact -> 0.98f
        isUser -> 0.88f
        else -> 0.95f
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Surface(
            modifier = Modifier.fillMaxWidth(bubbleWidth),
            tonalElevation = 1.dp,
            shape = MaterialTheme.shapes.medium,
            color = colors.first,
        ) {
            Text(
                text = message.body,
                color = colors.second,
                modifier = Modifier.padding(
                    horizontal = if (compact) 8.dp else 10.dp,
                    vertical = if (compact) 6.dp else 8.dp,
                ),
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            )
        }
    }
}