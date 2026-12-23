package com.twahirah.center.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.Course
import com.twahirah.center.model.EnrollmentItem
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.ui.components.CourseThumbnail
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.InputBorder
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.Formatters

private val COURSE_CATEGORIES = listOf(
    "All",
    "Zoom Programme",
    "WhatsApp Programme"
)

@Composable
fun CoursesScreen(
    courses: List<Course>,
    enrollments: List<EnrollmentItem>,
    onEnroll: (Int) -> Unit,
    onOpenClassroom: (Int) -> Unit,
    onGoToPayments: (Int) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }

    val enrollmentMap = remember(enrollments) { enrollments.associateBy { it.courseId } }
    val filtered = remember(courses, selectedCategory, query) {
        val q = query.trim().lowercase()
        courses.filter { c ->
            val catMatch = selectedCategory == "All" || c.category == selectedCategory
            val textMatch = q.isEmpty() ||
                c.title.lowercase().contains(q) ||
                c.instructorName.lowercase().contains(q) ||
                c.description.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Course Catalog",
                subtitle = "Zoom programmes (UGX 70,000/mo) and WhatsApp programmes (UGX 40,000/mo). Certificate awarded upon completion."
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search courses or teachers...", color = InkMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search courses",
                        tint = InkMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldBrand,
                    unfocusedBorderColor = InputBorder,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_search_input")
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(COURSE_CATEGORIES) { cat ->
                    val active = cat == selectedCategory
                    FilterChip(
                        selected = active,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldWash,
                            selectedLabelColor = EmeraldBrand,
                            containerColor = SurfaceWhite,
                            labelColor = InkMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = active,
                            borderColor = Hairline,
                            selectedBorderColor = EmeraldBorder
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyPlaceholder(
                    message = "No courses match your current search or category filter.",
                    action = {
                        TextButton(onClick = {
                            selectedCategory = "All"
                            query = ""
                        }) {
                            Text("Reset filters", color = EmeraldBrand)
                        }
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { course ->
                val enr = enrollmentMap[course.id]
                PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    CourseThumbnail(
                        imageKey = course.imageKey,
                        contentDescription = course.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${course.category} · ${course.level} · ${course.lessonCount} lessons · ${course.durationWeeks} weeks",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        Text(
                            text = course.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Ink
                        )
                        Text(
                            text = course.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                        Text(
                            text = "${course.instructorName} · ${course.scheduleLabel}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Ink
                        )
                        if (course.id == 8) {
                            Text(
                                text = "Swalah frequency options: 2 days/wk UGX 70,000 · 3 days/wk UGX 100,000 · 5 days/wk UGX 150,000",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldBrand
                            )
                        }
                        HorizontalDivider(color = Hairline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Formatters.formatUgxMonthly(course.feeUgx),
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = EmeraldBrand
                            )
                            Spacer(Modifier.size(8.dp))
                            when {
                                enr == null -> {
                                    EmeraldPrimaryButton(
                                        text = "Enroll Now",
                                        onClick = { onEnroll(course.id) },
                                        testTag = "enroll_course_${course.id}_button"
                                    )
                                }
                                enr.status == EnrollmentStatus.PENDING_PAYMENT -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SubtleSecondaryButton(
                                            text = "Preview",
                                            onClick = { onOpenClassroom(course.id) }
                                        )
                                        EmeraldPrimaryButton(
                                            text = "Pay MoMo",
                                            onClick = { onGoToPayments(course.id) }
                                        )
                                    }
                                }
                                else -> {
                                    EmeraldPrimaryButton(
                                        text = "Classroom",
                                        onClick = { onOpenClassroom(course.id) },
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
                }
            }
        }

        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Registration & Official Contacts",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Text(
                        text = "• One-time compulsory registration fee upon enrolment (confirm exact amount with administration).",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Text(
                        text = "• Students may enrol in multiple courses. Fees are paid monthly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Text(
                        text = "• Certificate awarded upon successful completion.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    HorizontalDivider(color = Hairline, modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "WhatsApp: +256 773 194482 · Tel: +256 708 384604",
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 11.sp,
                        color = Ink
                    )
                    Text(
                        text = "twahirahislamiccenter.com · Plot 716, Gayaza–Kijabijjo, Wakiso District",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }
    }
}
