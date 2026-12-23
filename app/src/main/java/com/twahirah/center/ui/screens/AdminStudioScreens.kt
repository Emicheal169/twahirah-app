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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.Course
import com.twahirah.center.model.LessonType
import com.twahirah.center.model.PaymentEntry
import com.twahirah.center.model.PaymentStatus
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
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.ErrorBg
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.util.ExternalLinks
import com.twahirah.center.util.Formatters

@Composable
fun AdminPaymentsScreen(
    payments: List<PaymentEntry>,
    onDecision: (paymentId: Int, status: PaymentStatus) -> Unit
) {
    val filters = listOf("Pending", "Verified", "Rejected", "All")
    var filterIdx by remember { mutableIntStateOf(0) }
    val visible = remember(payments, filterIdx) {
        when (filterIdx) {
            0 -> payments.filter { it.status == PaymentStatus.PENDING }
            1 -> payments.filter { it.status == PaymentStatus.VERIFIED }
            2 -> payments.filter { it.status == PaymentStatus.REJECTED }
            else -> payments
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Verify Mobile Money",
                subtitle = "Review incoming MTN MoMo and Airtel Money references to issue receipts and unlock courses."
            )
        }
        item {
            SegmentedControl(
                options = filters,
                selectedIndex = filterIdx,
                onSelect = { filterIdx = it }
            )
        }
        if (visible.isEmpty()) {
            item {
                val label = if (filterIdx == 3) "" else "${filters[filterIdx].lowercase()} "
                EmptyPlaceholder(message = "No ${label}Mobile Money submissions found.")
            }
        } else {
            item {
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    visible.forEachIndexed { idx, p ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = p.studentName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink
                                )
                                Text(
                                    text = Formatters.formatUgx(p.amountUgx),
                                    fontFamily = IbmPlexMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Ink
                                )
                            }
                            Text(
                                text = "${p.studentCode} · ${p.senderPhone}",
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                            Text(
                                text = p.courseTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink
                            )
                            Text(
                                text = "${p.provider} · ${p.transactionRef} · ${Formatters.formatDate(p.paymentDate)}",
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PaymentStatusLabel(p.status)
                                if (p.status == PaymentStatus.PENDING) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SubtleSecondaryButton(
                                            text = "Reject",
                                            onClick = { onDecision(p.id, PaymentStatus.REJECTED) },
                                            tint = ErrorAccent,
                                            backgroundColor = ErrorBg,
                                            testTag = "reject_payment_${p.id}_button"
                                        )
                                        EmeraldPrimaryButton(
                                            text = "Approve",
                                            onClick = { onDecision(p.id, PaymentStatus.VERIFIED) },
                                            testTag = "approve_payment_${p.id}_button"
                                        )
                                    }
                                } else {
                                    Text(
                                        text = p.receiptNumber ?: "—",
                                        fontFamily = IbmPlexMonoFamily,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                        if (idx < visible.lastIndex) HorizontalDivider(color = Hairline)
                    }
                }
            }
        }
    }
}

@Composable
fun AddLessonScreen(
    courses: List<Course>,
    onAddLesson: (
        courseId: Int,
        moduleNumber: String,
        title: String,
        lessonType: LessonType,
        durationMinutes: String,
        mediaUrl: String,
        arabicExcerpt: String,
        transliteration: String,
        translation: String,
        summary: String,
        keyPoints: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var selectedCourse by remember(courses) { mutableStateOf(courses.firstOrNull()) }
    var moduleNumber by remember { mutableStateOf("5") }
    var title by remember { mutableStateOf("") }
    var lessonType by remember { mutableStateOf(LessonType.READING) }
    var durationMinutes by remember { mutableStateOf("25") }
    var mediaUrl by remember { mutableStateOf("") }
    var arabicExcerpt by remember { mutableStateOf("") }
    var transliteration by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var keyPoints by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Add Lesson",
                subtitle = "Publish a new reading, audio recitation, or video lesson to any active course syllabus."
            )
        }
        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LabeledDropdown(
                        label = "Course",
                        options = courses,
                        selectedOption = selectedCourse,
                        optionLabel = { it.title },
                        onSelect = { selectedCourse = it }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabeledTextField(
                            label = "Module #",
                            value = moduleNumber,
                            onValueChange = { moduleNumber = it.filter { ch -> ch.isDigit() } },
                            placeholder = "5",
                            isMono = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.45f)
                        )
                        LabeledTextField(
                            label = "Duration (min)",
                            value = durationMinutes,
                            onValueChange = { durationMinutes = it.filter { ch -> ch.isDigit() } },
                            placeholder = "25",
                            isMono = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.55f)
                        )
                    }
                    LabeledTextField(
                        label = "Lesson Title",
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "e.g. Rules of Meem Sakinah (Ikhfa Shafawi)",
                        testTag = "add_lesson_title_input"
                    )
                    LabeledDropdown(
                        label = "Format",
                        options = LessonType.entries,
                        selectedOption = lessonType,
                        optionLabel = {
                            when (it) {
                                LessonType.READING -> "Reading & Notes"
                                LessonType.AUDIO -> "Audio Recitation / Lecture"
                                LessonType.VIDEO -> "Video Demonstration"
                            }
                        },
                        onSelect = { lessonType = it }
                    )
                    if (lessonType == LessonType.AUDIO || lessonType == LessonType.VIDEO) {
                        LabeledTextField(
                            label = "Media URL",
                            optionalHint = "(https:// link, optional)",
                            value = mediaUrl,
                            onValueChange = { mediaUrl = it },
                            placeholder = "https://example.org/lesson.mp3",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                        )
                    }
                    LabeledTextField(
                        label = "Study Summary",
                        value = summary,
                        onValueChange = { summary = it },
                        placeholder = "Summarize the lesson concept clearly for students...",
                        singleLine = false,
                        minLines = 3,
                        testTag = "add_lesson_summary_input"
                    )
                    HorizontalDivider(color = Hairline)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        LabeledTextField(
                            label = "Arabic Excerpt",
                            optionalHint = "(Optional)",
                            value = arabicExcerpt,
                            onValueChange = { arabicExcerpt = it },
                            placeholder = "إِنَّا أَنزَلْنَاهُ",
                            isRtlArabic = true
                        )
                    }
                    LabeledTextField(
                        label = "Transliteration",
                        value = transliteration,
                        onValueChange = { transliteration = it },
                        placeholder = "Inna anzalnahu"
                    )
                    LabeledTextField(
                        label = "English Translation",
                        value = translation,
                        onValueChange = { translation = it },
                        placeholder = "Indeed, We sent it down."
                    )
                    LabeledTextField(
                        label = "Key Takeaways",
                        optionalHint = "(one per line)",
                        value = keyPoints,
                        onValueChange = { keyPoints = it },
                        placeholder = "First takeaway\nSecond takeaway\nThird takeaway",
                        singleLine = false,
                        minLines = 3
                    )
                    EmeraldPrimaryButton(
                        text = "Publish Lesson",
                        onClick = {
                            val course = selectedCourse ?: return@EmeraldPrimaryButton
                            onAddLesson(
                                course.id,
                                moduleNumber,
                                title,
                                lessonType,
                                durationMinutes,
                                mediaUrl,
                                arabicExcerpt,
                                transliteration,
                                translation,
                                summary,
                                keyPoints
                            ) {
                                title = ""
                                mediaUrl = ""
                                arabicExcerpt = ""
                                transliteration = ""
                                translation = ""
                                summary = ""
                                keyPoints = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "publish_lesson_button"
                    )
                }
            }
        }
    }
}

