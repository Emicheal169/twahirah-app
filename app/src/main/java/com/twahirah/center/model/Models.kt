package com.twahirah.center.model

enum class Role(val wire: String, val label: String) {
    STUDENT("student", "Student"),
    TEACHER("teacher", "Teacher"),
    ADMIN("admin", "Admin");

    companion object {
        fun fromWire(raw: String): Role = entries.firstOrNull { it.wire == raw } ?: STUDENT
    }
}

enum class AttendanceStatus(val wire: String, val label: String) {
    PRESENT("present", "Present"),
    LATE("late", "Late"),
    EXCUSED("excused", "Excused"),
    ABSENT("absent", "Absent");

    companion object {
        fun fromWire(raw: String): AttendanceStatus =
            entries.firstOrNull { it.wire == raw } ?: PRESENT
    }
}

enum class PaymentStatus(val wire: String, val label: String) {
    PENDING("pending", "Pending Review"),
    VERIFIED("verified", "Verified"),
    REJECTED("rejected", "Rejected");

    companion object {
        fun fromWire(raw: String): PaymentStatus =
            entries.firstOrNull { it.wire == raw } ?: PENDING
    }
}

enum class LessonType(val wire: String, val label: String) {
    READING("reading", "Reading"),
    AUDIO("audio", "Audio"),
    VIDEO("video", "Video");

    companion object {
        fun fromWire(raw: String): LessonType =
            entries.firstOrNull { it.wire == raw } ?: READING
    }
}

enum class EnrollmentStatus(val wire: String) {
    ACTIVE("active"),
    PENDING_PAYMENT("pending_payment");

    companion object {
        fun fromWire(raw: String): EnrollmentStatus =
            entries.firstOrNull { it.wire == raw } ?: PENDING_PAYMENT
    }
}

enum class LivePlatform(val wire: String, val label: String) {
    IN_APP_LIVE("in_app_live", "In-App Live"),
    ZOOM("zoom", "Zoom Live"),
    WHATSAPP("whatsapp", "In-App Study Chat");

    companion object {
        fun fromWire(raw: String): LivePlatform =
            entries.firstOrNull { it.wire == raw } ?: IN_APP_LIVE
    }
}

enum class NavRoute(val title: String) {
    DASHBOARD("Dashboard"),
    COURSES("All Courses"),
    LIVE_CLASSES("Live Study"),
    STUDY_ROOM("Study Room"),
    CLASSROOM("Classroom"),
    ATTENDANCE("Attendance"),
    PAYMENTS("Mobile Money"),
    FEEDBACK("Teacher Feedback"),
    ISLAMIC_TOOLS("Islamic Tools"),
    PRAYER_TIMES("Prayer Times"),
    QURAN("Holy Quran"),
    QIBLA("Qibla Finder"),
    ISLAMIC_CALENDAR("Islamic Calendar"),
    DUAS("Daily Duas"),
    ADMIN_ENROLLMENTS("Enrollments"),
    ADMIN_PAYMENTS("Verify MoMo"),
    ADMIN_ADD_LESSON("Add Lesson"),
    ADMIN_USERS("Accounts")
}

data class UserProfile(
    val id: Int,
    val fullName: String,
    val phoneNumber: String,
    val email: String?,
    val role: Role,
    val studentCode: String,
    val createdAt: String,
    val enrollmentCount: Int = 0
)

data class StoredUser(
    val id: Int,
    val fullName: String,
    val phoneNumber: String,
    val email: String?,
    val passwordHash: String,
    val role: Role,
    val studentCode: String,
    val createdAt: String
) {
    fun toProfile(enrollmentCount: Int = 0) = UserProfile(
        id = id,
        fullName = fullName,
        phoneNumber = phoneNumber,
        email = email,
        role = role,
        studentCode = studentCode,
        createdAt = createdAt,
        enrollmentCount = enrollmentCount
    )
}

data class CourseRecord(
    val id: Int,
    val title: String,
    val category: String,
    val level: String,
    val instructorName: String,
    val feeUgx: Int,
    val durationWeeks: Int,
    val scheduleLabel: String,
    val description: String,
    val imageKey: String,
    val featured: Boolean
)

data class Course(
    val id: Int,
    val title: String,
    val category: String,
    val level: String,
    val instructorName: String,
    val feeUgx: Int,
    val durationWeeks: Int,
    val scheduleLabel: String,
    val description: String,
    val imageKey: String,
    val featured: Boolean,
    val lessonCount: Int,
    val enrolledCount: Int
)

data class LessonRecord(
    val id: Int,
    val courseId: Int,
    val moduleNumber: Int,
    val title: String,
    val lessonType: LessonType,
    val durationMinutes: Int,
    val mediaUrl: String?,
    val arabicExcerpt: String?,
    val transliteration: String?,
    val englishTranslation: String?,
    val summary: String,
    val keyPoints: List<String>,
    val createdByName: String,
    val createdAt: String
)

data class Lesson(
    val id: Int,
    val courseId: Int,
    val moduleNumber: Int,
    val title: String,
    val lessonType: LessonType,
    val durationMinutes: Int,
    val mediaUrl: String?,
    val arabicExcerpt: String?,
    val transliteration: String?,
    val englishTranslation: String?,
    val summary: String,
    val keyPoints: List<String>,
    val createdByName: String,
    val createdAt: String,
    val unlocked: Boolean,
    val completed: Boolean
)

