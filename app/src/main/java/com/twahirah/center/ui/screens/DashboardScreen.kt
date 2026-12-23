package com.twahirah.center.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.R
import com.twahirah.center.data.PrayerTimeCalculator
import com.twahirah.center.notifications.PrayerReminderPrefs
import com.twahirah.center.model.AnnouncementRecord
import com.twahirah.center.model.AttendanceEntry
import com.twahirah.center.model.AttendanceStatus
import com.twahirah.center.model.AttendanceSummary
import com.twahirah.center.model.EnrollmentItem
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.model.NavRoute
import com.twahirah.center.model.Role
import com.twahirah.center.model.TeacherActivityItem
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.components.CourseThumbnail
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.LabeledDropdown
import com.twahirah.center.ui.components.LabeledTextField
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.theme.EmeraldBannerDark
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
import com.twahirah.center.ui.theme.SurfaceMuted
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.Formatters

@Composable
fun DashboardScreen(
    user: UserProfile,
    enrollments: List<EnrollmentItem>,
    announcements: List<AnnouncementRecord>,
    attendanceSummary: AttendanceSummary,
    pendingEnrollmentsCount: Int = 0,
    pendingPaymentsCount: Int = 0,
    activeEnrollmentsCount: Int = 0,
    teachersCount: Int = 0,
    studentAttendance: List<AttendanceEntry> = emptyList(),
    teachers: List<TeacherActivityItem> = emptyList(),
    onNavigate: (NavRoute) -> Unit,
    onOpenClassroom: (Int) -> Unit,
    onPostAnnouncement: (title: String, category: String, body: String, onSuccess: () -> Unit) -> Unit
) {
    val isStaff = user.role == Role.ADMIN || user.role == Role.TEACHER
    var composeOpen by remember { mutableStateOf(false) }
    var annTitle by remember { mutableStateOf("") }
    var annCategory by remember { mutableStateOf("Academic Calendar") }
    var annBody by remember { mutableStateOf("") }

    val categoryOptions = listOf("Academic Calendar", "Payments", "Community", "Class Schedule")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Greeting Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldBrand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_courtyard),
                        contentDescription = "Twahirah Islamic Center courtyard",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        EmeraldBannerDark.copy(alpha = 0.92f),
                                        EmeraldBannerDark.copy(alpha = 0.72f),
                                        EmeraldBannerDark.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = when (user.role) {
                                Role.ADMIN -> "${user.studentCode} · Administrator"
                                Role.TEACHER -> "${user.studentCode} · Teacher Workspace"
                                Role.STUDENT -> "${user.studentCode} · Student Portal"
                            },
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 11.sp,
                            color = SurfaceWhite.copy(alpha = 0.82f)
                        )
                        Text(
                            text = "Assalamu Alaikum, ${user.fullName}",
                            fontFamily = FrauncesFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            lineHeight = 30.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = when (user.role) {
                                Role.ADMIN -> "Approve student enrollments, verify MoMo receipts, monitor student sign-in attendance, and review teacher performance."
                                Role.TEACHER -> "Run live classes, reply to student questions, publish lessons, and record class attendance."
                                Role.STUDENT -> "Continue your active lessons, check class attendance, and review center notices."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SurfaceWhite.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = {
                                when (user.role) {
                                    Role.ADMIN -> onNavigate(NavRoute.ADMIN_ENROLLMENTS)
                                    Role.TEACHER -> onNavigate(NavRoute.LIVE_CLASSES)
                                    Role.STUDENT -> onNavigate(NavRoute.COURSES)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeBrand,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier.testTag("explore_courses_button")
                        ) {
                            Text(
                                text = when (user.role) {
                                    Role.ADMIN -> "Approve Enrollments"
                                    Role.TEACHER -> "Start Live Class"
                                    Role.STUDENT -> "Explore Courses"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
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

        // Role-specific Admin / Teacher Control Panel right at the top
        if (user.role == Role.ADMIN) {
            item {
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Admin Approvals & Oversight",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionTile(
                                title = "Approve",
                                subtitle = "$pendingEnrollmentsCount pending",
                                icon = Icons.Outlined.HowToReg,
                                onClick = { onNavigate(NavRoute.ADMIN_ENROLLMENTS) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_quick_approve_students",
                                useOrangeAccent = true
                            )
                            QuickActionTile(
                                title = "Payments",
                                subtitle = "$pendingPaymentsCount to verify",
                                icon = Icons.Outlined.VerifiedUser,
                                onClick = { onNavigate(NavRoute.ADMIN_PAYMENTS) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_quick_verify_payments",
                                useOrangeAccent = pendingPaymentsCount > 0
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionTile(
                                title = "Live Study",
                                subtitle = "Stream / Chat",
                                icon = Icons.Outlined.VideoCall,
                                onClick = { onNavigate(NavRoute.LIVE_CLASSES) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_quick_live_study"
                            )
                            QuickActionTile(
                                title = "Accounts",
                                subtitle = "$teachersCount teachers · $activeEnrollmentsCount active",
                                icon = Icons.Outlined.Group,
                                onClick = { onNavigate(NavRoute.ADMIN_USERS) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_quick_accounts"
                            )
                        }
                    }
                }
            }
        } else if (user.role == Role.TEACHER) {
            item {
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Teacher Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionTile(
                                title = "Live Class",
                                subtitle = "Stream / Chat",
                                icon = Icons.Outlined.VideoCall,
                                onClick = { onNavigate(NavRoute.LIVE_CLASSES) },
                                modifier = Modifier.weight(1f),
                                testTag = "teacher_quick_live_class"
                            )
                            QuickActionTile(
                                title = "Add Lesson",
                                subtitle = "Syllabus",
                                icon = Icons.Outlined.NoteAdd,
                                onClick = { onNavigate(NavRoute.ADMIN_ADD_LESSON) },
                                modifier = Modifier.weight(1f),
                                testTag = "teacher_quick_add_lesson"
                            )
                            QuickActionTile(
                                title = "Attendance",
                                subtitle = "Roster",
                                icon = Icons.Outlined.CalendarToday,
                                onClick = { onNavigate(NavRoute.ATTENDANCE) },
                                modifier = Modifier.weight(1f),
                                testTag = "teacher_quick_attendance"
                            )
                        }
                    }
                }
            }
        }

        if (user.role == Role.ADMIN) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Student Attendance & Sign-Ins",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Ink
                    )
                    TextButton(onClick = { onNavigate(NavRoute.ATTENDANCE) }) {
                        Text("View all", color = EmeraldBrand)
                    }
                }
            }
            item {
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    if (studentAttendance.isEmpty()) {
                        Text(
                            text = "No student sign-ins or attendance records logged yet. Each student who signs in or attends class appears here automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    } else {
                        studentAttendance.take(6).forEachIndexed { idx, row ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.studentName ?: "Student",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Ink
                                    )
                                    Text(
                                        text = row.status.label,
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = if (row.status == AttendanceStatus.PRESENT) EmeraldBrand else InkMuted
                                    )
                                }
                                Text(
                                    text = "${row.studentCode ?: "-"} · ${Formatters.formatDate(row.sessionDate)}",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontSize = 11.sp,
                                    color = InkMuted
                                )
                                Text(
                                    text = listOfNotNull(row.courseTitle, row.remarks).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            if (idx < studentAttendance.take(6).lastIndex) {
                                HorizontalDivider(color = Hairline)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Teacher Performance",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Ink
                    )
                    TextButton(onClick = { onNavigate(NavRoute.ADMIN_USERS) }) {
                        Text("Manage", color = EmeraldBrand)
                    }
                }
            }
            item {
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    if (teachers.isEmpty()) {
                        Text(
                            text = "No teacher accounts created yet. Add teachers under Accounts to track their lessons, live rooms, attendance marks, and replies.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    } else {
                        teachers.forEachIndexed { idx, t ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = t.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Ink
                                    )
                                    Text(
                                        text = t.studentCode,
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = EmeraldBrand
                                    )
                                }
                                Text(
                                    text = "${t.lessonsAdded} lessons · ${t.liveSessionsCount} live rooms · ${t.attendanceMarked} attendance marks · ${t.feedbackReplies} replies",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            if (idx < teachers.lastIndex) {
                                HorizontalDivider(color = Hairline)
                            }
                        }
                    }
                }
            }
        } else if (user.role == Role.TEACHER) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Student Attendance",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Ink
                    )
                    TextButton(onClick = { onNavigate(NavRoute.ATTENDANCE) }) {
                        Text("Open roster", color = EmeraldBrand)
                    }
                }
            }
            item {
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    if (studentAttendance.isEmpty()) {
                        Text(
                            text = "No student attendance records logged yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    } else {
                        studentAttendance.take(5).forEachIndexed { idx, row ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(row.studentName ?: "Student", style = MaterialTheme.typography.titleSmall, color = Ink)
                                    Text(row.status.label, fontFamily = IbmPlexMonoFamily, fontSize = 11.sp, color = EmeraldBrand)
                                }
                                Text(
                                    text = "${row.courseTitle} · ${Formatters.formatDate(row.sessionDate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            if (idx < studentAttendance.take(5).lastIndex) HorizontalDivider(color = Hairline)
                        }
                    }
                }
            }
        } else {
            // Student-only Quick Actions row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Courses",
                        subtitle = "${enrollments.size} enrolled",
                        icon = Icons.Outlined.LocalLibrary,
                        onClick = { onNavigate(NavRoute.COURSES) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_action_courses"
                    )
                    QuickActionTile(
                        title = "Submit MoMo",
                        subtitle = "Receipts",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        onClick = { onNavigate(NavRoute.PAYMENTS) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_action_payments"
                    )
                    QuickActionTile(
                        title = "Attendance",
                        subtitle = if (attendanceSummary.total > 0) {
                            "${attendanceSummary.present}/${attendanceSummary.total}"
                        } else "Log",
                        icon = Icons.Outlined.CalendarToday,
                        onClick = { onNavigate(NavRoute.ATTENDANCE) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_action_attendance"
                    )
                }
            }

            // My Learning header (students only)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Learning",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Ink
                    )
                    TextButton(onClick = { onNavigate(NavRoute.COURSES) }) {
                        Text("Browse catalog", color = EmeraldBrand)
                    }
                }
            }

            if (enrollments.isEmpty()) {
                item {
                    EmptyPlaceholder(
                        message = "You are not enrolled in any courses yet. Browse the catalog to begin learning.",
                        action = {
                            EmeraldPrimaryButton(
                                text = "Browse All Courses",
                                onClick = { onNavigate(NavRoute.COURSES) }
                            )
                        }
                    )
                }
            } else {
                items(enrollments, key = { it.id }) { item ->
                    EnrollmentProgressCard(
                        item = item,
                        onOpenClassroom = { onOpenClassroom(item.courseId) }
                    )
                }
            }
        }

        // Daily Islamic Tools card for all roles
        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Islamic Tools",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        TextButton(onClick = { onNavigate(NavRoute.ISLAMIC_TOOLS) }) {
                            Text("Open all", color = EmeraldBrand)
                        }
                    }
                    val dashContext = LocalContext.current
                    val nextPrayerInfo = remember {
                        val (lat, lon, _) = PrayerReminderPrefs.getLocation(dashContext)
                        val method = PrayerReminderPrefs.getMethod(dashContext)
                        val hanafi = PrayerReminderPrefs.isHanafi(dashContext)
                        PrayerTimeCalculator.getTodayScheduleWithNext(
                            latitude = lat,
                            longitude = lon,
                            method = method,
                            hanafiAsr = hanafi
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OrangeWash,
                        border = BorderStroke(1.dp, OrangeBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(NavRoute.PRAYER_TIMES) }
                            .testTag("dash_tool_prayer_times")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = OrangeDeep,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Next Prayer: ${nextPrayerInfo.nextMandatory.prayer.displayName} · ${nextPrayerInfo.nextMandatory.formattedTime}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink
                                )
                                Text(
                                    text = "Tap for all 5 daily prayer times & reminders",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = OrangeDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionTile(
                            title = "Quran",
                            subtitle = "114 Surahs",
                            icon = Icons.Outlined.MenuBook,
                            onClick = { onNavigate(NavRoute.QURAN) },
                            modifier = Modifier.weight(1f),
                            testTag = "dash_tool_quran"
                        )
                        QuickActionTile(
                            title = "Qibla",
                            subtitle = "Compass",
                            icon = Icons.Outlined.Explore,
                            onClick = { onNavigate(NavRoute.QIBLA) },
                            modifier = Modifier.weight(1f),
                            testTag = "dash_tool_qibla",
                            useOrangeAccent = true
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionTile(
                            title = "Calendar",
                            subtitle = "Hijri dates",
                            icon = Icons.Outlined.CalendarMonth,
                            onClick = { onNavigate(NavRoute.ISLAMIC_CALENDAR) },
                            modifier = Modifier.weight(1f),
                            testTag = "dash_tool_calendar",
                            useOrangeAccent = true
                        )
                        QuickActionTile(
                            title = "Duas",
                            subtitle = "Daily azkar",
                            icon = Icons.Outlined.AutoStories,
                            onClick = { onNavigate(NavRoute.DUAS) },
                            modifier = Modifier.weight(1f),
                            testTag = "dash_tool_duas"
                        )
                    }
                }
            }
        }

        // Announcements header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Center Announcements",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Ink
                )
                if (isStaff) {
                    TextButton(
                        onClick = { composeOpen = !composeOpen },
                        modifier = Modifier.testTag("toggle_announcement_compose_button")
                    ) {
                        Icon(
                            imageVector = if (composeOpen) Icons.Outlined.Close else Icons.Outlined.Add,
                            contentDescription = null,
                            tint = EmeraldBrand,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = if (composeOpen) "Cancel" else "Post notice",
                            color = EmeraldBrand
                        )
                    }
                }
            }
        }

        if (composeOpen && isStaff) {
            item {
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LabeledTextField(
                            label = "Title",
                            value = annTitle,
                            onValueChange = { annTitle = it },
                            placeholder = "Announcement title"
                        )
                        LabeledDropdown(
                            label = "Category",
                            options = categoryOptions,
                            selectedOption = annCategory,
                            optionLabel = { it },
                            onSelect = { annCategory = it }
                        )
                        LabeledTextField(
                            label = "Message",
                            value = annBody,
                            onValueChange = { annBody = it },
                            placeholder = "Share a clear message for students...",
                            singleLine = false,
                            minLines = 3
                        )
                        EmeraldPrimaryButton(
                            text = "Publish Announcement",
                            onClick = {
                                onPostAnnouncement(annTitle, annCategory, annBody) {
                                    annTitle = ""
                                    annBody = ""
                                    composeOpen = false
                                }
                            },
                            modifier = Modifier.align(Alignment.End),
                            testTag = "publish_announcement_button"
                        )
                    }
                }
            }
        }

        item {
            PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                if (announcements.isEmpty()) {
                    Text(
                        text = "No announcements posted yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                } else {
                    announcements.forEachIndexed { idx, ann ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${ann.category} · ${Formatters.formatDate(ann.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OrangeDeep
                            )
                            Text(
                                text = ann.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Ink
                            )
                            Text(
                                text = ann.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                            Text(
                                text = ann.authorName,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        if (idx < announcements.lastIndex) {
                            HorizontalDivider(color = Hairline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
    useOrangeAccent: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, if (useOrangeAccent) OrangeBorder else Hairline),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (useOrangeAccent) OrangeWash else EmeraldWash,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (useOrangeAccent) OrangeDeep else EmeraldBrand,
                    modifier = Modifier.padding(7.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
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
        }
    }
}

@Composable
private fun EnrollmentProgressCard(
    item: EnrollmentItem,
    onOpenClassroom: () -> Unit
) {
    PortalCard(
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        CourseThumbnail(
            imageKey = item.imageKey,
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 8.5f)
        )
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${item.category} · ${if (item.status == EnrollmentStatus.ACTIVE) "Active access" else "Awaiting MoMo verification"}",
                style = MaterialTheme.typography.bodySmall,
                color = if (item.status == EnrollmentStatus.ACTIVE) EmeraldBrand else InkMuted
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Ink
            )
            Text(
                text = item.instructorName,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.completedCount} of ${item.lessonCount} lessons completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Text(
                        text = "${item.progressPct}%",
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Ink
                    )
                }
                LinearProgressIndicator(
                    progress = { (item.progressPct / 100f).coerceIn(0f, 1f) },
                    color = EmeraldBrand,
                    trackColor = SurfaceMuted,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.nextLessonTitle?.let { "Next: $it" } ?: "Open syllabus",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )
                EmeraldPrimaryButton(
                    text = "Open Classroom",
                    onClick = onOpenClassroom,
                    testTag = "open_classroom_${item.courseId}_button",
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}