@Composable
fun AdminUsersScreen(
    users: List<UserProfile>,
    onCreateUser: (
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: Role,
        onSuccess: () -> Unit
    ) -> Unit,
    onRemoveUser: (Int) -> Unit
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(Role.TEACHER) }
    var confirmRemoveUser by remember { mutableStateOf<UserProfile?>(null) }

    confirmRemoveUser?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmRemoveUser = null },
            title = { Text("Remove Account") },
            text = { Text("Remove ${target.fullName} (${target.role.label}) and all of their enrollments, attendance, payments, and feedback?") },
            confirmButton = {
                TextButton(onClick = {
                    onRemoveUser(target.id)
                    confirmRemoveUser = null
                }) {
                    Text("Remove", color = ErrorAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemoveUser = null }) {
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
                title = "Accounts",
                subtitle = "View registered students and add teacher or administrator accounts."
            )
        }
        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonAdd,
                            contentDescription = null,
                            tint = com.twahirah.center.ui.theme.EmeraldBrand,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Add Staff or Student Account",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                    }
                    LabeledTextField(
                        label = "Full Name",
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = "Full name"
                    )
                    LabeledTextField(
                        label = "Phone Number",
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = "+256...",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    LabeledTextField(
                        label = "Email",
                        optionalHint = "(Optional)",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "user@example.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabeledDropdown(
                            label = "Role",
                            options = listOf(Role.TEACHER, Role.STUDENT, Role.ADMIN),
                            selectedOption = role,
                            optionLabel = { it.label },
                            onSelect = { role = it },
                            modifier = Modifier.weight(0.9f)
                        )
                        LabeledTextField(
                            label = "Temp Password",
                            value = password,
                            onValueChange = { password = it },
                            placeholder = "Min 6 chars",
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                    EmeraldPrimaryButton(
                        text = "Create Account",
                        onClick = {
                            onCreateUser(fullName, phone, email, password, role) {
                                fullName = ""
                                phone = ""
                                email = ""
                                password = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "create_user_button"
                    )
                }
            }
        }
        item {
            PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Directory",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = Hairline)
                if (users.isEmpty()) {
                    Text(
                        text = "No accounts registered yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                } else {
                    users.forEachIndexed { idx, u ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = u.fullName, style = MaterialTheme.typography.titleSmall, color = Ink)
                                Text(
                                    text = "${u.phoneNumber} · ${u.role.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                Text(
                                    text = "${u.studentCode} · ${u.enrollmentCount} enrolled",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontSize = 11.sp,
                                    color = InkMuted
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ExternalLinks.normalizeForWhatsApp(u.phoneNumber).length >= 9) {
                                    IconButton(
                                        onClick = {
                                            ExternalLinks.openWhatsAppChat(
                                                context,
                                                u.phoneNumber,
                                                "Assalamu Alaikum ${u.fullName}, message from Twahirah Islamic Center."
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Chat,
                                            contentDescription = "Message on WhatsApp",
                                            tint = com.twahirah.center.ui.theme.EmeraldBrand,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (u.role != Role.ADMIN) {
                                    IconButton(
                                        onClick = { confirmRemoveUser = u },
                                        modifier = Modifier.testTag("remove_user_${u.id}_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Remove account",
                                            tint = ErrorAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (idx < users.lastIndex) HorizontalDivider(color = Hairline)
                    }
                }
            }
        }
    }
}
