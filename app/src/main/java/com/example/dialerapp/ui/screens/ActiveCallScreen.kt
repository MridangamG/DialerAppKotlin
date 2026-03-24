package com.example.dialerapp.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dialerapp.ui.components.ContactAvatar
import com.example.dialerapp.ui.theme.*

@Composable
fun ActiveCallScreen(
    number: String,
    contactName: String?,
    durationSeconds: Int,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        // ── Avatar ──────────────────────────────────────────────────
        ContactAvatar(
            name = contactName,
            number = number,
            size = 100.dp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ── Contact Info ────────────────────────────────────────────
        if (contactName != null) {
            Text(
                text = contactName,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Text(
            text = number,
            fontSize = if (contactName != null) 16.sp else 26.sp,
            fontWeight = FontWeight.Light,
            color = if (contactName != null) TextSecondary else TextPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Timer ───────────────────────────────────────────────────
        Text(
            text = formatDuration(durationSeconds),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = AccentGreen,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        // ── Control Buttons ─────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CallControlButton(
                icon = if (isMuted) Icons.Default.MicOff else Icons.Outlined.Mic,
                label = if (isMuted) "Unmute" else "Mute",
                isActive = isMuted,
                activeColor = AccentRed,
                onClick = onToggleMute
            )

            CallControlButton(
                icon = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Outlined.VolumeOff,
                label = "Speaker",
                isActive = isSpeakerOn,
                activeColor = AccentBlue,
                onClick = onToggleSpeaker
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // ── End Call ────────────────────────────────────────────────
        FloatingActionButton(
            onClick = onEndCall,
            containerColor = AccentRed,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier.size(72.dp)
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

@Composable
private fun CallControlButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) activeColor.copy(alpha = 0.2f) else DialPadButton,
        label = "control_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isActive) activeColor else TextPrimary,
        label = "control_icon"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = bgColor,
                contentColor = iconColor
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}

/** Formats seconds to MM:SS. */
private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
