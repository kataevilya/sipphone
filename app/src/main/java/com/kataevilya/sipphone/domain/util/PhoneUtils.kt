package com.kataevilya.sipphone.domain.util

import com.kataevilya.sipphone.domain.model.Contact

/** Keeps a leading plus and digits for dialing. */
fun normalizeNumber(raw: String): String = raw.trim().filter { it.isDigit() || it == '+' }

/** Key used to compare numbers written in different formats (last 10 digits). */
fun phoneKey(raw: String): String {
    val digits = raw.filter(Char::isDigit)
    return if (digits.length > 10) digits.takeLast(10) else digits
}

fun List<Contact>.findByNumber(number: String): Contact? {
    val key = phoneKey(number)
    if (key.isEmpty()) return null
    return firstOrNull { phoneKey(it.number) == key }
}

fun initialsOf(name: String?, number: String): String {
    val trimmed = name?.trim().orEmpty()
    if (trimmed.isNotEmpty()) {
        val parts = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (parts.size >= 2) {
            "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
        } else {
            trimmed.take(2).uppercase()
        }
    }
    val digits = number.filter(Char::isDigit)
    return if (digits.length >= 2) digits.takeLast(2) else "#"
}

fun formatDuration(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, secs)
    } else {
        "%02d:%02d".format(minutes, secs)
    }
}

private val T9_MAP: Map<Char, Char> = buildMap {
    fun add(digit: Char, letters: String) = letters.forEach { put(it, digit) }
    add('2', "abcабвг")
    add('3', "defдеёжз")
    add('4', "ghiийкл")
    add('5', "jklмноп")
    add('6', "mnoрсту")
    add('7', "pqrsфхцч")
    add('8', "tuvшщъы")
    add('9', "wxyzьэюя")
}

fun nameToT9(name: String): String = buildString {
    name.lowercase().forEach { ch ->
        val digit = T9_MAP[ch]
        when {
            digit != null -> append(digit)
            ch.isLetterOrDigit() -> append(' ')
            else -> append(' ')
        }
    }
}

fun suggestContacts(contacts: List<Contact>, typed: String, limit: Int = 3): List<Contact> {
    val digits = typed.filter(Char::isDigit)
    if (digits.isEmpty()) return emptyList()
    return contacts.asSequence()
        .filter { contact ->
            val numberDigits = contact.number.filter(Char::isDigit)
            numberDigits.contains(digits) ||
                nameToT9(contact.name).split(' ').any { it.startsWith(digits) }
        }
        .take(limit)
        .toList()
}
