package com.twahirah.center.util

import java.net.URI
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val ugxFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }

    fun formatUgx(amount: Int): String {
        if (amount <= 0) return "Open Access"
        return "UGX ${ugxFormat.format(amount)}"
    }

    fun formatUgxMonthly(amount: Int): String {
        if (amount <= 0) return "Open Access"
        return "UGX ${ugxFormat.format(amount)}/mo"
    }

    fun formatDate(isoOrDate: String): String {
        val output = SimpleDateFormat("d MMM yyyy", Locale.UK)
        val trimmed = isoOrDate.trim()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd"
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US)
                if (pattern.contains("'Z'")) {
                    parser.timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = parser.parse(trimmed)
                if (parsed != null) return output.format(parsed)
            } catch (_: Exception) {
                // try next
            }
        }
        return trimmed
    }

    fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun nowIso(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    fun hoursAgoIso(hours: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date(System.currentTimeMillis() - hours * 3_600_000L))
    }

    fun normalizePhone(phone: String): String =
        phone.replace(Regex("[\\s\\-()]"), "").trim()

    fun safeMediaUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            val uri = URI(raw.trim())
            val scheme = uri.scheme?.lowercase(Locale.US)
            if (scheme == "http" || scheme == "https") uri.toASCIIString() else null
        } catch (_: Exception) {
            null
        }
    }

    fun isValidEmail(email: String): Boolean =
        Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(email)

    fun isValidIsoDate(date: String): Boolean =
        Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(date)
}
