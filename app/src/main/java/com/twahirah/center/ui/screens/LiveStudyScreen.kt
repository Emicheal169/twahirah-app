package com.twahirah.center.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.Course
import com.twahirah.center.model.LivePlatform
import com.twahirah.center.model.LiveSessionItem
import com.twahirah.center.model.Role
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.LabeledDropdown
import com.twahirah.center.ui.components.LabeledTextField
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SegmentedControl
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.GoldAccent
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.util.ExternalLinks

@Composable
fun LiveStudyScreen(
    user: UserProfile,
    courses: List<Course>,
    sessions: List<LiveSessionItem>,
    onOpenStudyRoom: (LiveSessionItem) -> Unit,
    onAddSession: (
        courseId: Int,
        title: String,
        platform: LivePlatform,
        scheduleLabel: String,
        meetingUrl: String,
        notes: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteSession: (Int) -> Unit,
    onGoToPayments: (Int) -> Unit
) {
    val context = LocalContext.current
    val isStaff = user.role == Role.ADMIN || user.role == Role.TEACHER
    val filters = listOf("All", "In-App", "Chat", "Zoom")
    var filterIdx by remember { mutableIntStateOf(0) }
    var composeOpen by remember { mutableStateOf(false) }

    var selectedCourse by remember(courses) { mutableStateOf(courses.firstOrNull()) }
    var platform by remember { mutableStateOf(LivePlatform.IN_APP_LIVE) }
    var title by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("") }
    var meetingUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf<LiveSessionItem?>(null) }

    val visibleSessions = remember(sessions, filterIdx) {
        when (filterIdx) {
            1 -> sessions.filter { it.platform == LivePlatform.IN_APP_LIVE }
            2 -> sessions.filter { it.platform == LivePlatform.WHATSAPP }
            3 -> sessions.filter { it.platform == LivePlatform.ZOOM }
            else -> sessions
        }
    }

    confirmDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Remove Live Session") },
            text = { Text("Remove \"${target.title}\" and its in-app study messages?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteSession(target.id)
                    confirmDelete = null
                }) {
                    Text("Remove", color = ErrorAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) {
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
                title = "Live Study",
                subtitle = "Stream live video classes and learn in built-in group study rooms right inside this app—plus Zoom links for Zoom track students."
            )
        }

        // In-App Live Learning Banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldWash,
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Videocam,
                            contentDescription = null,
                            tint = EmeraldBrand,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Learn Directly Inside Twahirah",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                    }
                    Text(
                        text = "Learn 3 ways: stream live inside Twahirah (camera & mic), chat live with voice notes right in the app, or join scheduled Zoom classes—plus direct WhatsApp chat anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SubtleSecondaryButton(
                            text = "WhatsApp Chat",
                            onClick = {
                                ExternalLinks.openWhatsAppChat(
                                    context,
                                    ExternalLinks.OFFICIAL_WHATSAPP_PHONE,
                                    "Assalamu Alaikum Twahirah Islamic Center! I would like to chat about live classes."
                                )
                            },
                            tint = EmeraldBrand,
                            backgroundColor = MaterialTheme.colorScheme.surface,
                            testTag = "live_study_whatsapp_button",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Forum,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                        if (isStaff) {
                            SubtleSecondaryButton(
                                text = if (composeOpen) "Close" else "Create Room",
                                onClick = { composeOpen = !composeOpen },
                                tint = EmeraldBrand,
                                backgroundColor = MaterialTheme.colorScheme.surface,
                                testTag = "toggle_schedule_live_button",
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (composeOpen) Icons.Outlined.Close else Icons.Outlined.Add,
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

        // Teacher & Admin Live Session Scheduler
        if (isStaff && composeOpen) {
            item {
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Create Live Class or Study Group",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        LabeledDropdown(
                            label = "Course",
                            options = courses,
                            selectedOption = selectedCourse,
                            optionLabel = { it.title },
                            onSelect = { selectedCourse = it }
                        )
                        LabeledDropdown(
                            label = "Classroom Mode",
                            options = LivePlatform.entries,
                            selectedOption = platform,
                            optionLabel = { it.label },
                            onSelect = { platform = it }
                        )
                        LabeledTextField(
                            label = "Session Title",
                            value = title,
                            onValueChange = { title = it },
                            placeholder = when (platform) {
                                LivePlatform.IN_APP_LIVE -> "e.g. Evening Tajweed Live Room"
                                LivePlatform.WHATSAPP -> "e.g. Daily Duaa Study Group"
                                LivePlatform.ZOOM -> "e.g. Zoom Hadith Class"
                            },
                            testTag = "live_title_input"
                        )
                        LabeledTextField(
                            label = "Schedule / Time",
                            value = schedule,
                            onValueChange = { schedule = it },
                            placeholder = "e.g. Mon, Wed & Fri · 7:00 PM EAT",
                            testTag = "live_schedule_input"
                        )
                        if (platform != LivePlatform.WHATSAPP) {
                            LabeledTextField(
                                label = if (platform == LivePlatform.ZOOM) "Zoom Meeting URL" else "Stream / Jitsi URL",
                                optionalHint = if (platform == LivePlatform.IN_APP_LIVE) "(Leave blank to auto-create room)" else "",
                                value = meetingUrl,
                                onValueChange = { meetingUrl = it },
                                placeholder = if (platform == LivePlatform.ZOOM) "https://zoom.us/j/..." else "https://meet.jit.si/...",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                testTag = "live_url_input"
                            )
                        }
                        LabeledTextField(
                            label = "Class Notes",
                            optionalHint = "(Optional)",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Preparation instructions or reading page.",
                            singleLine = false,
                            minLines = 2
                        )
                        EmeraldPrimaryButton(
                            text = "Publish Classroom",
                            onClick = {
                                val course = selectedCourse ?: return@EmeraldPrimaryButton
                                onAddSession(
                                    course.id,
                                    title,
                                    platform,
                                    schedule,
                                    meetingUrl,
                                    notes
                                ) {
                                    title = ""
                                    schedule = ""
                                    meetingUrl = ""
                                    notes = ""
                                    composeOpen = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "publish_live_session_button"
                        )
                    }
                }
            }
        }

        item {
            SegmentedControl(
                options = filters,
                selectedIndex = filterIdx,
                onSelect = { filterIdx = it }
            )
        }

        if (visibleSessions.isEmpty()) {
            item {
                EmptyPlaceholder(message = "No live classrooms posted yet for this filter.")
            }
        } else {
            items(visibleSessions, key = { it.id }) { session ->
                PortalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldWash
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = when (session.platform) {
                                            LivePlatform.IN_APP_LIVE -> Icons.Outlined.Videocam
                                            LivePlatform.WHATSAPP -> Icons.Outlined.Forum
                                            LivePlatform.ZOOM -> Icons.Outlined.VideoCall
                                        },
                                        contentDescription = null,
                                        tint = EmeraldBrand,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = session.platform.label,
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = EmeraldBrand
                                    )
                                }
                            }
                            if (isStaff) {
                                IconButton(
                                    onClick = { confirmDelete = session },
                                    modifier = Modifier.testTag("delete_live_${session.id}_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove live session",
                                        tint = ErrorAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Ink
                        )
                        Text(
                            text = "${session.courseTitle} · ${session.teacherName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        Text(
                            text = session.scheduleLabel,
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 12.sp,
                            color = Ink
                        )
                        if (!session.notes.isNullOrBlank()) {
                            Text(
                                text = session.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        HorizontalDivider(color = Hairline)
                        if (session.hasAccess) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EmeraldPrimaryButton(
                                    text = when (session.platform) {
                                        LivePlatform.IN_APP_LIVE -> "Enter Live Room"
                                        LivePlatform.WHATSAPP -> "Open Study Chat"
                                        LivePlatform.ZOOM -> "Open Zoom Link"
                                    },
                                    onClick = {
                                        if (session.platform == LivePlatform.ZOOM) {
                                            ExternalLinks.openUrl(
                                                context,
                                                session.meetingUrl,
                                                "No compatible app found to open this Zoom link."
                                            )
                                        } else {
                                            onOpenStudyRoom(session)
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "join_live_${session.id}_button",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = when (session.platform) {
                                                LivePlatform.IN_APP_LIVE -> Icons.Outlined.Videocam
                                                LivePlatform.WHATSAPP -> Icons.Outlined.Forum
                                                LivePlatform.ZOOM -> Icons.Outlined.OpenInNew
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                )
                                if (session.platform == LivePlatform.ZOOM) {
                                    SubtleSecondaryButton(
                                        text = "Chat",
                                        onClick = { onOpenStudyRoom(session) },
                                        tint = EmeraldBrand,
                                        backgroundColor = EmeraldWash
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Active enrollment required",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                SubtleSecondaryButton(
                                    text = "Unlock / Pay",
                                    onClick = { onGoToPayments(session.courseId) },
                                    tint = EmeraldBrand,
                                    backgroundColor = EmeraldWash
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
