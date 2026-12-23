package com.twahirah.center.ui.screens

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.IslamicCalendar
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.FrauncesFamily
import com.twahirah.center.ui.theme.GoldAccent
import com.twahirah.center.ui.theme.GoldWash
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.SurfaceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HIJRI_MONTHS = listOf(
    "Muharram",
    "Safar",
    "Rabi' al-Awwal",
    "Rabi' ath-Thani",
    "Jumada al-Ula",
    "Jumada al-Akhirah",
    "Rajab",
    "Sha'ban",
    "Ramadan",
    "Shawwal",
    "Dhu al-Qi'dah",
    "Dhu al-Hijjah"
)

private data class IslamicEvent(
    val month: Int, // 0-indexed (0 = Muharram, 8 = Ramadan, 11 = Dhu al-Hijjah)
    val day: Int,
    val title: String,
    val note: String
)

private val ISLAMIC_EVENTS = listOf(
    IslamicEvent(0, 1, "Islamic New Year", "1 Muharram — Beginning of the Hijri year"),
    IslamicEvent(0, 10, "Day of Ashura", "10 Muharram — Recommended day of fasting"),
    IslamicEvent(2, 12, "Mawlid an-Nabi", "12 Rabi' al-Awwal — Birth of the Prophet (PBUH)"),
    IslamicEvent(6, 27, "Isra' wal Mi'raj", "27 Rajab — The Night Journey and Ascension"),
    IslamicEvent(7, 15, "Mid-Sha'ban", "15 Sha'ban — Preparation ahead of Ramadan"),
    IslamicEvent(8, 1, "First Day of Ramadan", "1 Ramadan — Start of the blessed month of fasting"),
    IslamicEvent(8, 27, "Laylat al-Qadr (Night 27)", "27 Ramadan — Seeking the Night of Decree"),
    IslamicEvent(9, 1, "Eid al-Fitr", "1 Shawwal — Festival marking the end of Ramadan"),
    IslamicEvent(11, 9, "Day of Arafah", "9 Dhu al-Hijjah — Recommended fast for non-pilgrims"),
    IslamicEvent(11, 10, "Eid al-Adha", "10 Dhu al-Hijjah — Festival of Sacrifice")
)

private data class CalendarDayCell(
    val hijriDay: Int,
    val gregorianDay: Int,
    val isToday: Boolean,
    val isFriday: Boolean,
    val eventTitle: String?
)

fun todayHijriFormatted(): String {
    val cal = IslamicCalendar()
    val day = cal.get(IcuCalendar.DAY_OF_MONTH)
    val month = HIJRI_MONTHS.getOrElse(cal.get(IcuCalendar.MONTH)) { "" }
    val year = cal.get(IcuCalendar.YEAR)
    return "$day $month $year AH"
}

