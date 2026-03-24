package com.example.dialerapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dialerapp.ui.components.ContactAvatar
import com.example.dialerapp.ui.theme.*

@Composable
fun IncomingCallScreen(
    callerNumber: String,
    callerName: String?,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    // Ring animation
    val infiniteTransition = rememberInfiniteTransition(label = "ring")

    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        // ── Avatar with ring pulse ──────────────────────────────────
        Box(contentAlignment = Alignment.Center) {
            // Outer ring pulse
            Surface(
                modifier = Modifier
                    .size(130.dp)
                    .scale(ringScale)
                    .alpha(ringAlpha * 0.3f),
                shape = CircleShape,
                color = AccentGreen.copy(alpha = 0.2f)
            ) {}

            ContactAvatar(
                name = callerName,
                number = callerNumber,
                size = 110.dp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── Caller Info ─────────────────────────────────────────────
        if (callerName != null) {
            Text(
                text = callerName,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = callerNumber,
            fontSize = if (callerName != null) 18.sp else 28.sp,
            fontWeight = FontWeight.Light,
            color = if (callerName != null) TextSecondary else TextPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Incoming Call",
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = AccentGreen,
            modifier = Modifier.alpha(ringAlpha)
        )

        Spacer(modifier = Modifier.weight(1f))

        // ── Accept / Reject Buttons ─────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Reject
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FloatingActionButton(
                    onClick = onReject,
                    containerColor = AccentRed,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "Reject",
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Decline",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            // Accept
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FloatingActionButton(
                    onClick = onAccept,
                    containerColor = AccentGreen,
                    contentColor = Color.Black,
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Accept",
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Accept",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}
