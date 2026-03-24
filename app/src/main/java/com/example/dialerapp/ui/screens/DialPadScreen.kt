package com.example.dialerapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.CallMissed
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dialerapp.model.CallLog
import com.example.dialerapp.model.CallType
import com.example.dialerapp.ui.components.ContactAvatar
import com.example.dialerapp.ui.theme.*

/**
 * Data class representing a dial pad key.
 */
private data class DialKey(
    val digit: String,
    val letters: String = ""
)

private val dialKeys = listOf(
    DialKey("1", ""),
    DialKey("2", "ABC"),
    DialKey("3", "DEF"),
    DialKey("4", "GHI"),
    DialKey("5", "JKL"),
    DialKey("6", "MNO"),
    DialKey("7", "PQRS"),
    DialKey("8", "TUV"),
    DialKey("9", "WXYZ"),
    DialKey("*", ""),
    DialKey("0", "+"),
    DialKey("#", ""),
)

@Composable
fun DialPadScreen(
    dialedNumber: String,
    callHistory: List<CallLog>,
    onDigitPressed: (String) -> Unit,
    onBackspace: () -> Unit,
    onCallPressed: () -> Unit,
    onSimulateIncoming: () -> Unit,
    onRecentCallClicked: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Recent Calls / Spacer ──────────────────────────────────
        if (dialedNumber.isEmpty() && callHistory.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
            ) {
                items(callHistory, key = { it.id }) { log ->
                    RecentCallItem(log = log) { onRecentCallClicked(log.number) }
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // ── Number Display ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (dialedNumber.isEmpty()) "Enter number" else formatNumber(dialedNumber),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = if (dialedNumber.length > 10) 24.sp else 32.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 2.sp
                    ),
                    color = if (dialedNumber.isEmpty())
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    else
                        MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (dialedNumber.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackspace()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = "Backspace",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Dial Pad Grid ───────────────────────────────────────────
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (row in dialKeys.chunked(3)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (key in row) {
                        DialPadButton(
                            key = key,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDigitPressed(key.digit)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Bottom Action Buttons ───────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Simulate Incoming Call button
            SmallFloatingActionButton(
                onClick = onSimulateIncoming,
                containerColor = AccentBlue.copy(alpha = 0.15f),
                contentColor = AccentBlue,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneCallback,
                    contentDescription = "Simulate Incoming",
                    modifier = Modifier.size(22.dp)
                )
            }

            // Call Button (animated pulse)
            val infiniteTransition = rememberInfiniteTransition(label = "call_pulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.08f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = EaseInOutCubic),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse"
            )

            FloatingActionButton(
                onClick = onCallPressed,
                containerColor = AccentGreen,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp)
                    .scale(if (dialedNumber.isNotEmpty()) pulseScale else 1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Call",
                    modifier = Modifier.size(32.dp)
                )
            }

            // Spacer to balance the row
            Spacer(modifier = Modifier.size(52.dp))
        }
    }
}

@Composable
private fun DialPadButton(
    key: DialKey,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(DialPadButton)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(bounded = true, color = DialPadRipple),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = key.digit,
                fontSize = 28.sp,
                fontWeight = FontWeight.Normal,
                color = TextPrimary
            )
            if (key.letters.isNotEmpty()) {
                Text(
                    text = key.letters,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

/** Formats a phone number with spaces for readability. */
private fun formatNumber(number: String): String {
    return when {
        number.length <= 3 -> number
        number.length <= 6 -> "${number.substring(0, 3)} ${number.substring(3)}"
        number.length <= 10 -> "${number.substring(0, 3)} ${number.substring(3, 6)} ${number.substring(6)}"
        else -> "${number.substring(0, 3)} ${number.substring(3, 6)} ${number.substring(6, 10)} ${number.substring(10)}"
    }
}

@Composable
private fun RecentCallItem(log: CallLog, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(name = log.contactName, number = log.number, size = 48.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.contactName ?: log.number,
                color = if (log.type == CallType.MISSED) AccentRed else TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (log.type) {
                    CallType.MISSED -> Icons.Default.CallMissed
                    CallType.INCOMING -> Icons.Default.CallReceived
                    CallType.OUTGOING -> Icons.Default.CallMade
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                val typeName = log.type.name.lowercase().replaceFirstChar { it.titlecase() }
                Text(
                    text = if (log.durationSeconds > 0) "$typeName • ${log.durationSeconds}s" else typeName,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        val formatter = remember { java.time.format.DateTimeFormatter.ofPattern("HH:mm") }
        Text(
            text = log.timestamp.format(formatter),
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
