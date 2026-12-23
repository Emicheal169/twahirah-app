package com.twahirah.center.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.AttendanceEntry
import com.twahirah.center.model.AttendanceStatus
import com.twahirah.center.model.AttendanceSummary
import com.twahirah.center.model.Role
import com.twahirah.center.model.RosterItem
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.LabeledDropdown
import com.twahirah.center.ui.components.LabeledTextField
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.GoldAccent
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.util.Formatters

private data class AttendanceStyle(
    val color: Color,
    val icon: ImageVector
)

private fun attendanceStyle(status: AttendanceStatus): AttendanceStyle = when (status) {
    AttendanceStatus.PRESENT -> AttendanceStyle(EmeraldBrand, Icons.Outlined.Check)
    AttendanceStatus.LATE -> AttendanceStyle(GoldAccent, Icons.Outlined.Schedule)
    AttendanceStatus.EXCUSED -> AttendanceStyle(InkMuted, Icons.Outlined.RemoveCircleOutline)
    AttendanceStatus.ABSENT -> AttendanceStyle(ErrorAccent, Icons.Outlined.Cancel)
}

@Composable
fun AttendanceScreen(
    user: UserProfile,
    myRecords: List<AttendanceEntry>,
    summary: AttendanceSummary,
    roster: List<RosterItem>,
    recentStaff: List<AttendanceEntry>,
    onMarkAttendance: (
        enrollmentId: Int,
        sessionDate: String,
        status: AttendanceStatus,
        remarks: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val isStaff = user.role == Role.TEACHER || user.role == Role.ADMIN
    var selectedRoster by remember { mutableStateOf(roster.firstOrNull()) }
    var sessionDate by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var status by remember { mutableStateOf(AttendanceStatus.PRESENT) }
    var remarks by remember { mutableStateOf("") }

    LaunchedEffect(roster) {
        if (selectedRoster == null || roster.none { it.enrollmentId == selectedRoster?.enrollmentId }) {
            selectedRoster = roster.firstOrNull()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Attendance",
                subtitle = if (isStaff) {
                    "Record class attendance for enrolled students and review recent sessions."
                } else {
                    "Track your recorded attendance across all Twahirah Islamic Center sessions."
                }
            )
        }

        if (isStaff) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AttendanceMetricTile(
                        "Present",
                        recentStaff.count { it.status == AttendanceStatus.PRESENT },
                        EmeraldBrand,
                        Modifier.weight(1f)
                    )
                    AttendanceMetricTile(
                        "Late",
                        recentStaff.count { it.status == AttendanceStatus.LATE },
                        GoldAccent,
                        Modifier.weight(1f)
                    )
                    AttendanceMetricTile(
                        "Excused",
                        recentStaff.count { it.status == AttendanceStatus.EXCUSED },
                        InkMuted,
                        Modifier.weight(1f)
                    )
                    AttendanceMetricTile(
                        "Absent",
                        recentStaff.count { it.status == AttendanceStatus.ABSENT },
                        ErrorAccent,
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Mark Session Attendance",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        if (roster.isEmpty()) {
                            Text(
                                text = "No students are enrolled yet. Once students register and enroll in courses, they will appear in this roster.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        } else {
                            LabeledDropdown(
                                label = "Student & Course",
                                options = roster,
                                selectedOption = selectedRoster,
                                optionLabel = { "${it.studentName} (${it.studentCode}) — ${it.courseTitle}" },
                                onSelect = { selectedRoster = it }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LabeledTextField(
                                    label = "Session Date",
                                    value = sessionDate,
                                    onValueChange = { sessionDate = it },
                                    placeholder = "YYYY-MM-DD",
                                    isMono = true,
                                    modifier = Modifier.weight(1f)
                                )
                                LabeledDropdown(
                                    label = "Status",
                                    options = AttendanceStatus.entries,
                                    selectedOption = status,
                                    optionLabel = { it.label },
                                    onSelect = { status = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            LabeledTextField(
                                label = "Remarks",
                                optionalHint = "(Optional)",
                                value = remarks,
                                onValueChange = { remarks = it },
                                placeholder = "e.g. Recited Surah Al-Mulk accurately"
                            )
                            EmeraldPrimaryButton(
                                text = "Save Attendance",
                                onClick = {
                                    val target = selectedRoster ?: return@EmeraldPrimaryButton
                                    onMarkAttendance(target.enrollmentId, sessionDate, status, remarks) {
                                        remarks = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "save_attendance_button"
                            )
                        }
                    }
                }
            }

            item {
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Recent Entries",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                    HorizontalDivider(color = Hairline)
                    if (recentStaff.isEmpty()) {
                        Text(
                            text = "No attendance records marked yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    } else {
                        recentStaff.forEachIndexed { idx, row ->
                            val st = attendanceStyle(row.status)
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = st.icon,
                                            contentDescription = row.status.label,
                                            tint = st.color,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = row.status.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = st.color
                                        )
                                    }
                                }
                                Text(
                                    text = "${row.studentCode ?: "-"} · ${Formatters.formatDate(row.sessionDate)}",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontSize = 11.sp,
                                    color = InkMuted
                                )
                                Text(
                                    text = row.courseTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                if (!row.remarks.isNullOrBlank()) {
                                    Text(
                                        text = row.remarks,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Ink
                                    )
                                }
                            }
                            if (idx < recentStaff.lastIndex) HorizontalDivider(color = Hairline)
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AttendanceMetricTile("Present", summary.present, EmeraldBrand, Modifier.weight(1f))
                    AttendanceMetricTile("Late", summary.late, GoldAccent, Modifier.weight(1f))
                    AttendanceMetricTile("Excused", summary.excused, InkMuted, Modifier.weight(1f))
                    AttendanceMetricTile("Absent", summary.absent, ErrorAccent, Modifier.weight(1f))
                }
            }

            if (myRecords.isEmpty()) {
                item {
                    EmptyPlaceholder(
                        message = "No attendance entries have been recorded yet. Your teacher will log each live session here."
                    )
                }
            } else {
                item {
                    PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Session Log",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                        )
                        HorizontalDivider(color = Hairline)
                        myRecords.forEachIndexed { idx, row ->
                            val st = attendanceStyle(row.status)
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
                                        text = Formatters.formatDate(row.sessionDate),
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 12.sp,
                                        color = InkMuted
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = st.icon,
                                            contentDescription = row.status.label,
                                            tint = st.color,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = row.status.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = st.color
                                        )
                                    }
                                }
                                Text(
                                    text = row.courseTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink
                                )
                                Text(
                                    text = row.remarks ?: "—",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            if (idx < myRecords.lastIndex) HorizontalDivider(color = Hairline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceMetricTile(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    PortalCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
        Spacer(Modifier.size(4.dp))
        Text(
            text = value.toString(),
            fontFamily = IbmPlexMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp,
            color = color
        )
    }
}