@Composable
fun IslamicCalendarScreen() {
    val todayCal = remember { IslamicCalendar() }
    val todayYear = todayCal.get(IcuCalendar.YEAR)
    val todayMonth = todayCal.get(IcuCalendar.MONTH)
    val todayDay = todayCal.get(IcuCalendar.DAY_OF_MONTH)

    var monthOffset by remember { mutableIntStateOf(0) }
    val gregFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.US) }
    val gregMonthFormat = remember { SimpleDateFormat("MMM yyyy", Locale.US) }

    val displayCal = remember(monthOffset) {
        IslamicCalendar().apply {
            set(IcuCalendar.DAY_OF_MONTH, 1)
            add(IcuCalendar.MONTH, monthOffset)
        }
    }
    val displayYear = displayCal.get(IcuCalendar.YEAR)
    val displayMonth = displayCal.get(IcuCalendar.MONTH)
    val daysInMonth = displayCal.getActualMaximum(IcuCalendar.DAY_OF_MONTH)
    val firstDayOfWeek = displayCal.get(IcuCalendar.DAY_OF_WEEK) - 1 // 0 = Sun .. 6 = Sat

    val cells = remember(displayYear, displayMonth, daysInMonth) {
        List(daysInMonth) { idx ->
            val hDay = idx + 1
            val c = IslamicCalendar().apply {
                set(IcuCalendar.YEAR, displayYear)
                set(IcuCalendar.MONTH, displayMonth)
                set(IcuCalendar.DAY_OF_MONTH, hDay)
            }
            val dow = c.get(IcuCalendar.DAY_OF_WEEK)
            val gregDay = java.util.Calendar.getInstance().apply { timeInMillis = c.timeInMillis }
                .get(java.util.Calendar.DAY_OF_MONTH)
            val ev = ISLAMIC_EVENTS.firstOrNull { it.month == displayMonth && it.day == hDay }?.title
            CalendarDayCell(
                hijriDay = hDay,
                gregorianDay = gregDay,
                isToday = displayYear == todayYear && displayMonth == todayMonth && hDay == todayDay,
                isFriday = dow == IcuCalendar.FRIDAY,
                eventTitle = ev
            )
        }
    }

    val gregorianRangeLabel = remember(displayCal, daysInMonth) {
        val start = Date(displayCal.timeInMillis)
        val endCal = IslamicCalendar().apply {
            set(IcuCalendar.YEAR, displayYear)
            set(IcuCalendar.MONTH, displayMonth)
            set(IcuCalendar.DAY_OF_MONTH, daysInMonth)
        }
        val end = Date(endCal.timeInMillis)
        val startLbl = gregMonthFormat.format(start)
        val endLbl = gregMonthFormat.format(end)
        if (startLbl == endLbl) startLbl else "$startLbl – $endLbl"
    }

    val monthEvents = remember(displayMonth) {
        ISLAMIC_EVENTS.filter { it.month == displayMonth }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Islamic Calendar",
                subtitle = "Hijri dates with Gregorian equivalents, Jumu'ah highlights, and key annual Islamic occasions."
            )
        }

        // Today banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldBrand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TODAY · HIJRI DATE",
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 11.sp,
                            color = SurfaceWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "$todayDay ${HIJRI_MONTHS.getOrElse(todayMonth) { "" }} $todayYear AH",
                            fontFamily = FrauncesFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 22.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = gregFormat.format(Date()),
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.85f)
                        )
                    }
                    if (monthOffset != 0) {
                        TextButton(
                            onClick = { monthOffset = 0 },
                            modifier = Modifier.testTag("calendar_jump_today_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Today,
                                contentDescription = null,
                                tint = SurfaceWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(" Today", color = SurfaceWhite, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Month card & grid
        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { monthOffset -= 1 },
                            modifier = Modifier.testTag("calendar_prev_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Hijri month",
                                tint = Ink
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${HIJRI_MONTHS.getOrElse(displayMonth) { "" }} $displayYear AH",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Ink
                            )
                            Text(
                                text = gregorianRangeLabel,
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                        }
                        IconButton(
                            onClick = { monthOffset += 1 },
                            modifier = Modifier.testTag("calendar_next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Hijri month",
                                tint = Ink
                            )
                        }
                    }

                    // Weekday headers
                    val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        dayLabels.forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 5) EmeraldBrand else InkMuted,
                                fontWeight = if (idx == 5) FontWeight.SemiBold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val totalSlots = firstDayOfWeek + daysInMonth
                    val rows = (totalSlots + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (c in 0..6) {
                                    val slot = r * 7 + c
                                    val dayIdx = slot - firstDayOfWeek
                                    if (dayIdx in cells.indices) {
                                        val cell = cells[dayIdx]
                                        val bg = when {
                                            cell.isToday -> EmeraldBrand
                                            cell.eventTitle != null -> GoldWash
                                            cell.isFriday -> EmeraldWash
                                            else -> Color.Transparent
                                        }
                                        val border = when {
                                            cell.isToday -> BorderStroke(1.dp, EmeraldBrand)
                                            cell.eventTitle != null -> BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                            cell.isFriday -> BorderStroke(1.dp, EmeraldBorder)
                                            else -> null
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = bg,
                                            border = border,
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = cell.hijriDay.toString(),
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (cell.isToday || cell.isFriday) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = when {
                                                        cell.isToday -> SurfaceWhite
                                                        cell.isFriday -> EmeraldBrand
                                                        else -> Ink
                                                    }
                                                )
                                                Text(
                                                    text = cell.gregorianDay.toString(),
                                                    fontFamily = IbmPlexMonoFamily,
                                                    fontSize = 9.sp,
                                                    color = if (cell.isToday) SurfaceWhite.copy(alpha = 0.8f) else InkMuted
                                                )
                                            }
                                        }
                                    } else {
                                        Box(modifier = Modifier.weight(1f).aspectRatio(0.95f))
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = EmeraldBrand, label = "Today")
                        LegendDot(color = EmeraldWash, border = EmeraldBorder, label = "Jumu'ah")
                        LegendDot(color = GoldWash, border = GoldAccent, label = "Occasion")
                    }
                }
            }
        }

        // Month occasions
        if (monthEvents.isNotEmpty()) {
            item {
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Occasions in ${HIJRI_MONTHS.getOrElse(displayMonth) { "" }}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        monthEvents.forEach { ev ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Event,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(ev.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                                    Text(ev.note, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full year important Islamic dates
        item {
            PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Key Annual Islamic Dates",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = Hairline)
                ISLAMIC_EVENTS.forEachIndexed { idx, ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                            Text(ev.note, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        Text(
                            text = "${ev.day} ${HIJRI_MONTHS[ev.month].take(3)}",
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 11.sp,
                            color = EmeraldBrand
                        )
                    }
                    if (idx < ISLAMIC_EVENTS.lastIndex) HorizontalDivider(color = Hairline)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String, border: Color? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = color,
            border = border?.let { BorderStroke(1.dp, it) },
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
        ) {}
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
    }
}
