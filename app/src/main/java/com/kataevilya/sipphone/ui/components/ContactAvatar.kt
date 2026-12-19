package com.kataevilya.sipphone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.kataevilya.sipphone.domain.util.initialsOf

@Composable
fun ContactAvatar(
    name: String?,
    number: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val key = name?.takeIf { it.isNotBlank() } ?: number
    val container: Color
    val content: Color
    when (Math.floorMod(key.hashCode(), 3)) {
        0 -> {
            container = scheme.primaryContainer
            content = scheme.onPrimaryContainer
        }

        1 -> {
            container = scheme.secondaryContainer
            content = scheme.onSecondaryContainer
        }

        else -> {
            container = scheme.tertiaryContainer
            content = scheme.onTertiaryContainer
        }
    }
    val initials = remember(name, number) { initialsOf(name, number) }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = content,
            fontSize = (size.value * 0.36f).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
