package com.example.dialerapp.model

import java.time.LocalDateTime

enum class CallType {
    OUTGOING,
    INCOMING,
    MISSED
}

data class CallLog(
    val id: String = java.util.UUID.randomUUID().toString(),
    val number: String,
    val contactName: String?,
    val type: CallType,
    val durationSeconds: Int = 0,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
