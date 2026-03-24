package com.example.dialerapp.model

/**
 * Sealed class representing all possible call states.
 * Transitions: Idle → Calling → Ended  (outgoing, no answer / end)
 *              Idle → Ringing → Active → Ended  (incoming, accepted)
 *              Idle → Ringing → Ended  (incoming, rejected)
 */
sealed class CallState {
    data object Idle : CallState()
    data class Calling(val number: String) : CallState()
    data class Ringing(val number: String, val contactName: String?) : CallState()
    data class Active(val number: String, val contactName: String?) : CallState()
    data object Ended : CallState()
}
