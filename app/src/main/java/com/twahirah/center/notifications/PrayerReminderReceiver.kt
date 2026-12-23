package com.twahirah.center.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.twahirah.center.MainActivity
import com.twahirah.center.R
import com.twahirah.center.data.PrayerCalcMethod
import com.twahirah.center.data.PrayerName
import com.twahirah.center.data.PrayerTimeCalculator

object PrayerReminderPrefs {
    private const val PREFS = "twahirah_prayer_prefs"
    private const val KEY_PREFIX = "remind_"
    private const val KEY_METHOD = "calc_method"
    private const val KEY_HANAFI = "hanafi_asr"
    private const val KEY_LAT = "saved_lat"
    private const val KEY_LON = "saved_lon"
    private const val KEY_LOC_LABEL = "saved_loc_label"

    fun isEnabled(context: Context, prayer: PrayerName): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("$KEY_PREFIX${prayer.key}", false)

    fun setEnabled(context: Context, prayer: PrayerName, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("$KEY_PREFIX${prayer.key}", enabled)
            .apply()
    }

    fun getMethod(context: Context): PrayerCalcMethod {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_METHOD, null)
        return PrayerCalcMethod.fromId(id)
    }

    fun setMethod(context: Context, method: PrayerCalcMethod) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_METHOD, method.id)
            .apply()
    }

    fun isHanafi(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_HANAFI, false)

    fun setHanafi(context: Context, hanafi: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HANAFI, hanafi)
            .apply()
    }

    fun saveLocation(context: Context, lat: Double, lon: Double, label: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAT, lat.toString())
            .putString(KEY_LON, lon.toString())
            .putString(KEY_LOC_LABEL, label)
            .apply()
    }

    fun getLocation(context: Context): Triple<Double, Double, String> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lat = p.getString(KEY_LAT, null)?.toDoubleOrNull() ?: PrayerTimeCalculator.DEFAULT_LAT
        val lon = p.getString(KEY_LON, null)?.toDoubleOrNull() ?: PrayerTimeCalculator.DEFAULT_LON
        val label = p.getString(KEY_LOC_LABEL, null) ?: "Wakiso / Kampala, Uganda"
        return Triple(lat, lon, label)
    }
}

object PrayerReminderScheduler {
    const val CHANNEL_ID = "twahirah_prayer_reminders"
    const val EXTRA_PRAYER_KEY = "prayer_key"
    const val EXTRA_PRAYER_TIME = "prayer_time_label"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Prayer Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for the five mandatory daily prayers (Fajr, Dhuhr, Asr, Maghrib, and Isha)."
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun pendingIntentFor(
        context: Context,
        prayer: PrayerName,
        timeLabel: String
    ): PendingIntent {
        val intent = Intent(context, PrayerReminderReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_KEY, prayer.key)
            putExtra(EXTRA_PRAYER_TIME, timeLabel)
        }
        return PendingIntent.getBroadcast(
            context,
            prayer.ordinal + 400,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedulePrayer(context: Context, prayer: PrayerName) {
        if (!prayer.isMandatory) return
        ensureChannel(context)
        val (lat, lon, _) = PrayerReminderPrefs.getLocation(context)
        val method = PrayerReminderPrefs.getMethod(context)
        val hanafi = PrayerReminderPrefs.isHanafi(context)
        val now = System.currentTimeMillis()
        val todaySlot = PrayerTimeCalculator.calculateForDate(0, lat, lon, method, hanafi)
            .firstOrNull { it.prayer == prayer }
        val targetSlot = if (todaySlot != null && todaySlot.timeMillis > now + 5000L) {
            todaySlot
        } else {
            PrayerTimeCalculator.calculateForDate(1, lat, lon, method, hanafi)
                .first { it.prayer == prayer }
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntentFor(context, prayer, targetSlot.formattedTime)
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                targetSlot.timeMillis,
                pi
            )
        } catch (_: Exception) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, targetSlot.timeMillis, pi)
        }
    }

    fun cancelPrayer(context: Context, prayer: PrayerName) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntentFor(context, prayer, "")
        alarmManager.cancel(pi)
    }

    fun rescheduleAllEnabled(context: Context) {
        PrayerName.entries.filter { it.isMandatory }.forEach { prayer ->
            if (PrayerReminderPrefs.isEnabled(context, prayer)) {
                schedulePrayer(context, prayer)
            }
        }
    }
}

class PrayerReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra(PrayerReminderScheduler.EXTRA_PRAYER_KEY) ?: return
        val timeLabel = intent.getStringExtra(PrayerReminderScheduler.EXTRA_PRAYER_TIME) ?: ""
        val prayer = PrayerName.entries.firstOrNull { it.key == key } ?: return

        PrayerReminderScheduler.ensureChannel(context)

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (canNotify) {
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                prayer.ordinal + 500,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, PrayerReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("${prayer.displayName} Prayer (${prayer.arabicName})")
                .setContentText("Assalamu Alaikum! It is time for ${prayer.displayName} prayer${if (timeLabel.isNotBlank()) " ($timeLabel)" else ""}.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build()
            try {
                NotificationManagerCompat.from(context).notify(prayer.ordinal + 600, notification)
            } catch (_: SecurityException) { }
        }

        // Automatically queue tomorrow's reminder for this prayer
        if (PrayerReminderPrefs.isEnabled(context, prayer)) {
            PrayerReminderScheduler.schedulePrayer(context, prayer)
        }
    }
}
