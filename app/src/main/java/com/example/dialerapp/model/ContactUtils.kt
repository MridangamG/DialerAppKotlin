package com.example.dialerapp.model

/**
 * Simple hardcoded contact-name mapping for demo purposes.
 */
object ContactUtils {

    private val contacts = mapOf(
        "9876543210" to "Rahul Sharma",
        "9123456789" to "Priya Patel",
        "8001234567" to "Amit Kumar",
        "7890123456" to "Sneha Gupta",
        "9988776655" to "Vikram Singh",
        "1234567890" to "Alice Johnson",
        "0987654321" to "Bob Williams",
        "5551234567" to "Charlie Brown"
    )

    /** Returns a contact name for [number], or null if unknown. */
    fun getContactName(number: String): String? = contacts[number]

    /** Returns a random caller for simulating incoming calls. */
    fun getRandomCaller(): Pair<String, String> {
        val entry = contacts.entries.random()
        return entry.key to entry.value
    }
}
