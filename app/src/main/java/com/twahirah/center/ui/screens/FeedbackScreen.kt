package com.twahirah.center.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.twahirah.center.model.Course
import com.twahirah.center.model.FeedbackItem
import com.twahirah.center.model.Role
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.LabeledDropdown
import com.twahirah.center.ui.components.LabeledTextField
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkBody
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.util.Formatters

@Composable
fun FeedbackScreen(
    user: UserProfile,
    courses: List<Course>,
    items: List<FeedbackItem>,
    onSubmitFeedback: (courseId: Int?, subject: String, message: String, onSuccess: () -> Unit) -> Unit,
    onReplyFeedback: (feedbackId: Int, reply: String, onSuccess: () -> Unit) -> Unit
) {
    val isStaff = user.role == Role.TEACHER || user.role == Role.ADMIN
    val courseChoices = remember(courses) { listOf<Course?>(null) + courses }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val replyDrafts = remember { mutableStateMapOf<Int, String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Teacher Feedback",
                subtitle = if (isStaff) {
                    "Review student questions and respond directly with guidance."
                } else {
                    "Send lesson questions, recitation notes, or portal feedback to your instructors."
                }
            )
        }

        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Send a Message", style = MaterialTheme.typography.titleMedium, color = Ink)
                    LabeledDropdown(
                        label = "Related Course",
                        options = courseChoices,
                        selectedOption = selectedCourse,
                        optionLabel = { it?.title ?: "General Portal Inquiry" },
                        onSelect = { selectedCourse = it }
                    )
                    LabeledTextField(
                        label = "Subject",
                        value = subject,
                        onValueChange = { subject = it },
                        placeholder = "e.g. Question on Idgham with Ghunnah",
                        testTag = "feedback_subject_input"
                    )
                    LabeledTextField(
                        label = "Message",
                        value = message,
                        onValueChange = { message = it },
                        placeholder = "Write your question or feedback clearly...",
                        singleLine = false,
                        minLines = 3,
                        testTag = "feedback_message_input"
                    )
                    EmeraldPrimaryButton(
                        text = "Submit Feedback",
                        onClick = {
                            onSubmitFeedback(selectedCourse?.id, subject, message) {
                                subject = ""
                                message = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "submit_feedback_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }

        item {
            Text(
                text = if (isStaff) "Student Inquiries" else "My Messages & Replies",
                style = MaterialTheme.typography.headlineSmall,
                color = Ink
            )
        }

        if (items.isEmpty()) {
            item {
                EmptyPlaceholder(
                    message = "No feedback threads yet.",
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Forum,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                )
            }
        } else {
            item {
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    items.forEachIndexed { idx, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "${item.courseTitle} · ${item.studentName} (${item.studentCode}) · ${Formatters.formatDate(item.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                Text(
                                    text = item.subject,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Ink
                                )
                                Text(
                                    text = item.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkBody
                                )
                            }

                            if (!item.reply.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldWash,
                                    border = BorderStroke(1.dp, EmeraldBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = buildString {
                                                append(item.repliedByName ?: "Teacher")
                                                if (!item.repliedAt.isNullOrBlank()) {
                                                    append(" · ${Formatters.formatDate(item.repliedAt)}")
                                                }
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldBrand
                                        )
                                        Text(
                                            text = item.reply,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Ink
                                        )
                                    }
                                }
                            } else if (isStaff) {
                                val draft = replyDrafts[item.id] ?: ""
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    LabeledTextField(
                                        label = "Reply",
                                        value = draft,
                                        onValueChange = { replyDrafts[item.id] = it },
                                        placeholder = "Write a helpful reply...",
                                        modifier = Modifier.weight(1f)
                                    )
                                    EmeraldPrimaryButton(
                                        text = "Reply",
                                        onClick = {
                                            onReplyFeedback(item.id, draft) {
                                                replyDrafts.remove(item.id)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        if (idx < items.lastIndex) HorizontalDivider(color = Hairline)
                    }
                }
            }
        }
    }
}
