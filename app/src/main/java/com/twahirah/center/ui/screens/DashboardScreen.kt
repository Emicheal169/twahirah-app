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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalLibrary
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.R
import com.twahirah.center.model.AnnouncementRecord
import com.twahirah.center.model.AttendanceSummary
import com.twahirah.center.model.EnrollmentItem
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.model.NavRoute
import com.twahirah.center.model.Role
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
import com.twahirah.center.ui.theme.SurfaceMuted
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.Formatters

@Composable
fun DashboardScreen(
    user: UserProfile,
    enrollments: List<EnrollmentItem>,
    announcements: List<AnnouncementRecord>,
    attendanceSummary: AttendanceSummary,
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
                            text = "${user.studentCode} · ${user.role.label} Portal",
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
                            text = "Continue your active lessons, check class attendance, and review center notices.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SurfaceWhite.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = { onNavigate(NavRoute.COURSES) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceWhite,
                                contentColor = EmeraldBrand
                            ),
                            modifier = Modifier.testTag("explore_courses_button")
                        ) {
                            Text("Explore Courses", style = MaterialTheme.typography.labelLarge)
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

        // Quick Actions row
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

        // My Learning header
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
                                color = InkMuted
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
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, Hairline),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldBrand,
                modifier = Modifier.size(20.dp)
            )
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
