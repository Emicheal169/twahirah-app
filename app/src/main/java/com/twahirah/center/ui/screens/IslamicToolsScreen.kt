package com.twahirah.center.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.data.DuasData
import com.twahirah.center.data.PrayerTimeCalculator
import com.twahirah.center.data.QuranRepository
import com.twahirah.center.model.NavRoute
import com.twahirah.center.notifications.PrayerReminderPrefs
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.theme.AmiriFamily
import com.twahirah.center.ui.theme.EmeraldBannerDark
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.FrauncesFamily
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.OrangeBorder
import com.twahirah.center.ui.theme.OrangeBrand
import com.twahirah.center.ui.theme.OrangeDeep
import com.twahirah.center.ui.theme.OrangeWash
import com.twahirah.center.ui.theme.SurfaceWhite
import java.util.Calendar

@Composable
fun IslamicToolsScreen(
    onNavigate: (NavRoute) -> Unit
) {
    val context = LocalContext.current
    val todayHijri = remember { todayHijriFormatted() }
    val lastSurahNumber = remember { QuranRepository.getLastReadSurah(context) }
    val lastSurah = remember(lastSurahNumber) {
        QuranRepository.allSurahs.firstOrNull { it.number == lastSurahNumber } ?: QuranRepository.allSurahs.first()
    }
    val featuredDua = remember {
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DuasData.all[dayIndex % DuasData.all.size]
    }
    val nextPrayerSchedule = remember {
        val (lat, lon, _) = PrayerReminderPrefs.getLocation(context)
        val method = PrayerReminderPrefs.getMethod(context)
        val hanafi = PrayerReminderPrefs.isHanafi(context)
        PrayerTimeCalculator.getTodayScheduleWithNext(
            latitude = lat,
            longitude = lon,
            method = method,
            hanafiAsr = hanafi
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Islamic Tools",
                subtitle = "Your daily Islamic companion: Holy Quran, Qibla compass, Hijri calendar, and authentic Duas."
            )
        }

        // Flagship Green + Orange Gradient Hero Card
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
                            Brush.linearGradient(
                                colors = listOf(EmeraldBannerDark, EmeraldBrand)
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                    text = "TODAY · HIJRI DATE",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = SurfaceWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = lastSurah.nameArabic,
                                fontFamily = AmiriFamily,
                                fontSize = 24.sp,
                                color = SurfaceWhite.copy(alpha = 0.92f)
                            )
                        }
                        Text(
                            text = todayHijri,
                            fontFamily = FrauncesFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 26.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Continue Quran: Surah ${lastSurah.number}. ${lastSurah.nameEnglish} (${lastSurah.ayahs} verses)",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = { onNavigate(NavRoute.QURAN) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeBrand,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier.testTag("tools_hero_continue_quran_button")
                        ) {
                            Text("Continue Reading", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.size(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Prominent Daily 5 Mandatory Prayer Times card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, OrangeBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(NavRoute.PRAYER_TIMES) }
                    .testTag("tool_card_prayer_times")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = OrangeWash,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = OrangeDeep,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "5 DAILY PRAYERS · NEXT SALAH",
                            fontFamily = IbmPlexMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = OrangeDeep
                        )
                        Text(
                            text = "${nextPrayerSchedule.nextMandatory.prayer.displayName} at ${nextPrayerSchedule.nextMandatory.formattedTime}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Ink
                        )
                        Text(
                            text = "In ${nextPrayerSchedule.countdownText} · Tap for all 5 times & alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = EmeraldBrand,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2x2 Green & Orange Companion Grid (inspired by WeMuslim layout)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolGridCard(
                        title = "Holy Quran",
                        subtitle = "All 114 Surahs",
                        badge = "Offline Ready",
                        icon = Icons.Outlined.MenuBook,
                        accentColor = EmeraldBrand,
                        bgTint = EmeraldWash,
                        borderTint = EmeraldBorder,
                        onClick = { onNavigate(NavRoute.QURAN) },
                        modifier = Modifier.weight(1f),
                        testTag = "tool_card_quran"
                    )
                    ToolGridCard(
                        title = "Qibla Finder",
                        subtitle = "Live Compass",
                        badge = "Kaaba Bearing",
                        icon = Icons.Outlined.Explore,
                        accentColor = OrangeDeep,
                        bgTint = OrangeWash,
                        borderTint = OrangeBorder,
                        onClick = { onNavigate(NavRoute.QIBLA) },
                        modifier = Modifier.weight(1f),
                        testTag = "tool_card_qibla"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolGridCard(
                        title = "Calendar",
                        subtitle = "Hijri & Events",
                        badge = "Ramadan & Eid",
                        icon = Icons.Outlined.CalendarMonth,
                        accentColor = OrangeDeep,
                        bgTint = OrangeWash,
                        borderTint = OrangeBorder,
                        onClick = { onNavigate(NavRoute.ISLAMIC_CALENDAR) },
                        modifier = Modifier.weight(1f),
                        testTag = "tool_card_calendar"
                    )
                    ToolGridCard(
                        title = "Daily Duas",
                        subtitle = "${DuasData.all.size} Authentic Duas",
                        badge = "Copy & Save",
                        icon = Icons.Outlined.AutoStories,
                        accentColor = EmeraldBrand,
                        bgTint = EmeraldWash,
                        borderTint = EmeraldBorder,
                        onClick = { onNavigate(NavRoute.DUAS) },
                        modifier = Modifier.weight(1f),
                        testTag = "tool_card_duas"
                    )
                }
            }
        }

        // Featured Dua of the Day with Orange accent border
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = OrangeWash,
                border = BorderStroke(1.dp, OrangeBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(NavRoute.DUAS) }
                    .testTag("featured_dua_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DUA OF THE DAY · ${featuredDua.category.uppercase()}",
                            fontFamily = IbmPlexMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = OrangeDeep
                        )
                        TextButton(onClick = { onNavigate(NavRoute.DUAS) }) {
                            Text("All Duas", color = EmeraldBrand, fontSize = 12.sp)
                        }
                    }
                    Text(
                        text = featuredDua.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Ink
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = featuredDua.arabic,
                            fontFamily = AmiriFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            color = Ink,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = featuredDua.translation,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Text(
                        text = featuredDua.reference,
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 10.sp,
                        color = OrangeDeep
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolGridCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    bgTint: Color,
    borderTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, borderTint),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = bgTint,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = bgTint
            ) {
                Text(
                    text = badge,
                    fontFamily = IbmPlexMonoFamily,
                    fontSize = 10.sp,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
