package com.twahirah.center.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.twahirah.center.data.PrayerCalcMethod
import com.twahirah.center.data.PrayerName
import com.twahirah.center.data.PrayerTimeCalculator
import com.twahirah.center.data.PrayerTimeSlot
import com.twahirah.center.notifications.PrayerReminderPrefs
import com.twahirah.center.notifications.PrayerReminderScheduler
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.LabeledDropdown
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SegmentedControl
import com.twahirah.center.ui.theme.AmiriFamily
import com.twahirah.center.ui.theme.EmeraldBannerDark
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.FrauncesFamily
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.OrangeBorder
import com.twahirah.center.ui.theme.OrangeBrand
import com.twahirah.center.ui.theme.OrangeDeep
import com.twahirah.center.ui.theme.OrangeWash
import com.twahirah.center.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@SuppressLint("MissingPermission")
private fun fetchLastKnownGps(context: Context): Location? {
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return null
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    return listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    ).mapNotNull { provider ->
        try {
            lm.getLastKnownLocation(provider)
        } catch (_: Exception) {
            null
        }
    }.maxByOrNull { it.time }
}

@Composable
fun PrayerTimesScreen() {
    val context = LocalContext.current
    val initialLoc = remember { PrayerReminderPrefs.getLocation(context) }

    var latitude by remember { mutableDoubleStateOf(initialLoc.first) }
    var longitude by remember { mutableDoubleStateOf(initialLoc.second) }
    var locationLabel by remember { mutableStateOf(initialLoc.third) }
    var method by remember { mutableStateOf(PrayerReminderPrefs.getMethod(context)) }
    var hanafiAsr by remember { mutableStateOf(PrayerReminderPrefs.isHanafi(context)) }
    var dayOffset by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var pendingEnablePrayer by remember { mutableStateOf<PrayerName?>(null) }

    val reminders = remember {
        mutableStateMapOf<PrayerName, Boolean>().apply {
            PrayerName.entries.filter { it.isMandatory }.forEach { p ->
                this[p] = PrayerReminderPrefs.isEnabled(context, p)
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val prayer = pendingEnablePrayer
        pendingEnablePrayer = null
        if (granted && prayer != null) {
            PrayerReminderPrefs.setEnabled(context, prayer, true)
            reminders[prayer] = true
            PrayerReminderScheduler.schedulePrayer(context, prayer)
            Toast.makeText(context, "${prayer.displayName} daily reminder enabled.", Toast.LENGTH_SHORT).show()
        } else if (!granted) {
            Toast.makeText(context, "Allow notifications to receive daily prayer reminders.", Toast.LENGTH_SHORT).show()
        }
    }

    val refreshGps: () -> Unit = {
        val loc = fetchLastKnownGps(context)
        if (loc != null) {
            val lbl = "GPS: ${String.format(Locale.US, "%.3f", loc.latitude)}, ${String.format(Locale.US, "%.3f", loc.longitude)}"
            latitude = loc.latitude
            longitude = loc.longitude
            locationLabel = lbl
            PrayerReminderPrefs.saveLocation(context, loc.latitude, loc.longitude, lbl)
            PrayerReminderScheduler.rescheduleAllEnabled(context)
            Toast.makeText(context, "Prayer times updated for your GPS location.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Using Wakiso / Kampala, Uganda (default).", Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) {
            refreshGps()
        }
    }

    val toggleReminder: (PrayerName, Boolean) -> Unit = { prayer, enable ->
        if (!enable) {
            PrayerReminderPrefs.setEnabled(context, prayer, false)
            reminders[prayer] = false
            PrayerReminderScheduler.cancelPrayer(context, prayer)
        } else {
            val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            if (needsPermission) {
                pendingEnablePrayer = prayer
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                PrayerReminderPrefs.setEnabled(context, prayer, true)
                reminders[prayer] = true
                PrayerReminderScheduler.schedulePrayer(context, prayer)
                Toast.makeText(context, "${prayer.displayName} daily reminder enabled.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val todaySchedule = remember(nowMillis / 1000L, latitude, longitude, method, hanafiAsr) {
        PrayerTimeCalculator.getTodayScheduleWithNext(
            nowMillis = nowMillis,
            latitude = latitude,
            longitude = longitude,
            method = method,
            hanafiAsr = hanafiAsr
        )
    }

    val viewedSlots = remember(dayOffset, latitude, longitude, method, hanafiAsr) {
        PrayerTimeCalculator.calculateForDate(dayOffset, latitude, longitude, method, hanafiAsr)
    }

    val dateFormatter = remember { SimpleDateFormat("EEEE, d MMM yyyy", Locale.US) }
    val viewedDateLabel = remember(dayOffset) {
        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        dateFormatter.format(Date(c.timeInMillis))
    }

    val anyReminderEnabled = reminders.values.any { it }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Prayer Times",
                subtitle = "Daily times for all 5 mandatory prayers (Fajr, Dhuhr, Asr, Maghrib, Isha) with local reminders."
            )
        }

        // Next Prayer Countdown Hero Card (Green + Orange)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = EmeraldBrand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(EmeraldBannerDark, EmeraldBrand))
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = OrangeBrand
                            ) {
                                Text(
                                    text = "NEXT PRAYER",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = SurfaceWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = todaySchedule.nextMandatory.prayer.arabicName,
                                fontFamily = AmiriFamily,
                                fontSize = 26.sp,
                                color = SurfaceWhite.copy(alpha = 0.92f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = todaySchedule.nextMandatory.prayer.displayName,
                                    fontFamily = FrauncesFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 28.sp,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = todaySchedule.nextMandatory.formattedTime,
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = SurfaceWhite.copy(alpha = 0.9f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "in ${todaySchedule.countdownText}",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = SurfaceWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                        Text(
                            text = "${todayHijriFormatted()} · $locationLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Day navigation bar
        item {
            PortalCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { dayOffset -= 1 },
                        modifier = Modifier.testTag("prayer_prev_day_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous day",
                            tint = Ink
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (dayOffset) {
                                0 -> "Today"
                                1 -> "Tomorrow"
                                -1 -> "Yesterday"
                                else -> viewedDateLabel
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldBrand
                        )
                        Text(
                            text = viewedDateLabel,
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (dayOffset != 0) {
                            IconButton(
                                onClick = { dayOffset = 0 },
                                modifier = Modifier.testTag("prayer_jump_today_button")
                            ) {
                                Icon(
                                    Icons.Outlined.Today,
                                    contentDescription = "Jump to today",
                                    tint = OrangeDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { dayOffset += 1 },
                            modifier = Modifier.testTag("prayer_next_day_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next day",
                                tint = Ink
                            )
                        }
                    }
                }
            }
        }

        // Quick enable-all reminders bar
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (anyReminderEnabled) EmeraldWash else OrangeWash,
                border = BorderStroke(1.dp, if (anyReminderEnabled) EmeraldBorder else OrangeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (anyReminderEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                            contentDescription = null,
                            tint = if (anyReminderEnabled) EmeraldBrand else OrangeDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (anyReminderEnabled) {
                                "${reminders.values.count { it }} of 5 daily prayer reminders active"
                            } else {
                                "Turn on daily alerts for the 5 mandatory prayers"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Ink
                        )
                    }
                    TextButton(
                        onClick = {
                            val targetState = !reminders.values.all { it }
                            PrayerName.entries.filter { it.isMandatory }.forEach { prayer ->
                                toggleReminder(prayer, targetState)
                            }
                        },
                        modifier = Modifier.testTag("prayer_toggle_all_reminders_button")
                    ) {
                        Text(
                            text = if (reminders.values.all { it }) "Mute all" else "Remind all",
                            color = if (anyReminderEnabled) EmeraldBrand else OrangeDeep,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Daily Prayer Slots Card
        item {
            PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                viewedSlots.forEachIndexed { idx, slot ->
                    val isNext = dayOffset == 0 &&
                        slot.prayer.isMandatory &&
                        slot.prayer == todaySchedule.nextMandatory.prayer &&
                        slot.timeMillis == todaySchedule.nextMandatory.timeMillis
                    val enabled = reminders[slot.prayer] ?: false
                    PrayerRowItem(
                        slot = slot,
                        isNext = isNext,
                        reminderEnabled = enabled,
                        onToggleReminder = { next -> toggleReminder(slot.prayer, next) }
                    )
                    if (idx < viewedSlots.lastIndex) {
                        HorizontalDivider(color = Hairline)
                    }
                }
            }
        }

        // Location & Calculation Settings
        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Location & Calculation Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    LabeledDropdown(
                        label = "Calculation Method",
                        options = PrayerCalcMethod.entries,
                        selectedOption = method,
                        optionLabel = { it.label },
                        onSelect = { selected ->
                            method = selected
                            PrayerReminderPrefs.setMethod(context, selected)
                            PrayerReminderScheduler.rescheduleAllEnabled(context)
                        }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Asr Juristic Method",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted
                        )
                        SegmentedControl(
                            options = listOf("Shafi'i / Standard", "Hanafi"),
                            selectedIndex = if (hanafiAsr) 1 else 0,
                            onSelect = { idx ->
                                val h = idx == 1
                                hanafiAsr = h
                                PrayerReminderPrefs.setHanafi(context, h)
                                PrayerReminderScheduler.rescheduleAllEnabled(context)
                            }
                        )
                    }
                    EmeraldPrimaryButton(
                        text = "Use My GPS Location",
                        onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                refreshGps()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "prayer_use_gps_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerRowItem(
    slot: PrayerTimeSlot,
    isNext: Boolean,
    reminderEnabled: Boolean,
    onToggleReminder: (Boolean) -> Unit
) {
    val bgColor = when {
        isNext -> OrangeWash
        !slot.prayer.isMandatory -> SurfaceWhite
        else -> SurfaceWhite
    }
    Surface(color = bgColor, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isNext -> OrangeBrand
                        slot.prayer.isMandatory -> EmeraldWash
                        else -> OrangeWash
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (slot.prayer == PrayerName.SUNRISE) Icons.Outlined.WbSunny else Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = when {
                            isNext -> SurfaceWhite
                            slot.prayer.isMandatory -> EmeraldBrand
                            else -> OrangeDeep
                        },
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = slot.prayer.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isNext) OrangeDeep else Ink
                        )
                        Text(
                            text = slot.prayer.arabicName,
                            fontFamily = AmiriFamily,
                            fontSize = 18.sp,
                            color = InkMuted
                        )
                        if (isNext) {
                            Surface(shape = RoundedCornerShape(6.dp), color = OrangeBrand) {
                                Text(
                                    text = "NEXT",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SurfaceWhite,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (slot.prayer.isMandatory) "Mandatory (Fard)" else "Sunrise (Shuruq)",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = slot.formattedTime,
                    fontFamily = IbmPlexMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (isNext) OrangeDeep else EmeraldBrand
                )
                if (slot.prayer.isMandatory) {
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = onToggleReminder,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SurfaceWhite,
                            checkedTrackColor = EmeraldBrand,
                            uncheckedThumbColor = InkMuted,
                            uncheckedTrackColor = SurfaceWhite
                        ),
                        modifier = Modifier.testTag("prayer_remind_${slot.prayer.key}_switch")
                    )
                } else {
                    Spacer(Modifier.size(8.dp))
                }
            }
        }
    }
}
