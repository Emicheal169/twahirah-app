package com.twahirah.center.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ExternalLinks {
    const val OFFICIAL_WHATSAPP_PHONE = "+256773194482"

    fun normalizeForWhatsApp(phoneRaw: String): String {
        val digits = phoneRaw.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            digits.startsWith("0") && digits.length >= 10 -> "256${digits.drop(1)}"
            else -> digits
        }
    }

    fun openWhatsAppChat(context: Context, phoneRaw: String, message: String = ""): Boolean {
        val digits = normalizeForWhatsApp(phoneRaw)
        if (digits.length < 9) {
            Toast.makeText(context, "No valid WhatsApp number available.", Toast.LENGTH_SHORT).show()
            return false
        }
        val encoded = Uri.encode(message)
        val url = if (message.isBlank()) {
            "https://wa.me/$digits"
        } else {
            "https://wa.me/$digits?text=$encoded"
        }
        return openUrl(context, url, "Unable to open WhatsApp on this device.")
    }

    fun openUrl(context: Context, rawUrl: String, errorMessage: String = "Unable to open link."): Boolean {
        val trimmed = rawUrl.trim()
        val uri = try {
            Uri.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        val scheme = uri?.scheme?.lowercase()
        if (uri == null || (scheme != "https" && scheme != "http" && scheme != "tel")) {
            Toast.makeText(context, "Invalid link address.", Toast.LENGTH_SHORT).show()
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            false
        }
    }
}
