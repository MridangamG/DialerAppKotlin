package com.example.dialerapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dialerapp.model.ContactUtils
import com.example.dialerapp.ui.components.ContactAvatar
import com.example.dialerapp.ui.theme.*

@Composable
fun OutgoingCallScreen(
    dialedNumber: String,
    onEndCall: () -> Unit
) {
    val contactName = ContactUtils.getContactName(dialedNumber)

    // Pulsing animation for "Calling…"
    val infiniteTransition = rememberInfiniteTransition(label = "calling_pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "calling_alpha"
    )

    // Avatar scale animation
    val avatarScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        // ── Avatar ──────────────────────────────────────────────────
        ContactAvatar(
            name = contactName,
            number = dialedNumber,
            size = 110.dp,
            modifier = Modifier.scale(avatarScale)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // ── Contact Name ────────────────────────────────────────────
        if (contactName != null) {
            Text(
                text = contactName,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // ── Phone Number ────────────────────────────────────────────
        Text(
            text = dialedNumber,
            fontSize = if (contactName != null) 18.sp else 28.sp,
            fontWeight = FontWeight.Light,
            color = if (contactName != null) TextSecondary else TextPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ── Calling Status ──────────────────────────────────────────
        Text(
            text = "Calling…",
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = AccentGreen,
            modifier = Modifier.alpha(alpha)
        )

        Spacer(modifier = Modifier.weight(1f))

        // ── End Call Button ─────────────────────────────────────────
        FloatingActionButton(
            onClick = onEndCall,
            containerColor = AccentRed,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            shape = CircleShape,
            modifier = Modifier
                .size(72.dp)
                .padding(bottom = 0.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CallEnd,
                contentDescription = "End Call",
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}
