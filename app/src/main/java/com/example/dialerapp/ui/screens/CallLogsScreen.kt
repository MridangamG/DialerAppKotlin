package com.example.dialerapp.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.CallLog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallMissed
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dialerapp.ui.components.ContactAvatar
import com.example.dialerapp.ui.theme.AccentRed
import com.example.dialerapp.ui.theme.TextPrimary
import com.example.dialerapp.ui.theme.TextSecondary
import com.example.dialerapp.viewmodel.CallViewModel
import com.example.dialerapp.viewmodel.RealCallLog
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CallLogsScreen(viewModel: CallViewModel) {
    val context = LocalContext.current
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    var hasPermission by remember { mutableStateOf(false) }
    var numberToCall by remember { mutableStateOf<String?>(null) }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && !numberToCall.isNullOrBlank()) {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$numberToCall")
            }
            context.startActivity(intent)
            numberToCall = null
        } else if (!isGranted) {
            Toast.makeText(context, "Call permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val readLogPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            viewModel.loadCallLogs()
        }
    }

    LaunchedEffect(Unit) {
        readLogPermissionLauncher.launch(Manifest.permission.READ_CALL_LOG)
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp, start = 16.dp)) {
                Text(
                    text = "Recent Calls",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    ) { paddingValues ->
        if (!hasPermission) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Permission required to view call logs")
            }
        } else if (callLogs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("No recent calls", color = TextSecondary)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                items(callLogs) { log ->
                    CallLogItem(log = log) {
                        numberToCall = log.number
                        callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
fun CallLogItem(log: RealCallLog, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(name = log.name, number = log.number, size = 48.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            val displayName = if (!log.name.isNullOrBlank()) log.name else log.number
            Text(
                text = displayName,
                color = if (log.type == CallLog.Calls.MISSED_TYPE) AccentRed else TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (log.type) {
                    CallLog.Calls.MISSED_TYPE -> Icons.Default.CallMissed
                    CallLog.Calls.INCOMING_TYPE -> Icons.Default.CallReceived
                    CallLog.Calls.OUTGOING_TYPE -> Icons.Default.CallMade
                    else -> Icons.Default.CallMade
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                val typeName = when (log.type) {
                    CallLog.Calls.MISSED_TYPE -> "Missed"
                    CallLog.Calls.INCOMING_TYPE -> "Incoming"
                    CallLog.Calls.OUTGOING_TYPE -> "Outgoing"
                    CallLog.Calls.REJECTED_TYPE -> "Rejected"
                    CallLog.Calls.VOICEMAIL_TYPE -> "Voicemail"
                    else -> "Unknown"
                }
                val durationText = if (log.duration > 0) " • ${log.duration}s" else ""
                Text(
                    text = "$typeName$durationText",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
        val date = Date(log.date)
        val format = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        Text(
            text = format.format(date),
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
