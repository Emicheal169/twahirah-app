package com.twahirah.center.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.AdminEnrollmentItem
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.model.TeacherActivityItem
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SegmentedControl
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.ErrorBg
import com.twahirah.center.ui.theme.GoldAccent
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.SurfaceMuted
import com.twahirah.center.util.ExternalLinks
import com.twahirah.center.util.Formatters

@Composable
fun AdminEnrollmentsScreen(
    enrollments: List<AdminEnrollmentItem>,
    teachers: List<TeacherActivityItem>,
    onApproveEnrollment: (Int) -> Unit,
    onSuspendEnrollment: (Int) -> Unit,
    onRemoveEnrollment: (Int) -> Unit
) {
    val context = LocalContext.current
    val tabs = listOf("Pending", "Learning", "All", "Teachers")
    var tabIdx by remember { mutableIntStateOf(0) }
    val tracks = listOf("All Tracks", "Zoom Track", "Study Chat Track")
    var trackIdx by remember { mutableIntStateOf(0) }
    var confirmRemove by remember { mutableStateOf<AdminEnrollmentItem?>(null) }

    val pendingCount = remember(enrollments) {
        enrollments.count { it.status == EnrollmentStatus.PENDING_PAYMENT }
    }
    val activeCount = remember(enrollments) {
        enrollments.count { it.status == EnrollmentStatus.ACTIVE }
    }
    val filteredEnrollments = remember(enrollments, tabIdx, trackIdx) {
        enrollments.filter { item ->
            val matchesStatus = when (tabIdx) {
                0 -> item.status == EnrollmentStatus.PENDING_PAYMENT
                1 -> item.status == EnrollmentStatus.ACTIVE
                else -> true
            }
            val matchesTrack = when (trackIdx) {
                1 -> item.courseCategory.contains("Zoom", ignoreCase = true)
                2 -> item.courseCategory.contains("WhatsApp", ignoreCase = true)
                else -> true
            }
            matchesStatus && matchesTrack
        }
    }

    confirmRemove?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmRemove = null },
            title = { Text("Remove Enrollment") },
            text = { Text("Remove ${target.studentName} from ${target.courseTitle}? Their attendance logs for this course will also be deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    onRemoveEnrollment(target.enrollmentId)
                    confirmRemove = null
                }) {
                    Text("Remove", color = ErrorAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = null }) {
                    Text("Cancel", color = InkMuted)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Enrollments & Tracking",
                subtitle = "Approve enrolled students, monitor active learning progress, remove entries, and track teacher activity."
            )
        }

        // Compact overview KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMiniStat(label = "Pending", value = pendingCount.toString(), modifier = Modifier.weight(1f))
                AdminMiniStat(label = "Learning", value = activeCount.toString(), modifier = Modifier.weight(1f))
                AdminMiniStat(label = "Teachers", value = teachers.size.toString(), modifier = Modifier.weight(1f))
            }
        }

        item {
            SegmentedControl(
                options = tabs,
                selectedIndex = tabIdx,
                onSelect = { tabIdx = it }
            )
        }

        if (tabIdx != 3) {
            item {
                SegmentedControl(
                    options = tracks,
                    selectedIndex = trackIdx,
                    onSelect = { trackIdx = it }
                )
            }
        }

        if (tabIdx == 3) {
            if (teachers.isEmpty()) {
                item {
                    EmptyPlaceholder(message = "No teacher accounts yet. Add teachers under Accounts in the menu.")
                }
            } else {
                items(teachers, key = { it.teacherId }) { teacher ->
                    PortalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = teacher.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Ink
                                    )
                                    Text(
                                        text = "${teacher.studentCode} · ${teacher.phoneNumber}",
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                    if (!teacher.email.isNullOrBlank()) {
                                        Text(
                                            text = teacher.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                                if (ExternalLinks.normalizeForWhatsApp(teacher.phoneNumber).length >= 9) {
                                    SubtleSecondaryButton(
                                        text = "WhatsApp",
                                        onClick = {
                                            ExternalLinks.openWhatsAppChat(
                                                context,
                                                teacher.phoneNumber,
                                                "Assalamu Alaikum Ustadh/Ustadha ${teacher.fullName}, checking in from Twahirah Admin."
                                            )
                                        },
                                        tint = EmeraldBrand,
                                        backgroundColor = EmeraldWash,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Chat,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                            HorizontalDivider(color = Hairline)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TeacherMetric("Lessons", teacher.lessonsAdded)
                                TeacherMetric("Attendance", teacher.attendanceMarked)
                                TeacherMetric("Replies", teacher.feedbackReplies)
                                TeacherMetric("Live", teacher.liveSessionsCount)
                            }
                        }
                    }
                }
            }
        } else {
            if (filteredEnrollments.isEmpty()) {
                item {
                    val emptyLabel = when (tabIdx) {
                        0 -> "No pending student enrollments waiting for approval."
                        1 -> "No active learning enrollments yet."
                        else -> "No students have enrolled yet."
                    }
                    EmptyPlaceholder(message = emptyLabel)
                }
            } else {
                items(filteredEnrollments, key = { it.enrollmentId }) { item ->
                    PortalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = item.studentName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Ink
                                    )
                                    Text(
                                        text = "${item.studentCode} · ${item.studentPhone}",
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                    if (!item.studentEmail.isNullOrBlank()) {
                                        Text(
                                            text = item.studentEmail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (item.status == EnrollmentStatus.ACTIVE) EmeraldWash else SurfaceMuted
                                ) {
                                    Text(
                                        text = if (item.status == EnrollmentStatus.ACTIVE) "Active" else "Pending",
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = if (item.status == EnrollmentStatus.ACTIVE) EmeraldBrand else GoldAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = item.courseTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Ink
                                )
                                val paymentBadge = when {
                                    item.hasVerifiedPayment -> "Payment Verified"
                                    item.hasPendingPayment -> "Payment Claim Submitted"
                                    else -> "Awaiting Payment"
                                }
                                Text(
                                    text = "${item.courseCategory} · $paymentBadge · Enrolled ${Formatters.formatDate(item.enrolledAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Progress: ${item.completedLessons}/${item.totalLessons} lessons (${item.progressPct}%)",
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                    Text(
                                        text = "${item.attendanceCount} sessions",
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (item.progressPct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = EmeraldBrand,
                                    trackColor = SurfaceMuted,
                                    strokeCap = StrokeCap.Round
                                )
                            }

                            HorizontalDivider(color = Hairline)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.status == EnrollmentStatus.PENDING_PAYMENT) {
                                    EmeraldPrimaryButton(
                                        text = "Approve",
                                        onClick = { onApproveEnrollment(item.enrollmentId) },
                                        testTag = "approve_enrollment_${item.enrollmentId}_button",
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                } else {
                                    SubtleSecondaryButton(
                                        text = "Pause",
                                        onClick = { onSuspendEnrollment(item.enrollmentId) },
                                        tint = GoldAccent,
                                        backgroundColor = SurfaceMuted,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.PauseCircleOutline,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                                if (ExternalLinks.normalizeForWhatsApp(item.studentPhone).length >= 9) {
                                    SubtleSecondaryButton(
                                        text = "WhatsApp",
                                        onClick = {
                                            ExternalLinks.openWhatsAppChat(
                                                context,
                                                item.studentPhone,
                                                "Assalamu Alaikum ${item.studentName}, regarding your enrollment in ${item.courseTitle} at Twahirah Islamic Center."
                                            )
                                        },
                                        tint = EmeraldBrand,
                                        backgroundColor = EmeraldWash,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Chat,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                SubtleSecondaryButton(
                                    text = "Remove",
                                    onClick = { confirmRemove = item },
                                    tint = ErrorAccent,
                                    backgroundColor = ErrorBg,
                                    testTag = "remove_enrollment_${item.enrollmentId}_button",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    PortalCard(
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Ink
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }
    }
}

@Composable
private fun TeacherMetric(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            fontFamily = IbmPlexMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = EmeraldBrand
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
    }
}
