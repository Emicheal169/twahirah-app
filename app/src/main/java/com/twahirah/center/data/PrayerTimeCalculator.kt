package com.twahirah.center.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerCalcMethod(
    val id: String,
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    MWL("mwl", "Muslim World League", 18.0, 17.0),
    UMM_AL_QURA("makkah", "Umm al-Qura (Makkah)", 18.5, 0.0, ishaMinutesAfterMaghrib = 90),
    EGYPT("egypt", "Egyptian Authority", 19.5, 17.5),
    ISNA("isna", "ISNA (North America)", 15.0, 15.0);

    companion object {
        fun fromId(id: String?): PrayerCalcMethod =
            entries.firstOrNull { it.id == id } ?: MWL
    }
}

enum class PrayerName(
    val key: String,
    val displayName: String,
    val arabicName: String,
    val isMandatory: Boolean
) {
    FAJR("fajr", "Fajr", "الفجر", true),
    SUNRISE("sunrise", "Sunrise", "الشروق", false),
    DHUHR("dhuhr", "Dhuhr", "الظهر", true),
    ASR("asr", "Asr", "العصر", true),
    MAGHRIB("maghrib", "Maghrib", "المغرب", true),
    ISHA("isha", "Isha", "العشاء", true)
}

data class PrayerTimeSlot(
    val prayer: PrayerName,
    val timeMillis: Long,
    val formattedTime: String
)

data class DailyPrayerSchedule(
    val slots: List<PrayerTimeSlot>,
    val nextMandatory: PrayerTimeSlot,
    val countdownText: String
)

object PrayerTimeCalculator {
    // Default coordinates: Wakiso / Kampala, Uganda (Twahirah Islamic Center)
    const val DEFAULT_LAT = 0.3476
    const val DEFAULT_LON = 32.5825

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        var angle = a - 360.0 * floor(a / 360.0)
        if (angle < 0) angle += 360.0
        return angle
    }

    private fun fixHour(h: Double): Double {
        var hour = h - 24.0 * floor(h / 24.0)
        if (hour < 0) hour += 24.0
        return hour
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return decl to eqt
    }

    private fun hourAngleHours(lat: Double, decl: Double, angleDeg: Double): Double {
        val cosH = (-sin(degToRad(angleDeg)) - sin(degToRad(lat)) * sin(degToRad(decl))) /
            (cos(degToRad(lat)) * cos(degToRad(decl)))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return radToDeg(acos(clamped)) / 15.0
    }

    private fun asrOffsetHours(lat: Double, decl: Double, shadowFactor: Double): Double {
        val angle = -radToDeg(atan(1.0 / (shadowFactor + tan(degToRad(kotlin.math.abs(lat - decl))))))
        return hourAngleHours(lat, decl, angle)
    }

    fun calculateForDate(
        dayOffset: Int,
        latitude: Double = DEFAULT_LAT,
        longitude: Double = DEFAULT_LON,
        method: PrayerCalcMethod = PrayerCalcMethod.MWL,
        hanafiAsr: Boolean = false
    ): List<PrayerTimeSlot> {
        val baseCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val year = baseCal.get(Calendar.YEAR)
        val month = baseCal.get(Calendar.MONTH) + 1
        val day = baseCal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = TimeZone.getDefault().getOffset(baseCal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd + 0.5)

        val dhuhr = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqt)
        val sunrise = dhuhr - hourAngleHours(latitude, decl, 0.833)
        val sunset = dhuhr + hourAngleHours(latitude, decl, 0.833)
        val fajr = dhuhr - hourAngleHours(latitude, decl, method.fajrAngle)
        val asr = dhuhr + asrOffsetHours(latitude, decl, if (hanafiAsr) 2.0 else 1.0)
        val maghrib = sunset
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            maghrib + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhr + hourAngleHours(latitude, decl, method.ishaAngle)
        }

        val hoursMap = listOf(
            PrayerName.FAJR to fajr,
            PrayerName.SUNRISE to sunrise,
            PrayerName.DHUHR to dhuhr,
            PrayerName.ASR to asr,
            PrayerName.MAGHRIB to maghrib,
            PrayerName.ISHA to isha
        )

        return hoursMap.map { (prayer, decimalHours) ->
            val roundedMinutes = kotlin.math.round(fixHour(decimalHours) * 60.0).toInt()
            val h24 = (roundedMinutes / 60) % 24
            val m = roundedMinutes % 60
            val slotCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, h24)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val period = if (h24 >= 12) "PM" else "AM"
            val h12 = when {
                h24 == 0 -> 12
                h24 > 12 -> h24 - 12
                else -> h24
            }
            val label = String.format(Locale.US, "%d:%02d %s", h12, m, period)
            PrayerTimeSlot(prayer = prayer, timeMillis = slotCal.timeInMillis, formattedTime = label)
        }
    }

    fun getTodayScheduleWithNext(
        nowMillis: Long = System.currentTimeMillis(),
        latitude: Double = DEFAULT_LAT,
        longitude: Double = DEFAULT_LON,
        method: PrayerCalcMethod = PrayerCalcMethod.MWL,
        hanafiAsr: Boolean = false
    ): DailyPrayerSchedule {
        val today = calculateForDate(0, latitude, longitude, method, hanafiAsr)
        val mandatoryToday = today.filter { it.prayer.isMandatory }
        val next = mandatoryToday.firstOrNull { it.timeMillis > nowMillis }
            ?: calculateForDate(1, latitude, longitude, method, hanafiAsr)
                .first { it.prayer == PrayerName.FAJR }

        val diffSec = ((next.timeMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val hrs = diffSec / 3600L
        val mins = (diffSec % 3600L) / 60L
        val secs = diffSec % 60L
        val countdown = if (hrs > 0) {
            String.format(Locale.US, "%dh %02dm %02ds", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%dm %02ds", mins, secs)
        }

        return DailyPrayerSchedule(
            slots = today,
            nextMandatory = next,
            countdownText = countdown
        )
    }
}
