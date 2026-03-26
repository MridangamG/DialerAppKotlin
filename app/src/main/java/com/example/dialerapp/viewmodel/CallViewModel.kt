package com.example.dialerapp.viewmodel

import android.app.Application
import android.content.ContentResolver
import android.provider.CallLog
import android.provider.ContactsContract
import android.content.Context
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RealCallLog(
    val id: String,
    val number: String,
    val name: String?,
    val type: Int,
    val date: Long,
    val duration: Long
)

data class RealContact(
    val id: String,
    val name: String,
    val phoneNumber: String
)

class CallViewModel(application: Application) : AndroidViewModel(application) {

    private val _dialedNumber = MutableStateFlow("")
    val dialedNumber: StateFlow<String> = _dialedNumber.asStateFlow()

    private val _callLogs = MutableStateFlow<List<RealCallLog>>(emptyList())
    val callLogs: StateFlow<List<RealCallLog>> = _callLogs.asStateFlow()

    private val _contacts = MutableStateFlow<List<RealContact>>(emptyList())
    val contacts: StateFlow<List<RealContact>> = _contacts.asStateFlow()

    // ── Live Call State ─────────────────────────────────────────────
    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()

    private val _activeCallDuration = MutableStateFlow(0)
    val activeCallDuration: StateFlow<Int> = _activeCallDuration.asStateFlow()

    private var timerJob: Job? = null
    private var telephonyManager: TelephonyManager? = null

    init {
        setupTelephonyListener()
    }

    private fun setupTelephonyListener() {
        telephonyManager = getApplication<Application>().getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                telephonyManager?.registerTelephonyCallback(
                    getApplication<Application>().mainExecutor,
                    object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                        override fun onCallStateChanged(state: Int) {
                            handleCallState(state)
                        }
                    }
                )
            } else {
                @Suppress("DEPRECATION")
                telephonyManager?.listen(object : PhoneStateListener() {
                    @Deprecated("Deprecated in Java", ReplaceWith("handleCallState(state)"))
                    override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                        handleCallState(state)
                    }
                }, PhoneStateListener.LISTEN_CALL_STATE)
            }
        } catch (e: SecurityException) {
            // Missing READ_PHONE_STATE permission
            e.printStackTrace()
        }
    }

    fun handleCallState(state: Int) {
        when (state) {
            TelephonyManager.CALL_STATE_OFFHOOK -> {
                if (!_isCallActive.value) {
                    _isCallActive.value = true
                    startTimer()
                }
            }
            TelephonyManager.CALL_STATE_IDLE -> {
                if (_isCallActive.value) {
                    _isCallActive.value = false
                    stopTimer()
                    // Allow system database time to commit before refreshing logs
                    viewModelScope.launch {
                        delay(2000)
                        loadCallLogs()
                    }
                }
            }
            TelephonyManager.CALL_STATE_RINGING -> {
                // Tracking ringing state isn't strictly necessary for the timer, 
                // but we could track it if needed.
            }
        }
    }

    private fun startTimer() {
        _activeCallDuration.value = 0
        timerJob?.cancel()
        timerJob = viewModelScope.launch(Dispatchers.Main) {
            while (true) {
                delay(1000)
                _activeCallDuration.value += 1
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    // ── Dialpad Actions ─────────────────────────────────────────────
    fun onDigitPressed(digit: String) {
        if (_dialedNumber.value.length < 15) {
            _dialedNumber.value += digit
        }
    }

    fun onBackspace() {
        if (_dialedNumber.value.isNotEmpty()) {
            _dialedNumber.value = _dialedNumber.value.dropLast(1)
        }
    }

    fun clearNumber() {
        _dialedNumber.value = ""
    }

    fun setNumber(number: String) {
        _dialedNumber.value = number
    }

    // ── Data Loading ───────────────────────────────────────────────
    fun loadCallLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = mutableListOf<RealCallLog>()
            try {
                val resolver: ContentResolver = getApplication<Application>().contentResolver
                val cursor = resolver.query(
                    CallLog.Calls.CONTENT_URI,
                    arrayOf(CallLog.Calls._ID, CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME, CallLog.Calls.TYPE, CallLog.Calls.DATE, CallLog.Calls.DURATION),
                    null, null, "${CallLog.Calls.DATE} DESC"
                )
                
                cursor?.use {
                    val idIdx = it.getColumnIndex(CallLog.Calls._ID)
                    val numberIdx = it.getColumnIndex(CallLog.Calls.NUMBER)
                    val nameIdx = it.getColumnIndex(CallLog.Calls.CACHED_NAME)
                    val typeIdx = it.getColumnIndex(CallLog.Calls.TYPE)
                    val dateIdx = it.getColumnIndex(CallLog.Calls.DATE)
                    val durationIdx = it.getColumnIndex(CallLog.Calls.DURATION)
                    
                    while (it.moveToNext()) {
                        list.add(
                            RealCallLog(
                                id = if (idIdx != -1) it.getString(idIdx) ?: "" else "",
                                number = if (numberIdx != -1) it.getString(numberIdx) ?: "" else "",
                                name = if (nameIdx != -1) it.getString(nameIdx) else null,
                                type = if (typeIdx != -1) it.getInt(typeIdx) else 0,
                                date = if (dateIdx != -1) it.getLong(dateIdx) else 0L,
                                duration = if (durationIdx != -1) it.getLong(durationIdx) else 0L
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Permission not granted or query failed
                e.printStackTrace()
            }
            _callLogs.value = list
        }
    }

    fun loadContacts() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = mutableListOf<RealContact>()
            try {
                val resolver: ContentResolver = getApplication<Application>().contentResolver
                val cursor = resolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone._ID, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                    null, null, "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
                )
                
                cursor?.use {
                    val idIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
                    val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numberIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    
                    val addedNumbers = mutableSetOf<String>()
                    while (it.moveToNext()) {
                        val numRaw = if (numberIdx != -1) it.getString(numberIdx) else continue
                        val num = numRaw?.replace(" ", "")?.replace("-", "") ?: continue
                        if (num.isNotBlank() && !addedNumbers.contains(num)) {
                            list.add(
                                RealContact(
                                    id = if (idIdx != -1) it.getString(idIdx) ?: "" else "",
                                    name = if (nameIdx != -1) it.getString(nameIdx) ?: "" else "",
                                    phoneNumber = num
                                )
                            )
                            addedNumbers.add(num)
                        }
                    }
                }
            } catch (e: Exception) {
                // Permission not granted
                e.printStackTrace()
            }
            _contacts.value = list
        }
    }
}
