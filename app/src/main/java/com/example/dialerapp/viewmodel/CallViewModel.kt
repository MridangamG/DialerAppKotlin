package com.example.dialerapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dialerapp.model.CallState
import com.example.dialerapp.model.ContactUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.dialerapp.model.CallLog
import com.example.dialerapp.model.CallType

class CallViewModel : ViewModel() {

    // ── Call State ───────────────────────────────────────────────────
    private val _callState = MutableStateFlow<CallState>(CallState.Idle)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    // ── Dialed Number (for dial pad input) ──────────────────────────
    private val _dialedNumber = MutableStateFlow("")
    val dialedNumber: StateFlow<String> = _dialedNumber.asStateFlow()

    // ── Call History ────────────────────────────────────────────────
    private val _callHistory = MutableStateFlow<List<CallLog>>(emptyList())
    val callHistory: StateFlow<List<CallLog>> = _callHistory.asStateFlow()
    private var currentCallType = CallType.OUTGOING

    // ── UI Toggles ──────────────────────────────────────────────────
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(false)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    // ── Call Timer (seconds elapsed) ────────────────────────────────
    private val _callDurationSeconds = MutableStateFlow(0)
    val callDurationSeconds: StateFlow<Int> = _callDurationSeconds.asStateFlow()

    private var timerJob: Job? = null
    private var simulateJob: Job? = null

    // ─────────────────────────────────────────────────────────────────
    // Dial Pad Actions
    // ─────────────────────────────────────────────────────────────────

    fun onDigitPressed(digit: String) {
        if (_dialedNumber.value.length < 15) {
            _dialedNumber.value += digit
        }
    }

    fun onBackspace() {
        _dialedNumber.value = _dialedNumber.value.dropLast(1)
    }

    fun clearNumber() {
        _dialedNumber.value = ""
    }

    // ─────────────────────────────────────────────────────────────────
    // Outgoing Call
    // ─────────────────────────────────────────────────────────────────

    fun initiateCall() {
        val number = _dialedNumber.value
        if (number.isBlank()) return

        currentCallType = CallType.OUTGOING
        _callState.value = CallState.Calling(number)

        // Simulate: auto-end after 10 s if the call is still in "Calling" state
        simulateJob?.cancel()
        simulateJob = viewModelScope.launch {
            delay(10_000)
            if (_callState.value is CallState.Calling) {
                logCurrentCall(CallType.OUTGOING, 0)
                _callState.value = CallState.Ended
                delay(2_000)
                resetToIdle()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Incoming Call (simulated)
    // ─────────────────────────────────────────────────────────────────

    fun simulateIncomingCall() {
        if (_callState.value != CallState.Idle) return

        currentCallType = CallType.INCOMING
        simulateJob?.cancel()
        simulateJob = viewModelScope.launch {
            delay(1_500) // short delay to feel realistic
            val (number, name) = ContactUtils.getRandomCaller()
            _callState.value = CallState.Ringing(number, name)
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Accept / Reject / End
    // ─────────────────────────────────────────────────────────────────

    fun acceptCall() {
        val current = _callState.value
        if (current is CallState.Ringing) {
            _callState.value = CallState.Active(current.number, current.contactName)
            startTimer()
        }
    }

    fun rejectCall() {
        simulateJob?.cancel()
        logCurrentCall(CallType.MISSED, 0)
        _callState.value = CallState.Ended
        viewModelScope.launch {
            delay(1_500)
            resetToIdle()
        }
    }

    fun endCall() {
        simulateJob?.cancel()
        stopTimer()
        val type = if (_callState.value is CallState.Ringing) CallType.MISSED else currentCallType
        logCurrentCall(type, _callDurationSeconds.value)
        _callState.value = CallState.Ended
        viewModelScope.launch {
            delay(1_500)
            resetToIdle()
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Mute / Speaker Toggles
    // ─────────────────────────────────────────────────────────────────

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun toggleSpeaker() {
        _isSpeakerOn.value = !_isSpeakerOn.value
    }

    // ─────────────────────────────────────────────────────────────────
    // Timer
    // ─────────────────────────────────────────────────────────────────

    private fun startTimer() {
        _callDurationSeconds.value = 0
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000)
                _callDurationSeconds.value += 1
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    // ─────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────

    private fun resetToIdle() {
        _callState.value = CallState.Idle
        _isMuted.value = false
        _isSpeakerOn.value = false
        _callDurationSeconds.value = 0
        clearNumber()
    }

    private fun logCurrentCall(type: CallType, duration: Int) {
        val current = _callState.value
        val number = when (current) {
            is CallState.Calling -> current.number
            is CallState.Ringing -> current.number
            is CallState.Active -> current.number
            else -> _dialedNumber.value
        }
        if (number.isBlank()) return
        val name = when (current) {
            is CallState.Ringing -> current.contactName
            is CallState.Active -> current.contactName
            else -> ContactUtils.getContactName(number)
        }
        val log = CallLog(number = number, contactName = name, type = type, durationSeconds = duration)
        _callHistory.value = listOf(log) + _callHistory.value
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        simulateJob?.cancel()
    }
}
