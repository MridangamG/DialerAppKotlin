package com.example.dialerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dialerapp.ui.theme.DarkSurfaceVar
import com.example.dialerapp.ui.theme.TextPrimary
import kotlin.math.absoluteValue

// A palette of vibrant colors for the avatar backgrounds
private val AvatarColors = listOf(
    Color(0xFFE57373), Color(0xFFF06292), Color(0xFFBA68C8), 
    Color(0xFF9575CD), Color(0xFF7986CB), Color(0xFF64B5F6),
    Color(0xFF4FC3F7), Color(0xFF4DD0E1), Color(0xFF4DB6AC),
    Color(0xFF81C784), Color(0xFFAED581), Color(0xFFFF8A65)
)

@Composable
fun ContactAvatar(
    name: String?,
    number: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val (initials, backgroundColor) = remember(name, number) {
        if (name.isNullOrBlank()) {
            "#" to DarkSurfaceVar
        } else {
            val parts = name.trim().split(" ")
            val init = when (parts.size) {
                1 -> parts[0].take(1).uppercase()
                else -> "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
            }
            // Use hash of the name to pick a consistent color
            val colorIndex = name.hashCode().absoluteValue % AvatarColors.size
            init to AvatarColors[colorIndex]
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = if (name.isNullOrBlank()) TextPrimary else Color.White,
            fontSize = (size.value * 0.4f).sp,
            fontWeight = FontWeight.Medium
        )
    }
}