data class EnrollmentRecord(
    val id: Int,
    val userId: Int,
    val courseId: Int,
    val status: EnrollmentStatus,
    val enrolledAt: String,
    val completedLessonIds: List<Int>
)

data class EnrollmentItem(
    val id: Int,
    val courseId: Int,
    val status: EnrollmentStatus,
    val enrolledAt: String,
    val title: String,
    val category: String,
    val level: String,
    val instructorName: String,
    val feeUgx: Int,
    val scheduleLabel: String,
    val imageKey: String,
    val lessonCount: Int,
    val completedCount: Int,
    val progressPct: Int,
    val nextLessonTitle: String?
)

data class AttendanceRecord(
    val id: Int,
    val enrollmentId: Int,
    val sessionDate: String,
    val status: AttendanceStatus,
    val remarks: String?,
    val markedBy: Int,
    val updatedAt: String
)

data class AttendanceEntry(
    val id: Int,
    val enrollmentId: Int,
    val sessionDate: String,
    val status: AttendanceStatus,
    val remarks: String?,
    val courseId: Int?,
    val courseTitle: String,
    val studentName: String? = null,
    val studentCode: String? = null
)

data class AttendanceSummary(
    val present: Int = 0,
    val late: Int = 0,
    val excused: Int = 0,
    val absent: Int = 0,
    val total: Int = 0
)

data class RosterItem(
    val enrollmentId: Int,
    val studentId: Int,
    val studentName: String,
    val studentCode: String,
    val courseId: Int,
    val courseTitle: String,
    val enrollmentStatus: EnrollmentStatus
)

data class PaymentRecord(
    val id: Int,
    val userId: Int,
    val courseId: Int,
    val provider: String,
    val senderPhone: String,
    val amountUgx: Int,
    val transactionRef: String,
    val paymentDate: String,
    val note: String?,
    val status: PaymentStatus,
    val receiptNumber: String?,
    val verifiedBy: Int?,
    val verifiedAt: String?,
    val adminNote: String?,
    val createdAt: String
)

data class PaymentEntry(
    val id: Int,
    val userId: Int,
    val courseId: Int,
    val courseTitle: String,
    val studentName: String,
    val studentCode: String,
    val provider: String,
    val senderPhone: String,
    val amountUgx: Int,
    val transactionRef: String,
    val paymentDate: String,
    val note: String?,
    val status: PaymentStatus,
    val receiptNumber: String?,
    val verifiedAt: String?,
    val adminNote: String?,
    val createdAt: String
)

data class AnnouncementRecord(
    val id: Int,
    val title: String,
    val body: String,
    val category: String,
    val createdBy: Int,
    val authorName: String,
    val createdAt: String
)

data class FeedbackRecord(
    val id: Int,
    val userId: Int,
    val courseId: Int?,
    val subject: String,
    val message: String,
    val reply: String?,
    val repliedByName: String?,
    val repliedAt: String?,
    val createdAt: String
)

data class FeedbackItem(
    val id: Int,
    val userId: Int,
    val courseId: Int?,
    val courseTitle: String,
    val studentName: String,
    val studentCode: String,
    val subject: String,
    val message: String,
    val reply: String?,
    val repliedByName: String?,
    val repliedAt: String?,
    val createdAt: String
)

data class SetupStatus(
    val adminSetupRequired: Boolean,
    val envAdminConfigured: Boolean,
    val hasAdmin: Boolean
)

data class CurriculumPayload(
    val course: CourseRecord,
    val enrollmentId: Int?,
    val enrollmentStatus: EnrollmentStatus?,
    val hasFullAccess: Boolean,
    val lessons: List<Lesson>
)

data class LiveSessionRecord(
    val id: Int,
    val courseId: Int,
    val title: String,
    val platform: LivePlatform,
    val teacherName: String,
    val scheduleLabel: String,
    val meetingUrl: String,
    val notes: String?,
    val createdBy: Int,
    val createdAt: String
)

data class LiveSessionItem(
    val id: Int,
    val courseId: Int,
    val courseTitle: String,
    val title: String,
    val platform: LivePlatform,
    val teacherName: String,
    val scheduleLabel: String,
    val meetingUrl: String,
    val notes: String?,
    val hasAccess: Boolean,
    val createdAt: String
)

data class AdminEnrollmentItem(
    val enrollmentId: Int,
    val studentId: Int,
    val studentName: String,
    val studentCode: String,
    val studentPhone: String,
    val studentEmail: String?,
    val courseId: Int,
    val courseTitle: String,
    val courseCategory: String,
    val status: EnrollmentStatus,
    val completedLessons: Int,
    val totalLessons: Int,
    val progressPct: Int,
    val attendanceCount: Int,
    val hasVerifiedPayment: Boolean,
    val hasPendingPayment: Boolean,
    val enrolledAt: String
)

data class TeacherActivityItem(
    val teacherId: Int,
    val fullName: String,
    val studentCode: String,
    val phoneNumber: String,
    val email: String?,
    val lessonsAdded: Int,
    val attendanceMarked: Int,
    val feedbackReplies: Int,
    val liveSessionsCount: Int
)

data class StudyMessageRecord(
    val id: Int,
    val sessionId: Int,
    val courseId: Int,
    val senderId: Int,
    val senderName: String,
    val senderRole: Role,
    val body: String,
    val mediaUrl: String?,
    val createdAt: String,
    val voiceNotePath: String? = null,
    val voiceNoteDurationSec: Int? = null
)
