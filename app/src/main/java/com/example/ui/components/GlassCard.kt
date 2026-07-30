package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = GlassCardBorder,
    glowGradient: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val backgroundBrush = if (glowGradient) {
        Brush.linearGradient(
            colors = listOf(
                Color(0x26FFFFFF),
                Color(0x0EFFFFFF),
                Color(0x1F3B82F6)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x14FFFFFF),
                Color(0x0AFFFFFF)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundBrush)
            .border(
                width = 1.dp,
                brush = if (glowGradient) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.5f),
                            NeonPurple.copy(alpha = 0.5f),
                            NeonCyan.copy(alpha = 0.5f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            borderColor.copy(alpha = 0.3f),
                            borderColor.copy(alpha = 0.1f)
                        )
                    )
                },
                shape = shape
            )
            .padding(16.dp),
        content = content
    )
}

