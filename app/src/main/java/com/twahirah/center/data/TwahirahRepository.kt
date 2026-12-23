package com.twahirah.center.data

import android.content.Context
import com.twahirah.center.BuildConfig
import com.twahirah.center.model.AnnouncementRecord
import com.twahirah.center.model.AttendanceEntry
import com.twahirah.center.model.AttendanceRecord
import com.twahirah.center.model.AttendanceStatus
import com.twahirah.center.model.AttendanceSummary
import com.twahirah.center.model.Course
import com.twahirah.center.model.CourseRecord
import com.twahirah.center.model.CurriculumPayload
import com.twahirah.center.model.EnrollmentItem
import com.twahirah.center.model.EnrollmentRecord
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.model.FeedbackItem
import com.twahirah.center.model.FeedbackRecord
import com.twahirah.center.model.Lesson
import com.twahirah.center.model.LessonRecord
import com.twahirah.center.model.LessonType
import com.twahirah.center.model.AdminEnrollmentItem
import com.twahirah.center.model.LivePlatform
import com.twahirah.center.model.LiveSessionItem
import com.twahirah.center.model.LiveSessionRecord
import com.twahirah.center.model.PaymentEntry
import com.twahirah.center.model.PaymentRecord
import com.twahirah.center.model.PaymentStatus
import com.twahirah.center.model.Role
import com.twahirah.center.model.TeacherActivityItem
import com.twahirah.center.model.RosterItem
import com.twahirah.center.model.SetupStatus
import com.twahirah.center.model.StoredUser
import com.twahirah.center.model.StudyMessageRecord
import com.twahirah.center.model.UserProfile
import com.twahirah.center.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.Locale

class TwahirahRepository(context: Context) {
    private val storeFile = File(context.filesDir, "twahirah_store.json")
    private val voiceNotesDir = File(context.filesDir, "voice_notes").apply { mkdirs() }
    private val mutex = Mutex()
    private val coreAdminEmails: Set<String> = setOf(
        "emicheal169@gmail.com",
        "nanziritwahirah@gmail.com"
    )
    private val envAdminEmails: Set<String> = BuildConfig.ADMIN_EMAIL
        .split(",", ";", " ", "\n")
        .map { it.trim().lowercase(Locale.US) }
        .filter { it.isNotEmpty() && it.contains("@") && it.contains(".") }
        .toSet() + coreAdminEmails
    private val envAdminPasscode: String = BuildConfig.ADMIN_PASSCODE.trim()

    private var state: DbState? = null

    private data class NextIds(
        var users: Int = 1,
        var courses: Int = 15,
        var lessons: Int = 20,
        var enrollments: Int = 1,
        var attendance: Int = 1,
        var payments: Int = 1,
        var announcements: Int = 4,
        var feedback: Int = 1,
        var liveSessions: Int = 4,
        var studyMessages: Int = 3
    )

    private data class DbState(
        var catalogVersion: Int = SeedData.CATALOG_VERSION,
        val nextIds: NextIds,
        val users: MutableList<StoredUser>,
        val courses: MutableList<CourseRecord>,
        val lessons: MutableList<LessonRecord>,
        val enrollments: MutableList<EnrollmentRecord>,
        val attendance: MutableList<AttendanceRecord>,
        val payments: MutableList<PaymentRecord>,
        val announcements: MutableList<AnnouncementRecord>,
        val feedback: MutableList<FeedbackRecord>,
        val liveSessions: MutableList<LiveSessionRecord>,
        val studyMessages: MutableList<StudyMessageRecord>
    )

    private fun ensureLoaded(): DbState {
        state?.let { return it }
        val loaded = try {
            if (storeFile.exists()) {
                parseState(storeFile.readText(Charsets.UTF_8))
            } else null
        } catch (_: Exception) {
            null
        }
        val ready = loaded?.let { migrateCatalogIfNeeded(it) } ?: createSeedState().also { persist(it) }
        state = ready
        return ready
    }

    private fun migrateCatalogIfNeeded(db: DbState): DbState {
        if (db.catalogVersion < SeedData.CATALOG_VERSION || db.courses.size < 14) {
            val freshCourses = SeedData.courses()
            val freshLessons = SeedData.lessons()
            val freshAnnouncements = SeedData.announcements()
            db.courses.clear()
            db.courses.addAll(freshCourses)
            val existingCustomLessons = db.lessons.filter { l -> freshLessons.none { it.id == l.id } && l.id > 19 }
            db.lessons.clear()
            db.lessons.addAll(freshLessons)
            db.lessons.addAll(existingCustomLessons)
            if (db.announcements.size <= 3) {
                db.announcements.clear()
                db.announcements.addAll(freshAnnouncements)
            }
            db.nextIds.courses = maxOf(db.nextIds.courses, freshCourses.size + 1)
            db.nextIds.lessons = maxOf(db.nextIds.lessons, (db.lessons.maxOfOrNull { it.id } ?: 19) + 1)
            db.catalogVersion = SeedData.CATALOG_VERSION
            persist(db)
        }
        val hasLegacyWhatsAppDesk = db.liveSessions.isEmpty() ||
            db.liveSessions.all { it.meetingUrl.contains("wa.me/256773194482") }
        if (hasLegacyWhatsAppDesk) {
            db.liveSessions.clear()
            db.liveSessions.addAll(SeedData.liveSessions())
            db.nextIds.liveSessions = maxOf(db.nextIds.liveSessions, 4)
            persist(db)
        }
        if (db.studyMessages.isEmpty()) {
            db.studyMessages.addAll(SeedData.studyMessages())
            db.nextIds.studyMessages = maxOf(db.nextIds.studyMessages, 3)
            persist(db)
        }
        return db
    }

    private fun createSeedState(): DbState = DbState(
        nextIds = NextIds(),
        users = mutableListOf(),
        courses = SeedData.courses().toMutableList(),
        lessons = SeedData.lessons().toMutableList(),
        enrollments = mutableListOf(),
        attendance = mutableListOf(),
        payments = mutableListOf(),
        announcements = SeedData.announcements().toMutableList(),
        feedback = mutableListOf(),
        liveSessions = SeedData.liveSessions().toMutableList(),
        studyMessages = SeedData.studyMessages().toMutableList()
    )

    private fun persist(db: DbState) {
        val json = serializeState(db)
        val tmpFile = File(storeFile.parentFile, "twahirah_store.tmp")
        tmpFile.writeText(json, Charsets.UTF_8)
        if (!tmpFile.renameTo(storeFile)) {
            storeFile.writeText(json, Charsets.UTF_8)
            tmpFile.delete()
        }
    }

    private fun generateStudentCode(id: Int, role: Role): String {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val prefix = when (role) {
            Role.ADMIN -> "ADM"
            Role.TEACHER -> "TCH"
            Role.STUDENT -> "TWH"
        }
        return "$prefix-$year-${id.toString().padStart(4, '0')}"
    }

    private fun hasClaimedAdmin(db: DbState): Boolean = db.users.any { it.role == Role.ADMIN }

    suspend fun getSetupStatus(): SetupStatus = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val hasAdmin = hasClaimedAdmin(db)
            SetupStatus(
                adminSetupRequired = envAdminPasscode.isEmpty() && !hasAdmin,
                envAdminConfigured = envAdminPasscode.isNotEmpty(),
                hasAdmin = hasAdmin || envAdminPasscode.isNotEmpty()
            )
        }
    }

    suspend fun getCourses(): List<Course> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            db.courses.map { c ->
                Course(
                    id = c.id,
                    title = c.title,
                    category = c.category,
                    level = c.level,
                    instructorName = c.instructorName,
                    feeUgx = c.feeUgx,
                    durationWeeks = c.durationWeeks,
                    scheduleLabel = c.scheduleLabel,
                    description = c.description,
                    imageKey = c.imageKey,
                    featured = c.featured,
                    lessonCount = db.lessons.count { it.courseId == c.id },
                    enrolledCount = db.enrollments.count { it.courseId == c.id }
                )
            }
        }
    }

    suspend fun claimAdmin(
        fullName: String,
        phoneRaw: String,
        emailRaw: String?,
        password: String
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            if (envAdminPasscode.isNotEmpty()) {
                return@withLock Result.failure(IllegalStateException("Admin passcode is managed via app environment configuration."))
            }
            if (hasClaimedAdmin(db)) {
                return@withLock Result.failure(IllegalStateException("An administrator account has already been set up."))
            }
            val name = fullName.trim()
            val phone = Formatters.normalizePhone(phoneRaw)
            val email = emailRaw?.trim()?.lowercase(Locale.US)?.ifBlank { null }
            if (name.length < 3) {
                return@withLock Result.failure(IllegalArgumentException("Enter administrator full name (at least 3 characters)."))
            }
            if (phone.length < 9) {
                return@withLock Result.failure(IllegalArgumentException("Enter a valid phone number."))
            }
            if (password.length < 8) {
                return@withLock Result.failure(IllegalArgumentException("Administrator password must be at least 8 characters."))
            }
            if (email != null && !Formatters.isValidEmail(email)) {
                return@withLock Result.failure(IllegalArgumentException("Enter a valid email address."))
            }
            val conflict = db.users.any {
                (phone.isNotEmpty() && Formatters.normalizePhone(it.phoneNumber) == phone) || (email != null && it.email == email)
            }
            if (conflict) {
                return@withLock Result.failure(IllegalStateException("That phone number or email is already registered."))
            }

            val id = db.nextIds.users++
            val user = StoredUser(
                id = id,
                fullName = name,
                phoneNumber = phone,
                email = email,
                passwordHash = PasswordHasher.hash(password),
                role = Role.ADMIN,
                studentCode = generateStudentCode(id, Role.ADMIN),
                createdAt = Formatters.nowIso()
            )
            db.users.add(user)
            persist(db)
            Result.success(user.toProfile())
        }
    }

    suspend fun registerStudent(
        fullName: String,
        phoneRaw: String,
        emailRaw: String?,
        password: String
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val name = fullName.trim()
            val phone = Formatters.normalizePhone(phoneRaw)
            val email = emailRaw?.trim()?.lowercase(Locale.US)?.ifBlank { null }
            if (name.length < 3) {
                return@withLock Result.failure(IllegalArgumentException("Full name must be at least 3 characters."))
            }
            if (phone.length < 9) {
                return@withLock Result.failure(IllegalArgumentException("Enter a valid Mobile Money / phone number."))
            }
            if (password.length < 6) {
                return@withLock Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
            }
            if (email != null && !Formatters.isValidEmail(email)) {
                return@withLock Result.failure(IllegalArgumentException("Enter a valid email address."))
            }
            val existing = db.users.any {
                (phone.isNotEmpty() && Formatters.normalizePhone(it.phoneNumber) == phone) || (email != null && it.email == email)
            }
            if (existing) {
                return@withLock Result.failure(IllegalStateException("An account with this phone number or email already exists."))
            }

            val id = db.nextIds.users++
            val user = StoredUser(
                id = id,
                fullName = name,
                phoneNumber = phone,
                email = email,
                passwordHash = PasswordHasher.hash(password),
                role = Role.STUDENT,
                studentCode = generateStudentCode(id, Role.STUDENT),
                createdAt = Formatters.nowIso()
            )
            db.users.add(user)

            // Pre-enroll new students in Tajweed (preview Lesson 1 unlocked)
            db.enrollments.add(
                EnrollmentRecord(
                    id = db.nextIds.enrollments++,
                    userId = user.id,
                    courseId = 3,
                    status = EnrollmentStatus.PENDING_PAYMENT,
                    enrolledAt = Formatters.nowIso(),
                    completedLessonIds = emptyList()
                )
            )
            persist(db)
            Result.success(user.toProfile(enrollmentCount = 1))
        }
    }

    private fun recordStudentDailyCheckIn(db: DbState, user: StoredUser) {
        if (user.role != Role.STUDENT) return
        val enrollment = db.enrollments.firstOrNull { it.userId == user.id } ?: return
        val today = Formatters.todayIsoDate()
        val alreadyLogged = db.attendance.any {
            it.enrollmentId == enrollment.id &&
                it.sessionDate == today &&
                it.remarks == "Signed in via portal"
        }
        if (!alreadyLogged) {
            db.attendance.add(
                AttendanceRecord(
                    id = db.nextIds.attendance++,
                    enrollmentId = enrollment.id,
                    sessionDate = today,
                    status = AttendanceStatus.PRESENT,
                    remarks = "Signed in via portal",
                    markedBy = user.id,
                    updatedAt = Formatters.nowIso()
                )
            )
            persist(db)
        }
    }

    suspend fun login(
        identifierRaw: String,
        password: String,
        expectedRole: Role? = null
    ): Result<UserProfile> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val db = ensureLoaded()
                val identifier = identifierRaw.trim()
                if (identifier.isEmpty() || password.isEmpty()) {
                    return@withLock Result.failure(IllegalArgumentException("Enter your phone number or email and password."))
                }

                val lowered = identifier.lowercase(Locale.US)
                val isEnvAdminLogin = lowered == "admin" ||
                    lowered == "admin@twahirah.org" ||
                    lowered in envAdminEmails
                if (envAdminPasscode.isNotEmpty() && isEnvAdminLogin) {
                    return@withLock if (PasswordHasher.constantTimeEquals(password, envAdminPasscode)) {
                        Result.success(
                            UserProfile(
                                id = 0,
                                fullName = "Center Administrator",
                                phoneNumber = "Admin Passcode",
                                email = if (lowered in envAdminEmails) lowered else envAdminEmails.firstOrNull() ?: "admin@twahirah.org",
                                role = Role.ADMIN,
                                studentCode = "ADM-SYS",
                                createdAt = Formatters.nowIso()
                            )
                        )
                    } else {
                        Result.failure(IllegalArgumentException("Invalid credentials."))
                    }
                }

                val normalizedPhone = Formatters.normalizePhone(identifier)
                val user = db.users.firstOrNull {
                    (normalizedPhone.isNotEmpty() && Formatters.normalizePhone(it.phoneNumber) == normalizedPhone) ||
                        (it.email != null && it.email.lowercase(Locale.US) == lowered)
                }
                if (user == null || !PasswordHasher.verify(password, user.passwordHash)) {
                    return@withLock Result.failure(IllegalArgumentException("Invalid phone/email or password."))
                }
                if (expectedRole == Role.ADMIN && user.role != Role.ADMIN) {
                    return@withLock Result.failure(
                        IllegalArgumentException("Admin access is restricted to authorized center administrators.")
                    )
                }
                if (expectedRole == Role.TEACHER && user.role == Role.STUDENT) {
                    return@withLock Result.failure(
                        IllegalArgumentException("This account is registered as a Student. Switch to Student to sign in, or ask an Admin to grant Teacher access.")
                    )
                }
                recordStudentDailyCheckIn(db, user)
                Result.success(user.toProfile())
            }
        }

    suspend fun signInWithGoogle(
        emailRaw: String,
        displayNameRaw: String?,
        expectedRole: Role? = null
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val email = emailRaw.trim().lowercase(Locale.US)
            if (email.isEmpty() || !Formatters.isValidEmail(email)) {
                return@withLock Result.failure(IllegalArgumentException("Google account did not provide a valid email address."))
            }
            if (email in envAdminEmails) {
                return@withLock Result.success(
                    UserProfile(
                        id = 0,
                        fullName = displayNameRaw?.trim()?.takeIf { it.length >= 2 } ?: "Center Administrator",
                        phoneNumber = "Admin Google Account",
                        email = email,
                        role = Role.ADMIN,
                        studentCode = "ADM-SYS",
                        createdAt = Formatters.nowIso()
                    )
                )
            }
            if (expectedRole == Role.ADMIN) {
                return@withLock Result.failure(
                    IllegalArgumentException("This Google account is not authorized as an Admin. Sign in with an authorized Admin email or switch to Student.")
                )
            }
            val existing = db.users.firstOrNull { it.email?.lowercase(Locale.US) == email }
            if (existing != null) {
                if (expectedRole == Role.TEACHER && existing.role == Role.STUDENT) {
                    return@withLock Result.failure(
                        IllegalArgumentException("This Google account is registered as a Student. Switch to Student to sign in, or ask an Admin for Teacher access.")
                    )
                }
                recordStudentDailyCheckIn(db, existing)
                val count = db.enrollments.count { it.userId == existing.id }
                return@withLock Result.success(existing.toProfile(enrollmentCount = count))
            }
            if (expectedRole == Role.TEACHER) {
                return@withLock Result.failure(
                    IllegalArgumentException("No Teacher account exists for this Google email yet. Ask an Admin to create your Teacher account first.")
                )
            }

            val fallbackName = email.substringBefore("@")
                .replace(Regex("[._-]+"), " ")
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase(Locale.US) } }
                .ifBlank { "Twahirah Student" }
            val name = displayNameRaw?.trim()?.takeIf { it.length >= 2 } ?: fallbackName

            val id = db.nextIds.users++
            val user = StoredUser(
                id = id,
                fullName = name,
                phoneNumber = "Google Account",
                email = email,
                passwordHash = "GOOGLE_AUTH_ONLY",
                role = Role.STUDENT,
                studentCode = generateStudentCode(id, Role.STUDENT),
                createdAt = Formatters.nowIso()
            )
            db.users.add(user)

            // Pre-enroll new students in Tajweed (preview Lesson 1 unlocked)
            db.enrollments.add(
                EnrollmentRecord(
                    id = db.nextIds.enrollments++,
                    userId = user.id,
                    courseId = 3,
                    status = EnrollmentStatus.PENDING_PAYMENT,
                    enrolledAt = Formatters.nowIso(),
                    completedLessonIds = emptyList()
                )
            )
            recordStudentDailyCheckIn(db, user)
            persist(db)
            Result.success(user.toProfile(enrollmentCount = 1))
        }
    }

    suspend fun getMyEnrollments(user: UserProfile): List<EnrollmentItem> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val db = ensureLoaded()
                db.enrollments.filter { it.userId == user.id }.mapNotNull { e ->
                    val course = db.courses.firstOrNull { it.id == e.courseId } ?: return@mapNotNull null
                    val courseLessons = db.lessons
                        .filter { it.courseId == e.courseId }
                        .sortedWith(compareBy({ it.moduleNumber }, { it.id }))
                    val total = courseLessons.size
                    val completed = e.completedLessonIds.count { lid -> courseLessons.any { it.id == lid } }
                    val progressPct = if (total > 0) Math.round(completed * 100f / total) else 0
                    val nextLesson = courseLessons.firstOrNull { it.id !in e.completedLessonIds }
                        ?: courseLessons.firstOrNull()
                    EnrollmentItem(
                        id = e.id,
                        courseId = e.courseId,
                        status = e.status,
                        enrolledAt = e.enrolledAt,
                        title = course.title,
                        category = course.category,
                        level = course.level,
                        instructorName = course.instructorName,
                        feeUgx = course.feeUgx,
                        scheduleLabel = course.scheduleLabel,
                        imageKey = course.imageKey,
                        lessonCount = total,
                        completedCount = completed,
                        progressPct = progressPct,
                        nextLessonTitle = nextLesson?.title
                    )
                }
            }
        }

    suspend fun enrollInCourse(user: UserProfile, courseId: Int): Result<String> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val db = ensureLoaded()
                val course = db.courses.firstOrNull { it.id == courseId }
                    ?: return@withLock Result.failure(IllegalArgumentException("Course not found."))
                val existing = db.enrollments.firstOrNull { it.userId == user.id && it.courseId == courseId }
                if (existing != null) {
                    return@withLock Result.success("You are already enrolled in this course.")
                }
                val isFree = course.feeUgx == 0 || user.role != Role.STUDENT
                db.enrollments.add(
                    EnrollmentRecord(
                        id = db.nextIds.enrollments++,
                        userId = user.id,
                        courseId = courseId,
                        status = if (isFree) EnrollmentStatus.ACTIVE else EnrollmentStatus.PENDING_PAYMENT,
                        enrolledAt = Formatters.nowIso(),
                        completedLessonIds = emptyList()
                    )
                )
                persist(db)
                Result.success(
                    if (isFree) "Enrolled successfully. Your classroom is ready."
                    else "Enrollment created. Submit a Mobile Money payment to activate full access."
                )
            }
        }

    suspend fun getCurriculum(user: UserProfile, courseId: Int): Result<CurriculumPayload> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val db = ensureLoaded()
                val course = db.courses.firstOrNull { it.id == courseId }
                    ?: return@withLock Result.failure(IllegalArgumentException("Course not found."))
                val enrollment = db.enrollments.firstOrNull { it.userId == user.id && it.courseId == courseId }
                val isStaff = user.role == Role.ADMIN || user.role == Role.TEACHER
                val hasFullAccess = isStaff || course.feeUgx == 0 || enrollment?.status == EnrollmentStatus.ACTIVE

                val lessons = db.lessons
                    .filter { it.courseId == courseId }
                    .sortedWith(compareBy({ it.moduleNumber }, { it.id }))
                    .mapIndexed { idx, l ->
                        val unlocked = hasFullAccess || idx == 0
                        val completed = enrollment?.completedLessonIds?.contains(l.id) == true
                        Lesson(
                            id = l.id,
                            courseId = l.courseId,
                            moduleNumber = l.moduleNumber,
                            title = l.title,
                            lessonType = l.lessonType,
                            durationMinutes = l.durationMinutes,
                            mediaUrl = if (unlocked) l.mediaUrl else null,
                            arabicExcerpt = if (unlocked) l.arabicExcerpt else null,
                            transliteration = if (unlocked) l.transliteration else null,
                            englishTranslation = if (unlocked) l.englishTranslation else null,
                            summary = if (unlocked) l.summary else "Complete Mobile Money tuition verification to unlock this lesson.",
                            keyPoints = if (unlocked) l.keyPoints else emptyList(),
                            createdByName = l.createdByName,
                            createdAt = l.createdAt,
                            unlocked = unlocked,
                            completed = completed
                        )
                    }

                Result.success(
                    CurriculumPayload(
                        course = course,
                        enrollmentId = enrollment?.id,
                        enrollmentStatus = enrollment?.status,
                        hasFullAccess = hasFullAccess,
                        lessons = lessons
                    )
                )
            }
        }

    suspend fun toggleLessonComplete(user: UserProfile, lessonId: Int, completed: Boolean): Result<Boolean> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val db = ensureLoaded()
                val lesson = db.lessons.firstOrNull { it.id == lessonId }
                    ?: return@withLock Result.failure(IllegalArgumentException("Lesson not found."))
                val idx = db.enrollments.indexOfFirst { it.userId == user.id && it.courseId == lesson.courseId }
                val existing = if (idx >= 0) db.enrollments[idx] else {
                    val course = db.courses.firstOrNull { it.id == lesson.courseId }
                    val newEnr = EnrollmentRecord(
                        id = db.nextIds.enrollments++,
                        userId = user.id,
                        courseId = lesson.courseId,
                        status = if (course?.feeUgx == 0 || user.role != Role.STUDENT) {
                            EnrollmentStatus.ACTIVE
                        } else {
                            EnrollmentStatus.PENDING_PAYMENT
                        },
                        enrolledAt = Formatters.nowIso(),
                        completedLessonIds = emptyList()
                    )
                    db.enrollments.add(newEnr)
                    newEnr
                }

                val updatedIds = existing.completedLessonIds.toMutableList()
                if (completed && lessonId !in updatedIds) updatedIds.add(lessonId)
                if (!completed) updatedIds.removeAll { it == lessonId }

                val pos = db.enrollments.indexOfFirst { it.id == existing.id }
                if (pos >= 0) {
                    db.enrollments[pos] = existing.copy(completedLessonIds = updatedIds)
                }
                persist(db)
                Result.success(completed)
            }
        }

    suspend fun addLesson(
        user: UserProfile,
        courseId: Int,
        moduleNumberRaw: String,
        titleRaw: String,
        lessonType: LessonType,
        durationRaw: String,
        mediaUrlRaw: String,
        arabicRaw: String,
        translitRaw: String,
        translationRaw: String,
        summaryRaw: String,
        keyPointsRaw: String
    ): Result<LessonRecord> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (user.role != Role.TEACHER && user.role != Role.ADMIN) {
                return@withLock Result.failure(SecurityException("You do not have permission to perform this action."))
            }
            val db = ensureLoaded()
            if (db.courses.none { it.id == courseId }) {
                return@withLock Result.failure(IllegalArgumentException("Course not found."))
            }
            val title = titleRaw.trim()
            val summary = summaryRaw.trim()
            if (title.length < 3 || summary.length < 10) {
                return@withLock Result.failure(IllegalArgumentException("Provide a lesson title and concise study summary."))
            }
            val mediaUrl = if (mediaUrlRaw.isNotBlank()) {
                Formatters.safeMediaUrl(mediaUrlRaw)
                    ?: return@withLock Result.failure(IllegalArgumentException("Media URL must start with http:// or https://."))
            } else null

            val existingCount = db.lessons.count { it.courseId == courseId }
            val moduleNumber = (moduleNumberRaw.toIntOrNull() ?: (existingCount + 1)).coerceAtLeast(1)
            val duration = (durationRaw.toIntOrNull() ?: 20).coerceIn(1, 240)
            val keyPoints = keyPointsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(8)

            val record = LessonRecord(
                id = db.nextIds.lessons++,
                courseId = courseId,
                moduleNumber = moduleNumber,
                title = title,
                lessonType = lessonType,
                durationMinutes = duration,
                mediaUrl = mediaUrl,
                arabicExcerpt = arabicRaw.trim().ifEmpty { null },
                transliteration = translitRaw.trim().ifEmpty { null },
                englishTranslation = translationRaw.trim().ifEmpty { null },
                summary = summary,
                keyPoints = keyPoints,
                createdByName = user.fullName,
                createdAt = Formatters.nowIso()
            )
            db.lessons.add(record)
            persist(db)
            Result.success(record)
        }
    }

    suspend fun getMyAttendance(user: UserProfile): Pair<List<AttendanceEntry>, AttendanceSummary> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val db = ensureLoaded()
                val enrollmentMap = db.enrollments.filter { it.userId == user.id }.associateBy { it.id }
                val entries = db.attendance
                    .filter { it.enrollmentId in enrollmentMap }
                    .map { a ->
                        val enr = enrollmentMap.getValue(a.enrollmentId)
                        val course = db.courses.firstOrNull { it.id == enr.courseId }
                        AttendanceEntry(
                            id = a.id,
                            enrollmentId = a.enrollmentId,
                            sessionDate = a.sessionDate,
                            status = a.status,
                            remarks = a.remarks,
                            courseId = enr.courseId,
                            courseTitle = course?.title ?: "Course"
                        )
                    }
                    .sortedByDescending { it.sessionDate }

                val summary = AttendanceSummary(
                    present = entries.count { it.status == AttendanceStatus.PRESENT },
                    late = entries.count { it.status == AttendanceStatus.LATE },
                    excused = entries.count { it.status == AttendanceStatus.EXCUSED },
                    absent = entries.count { it.status == AttendanceStatus.ABSENT },
                    total = entries.size
                )
                entries to summary
            }
        }

    suspend fun getAttendanceRoster(user: UserProfile): Result<Pair<List<RosterItem>, List<AttendanceEntry>>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (user.role != Role.TEACHER && user.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("You do not have permission to view roster."))
                }
                val db = ensureLoaded()
                val roster = db.enrollments.mapNotNull { e ->
                    val student = db.users.firstOrNull { it.id == e.userId } ?: return@mapNotNull null
                    val course = db.courses.firstOrNull { it.id == e.courseId } ?: return@mapNotNull null
                    RosterItem(
                        enrollmentId = e.id,
                        studentId = student.id,
                        studentName = student.fullName,
                        studentCode = student.studentCode,
                        courseId = course.id,
                        courseTitle = course.title,
                        enrollmentStatus = e.status
                    )
                }
                val recent = db.attendance
                    .sortedWith(compareByDescending<AttendanceRecord> { it.sessionDate }.thenByDescending { it.id })
                    .take(40)
                    .map { a ->
                        val enr = db.enrollments.firstOrNull { it.id == a.enrollmentId }
                        val student = enr?.let { e -> db.users.firstOrNull { it.id == e.userId } }
                        val course = enr?.let { e -> db.courses.firstOrNull { it.id == e.courseId } }
                        AttendanceEntry(
                            id = a.id,
                            enrollmentId = a.enrollmentId,
                            sessionDate = a.sessionDate,
                            status = a.status,
                            remarks = a.remarks,
                            courseId = course?.id,
                            courseTitle = course?.title ?: "Course",
                            studentName = student?.fullName ?: "Student",
                            studentCode = student?.studentCode ?: "-"
                        )
                    }
                Result.success(roster to recent)
            }
        }

    suspend fun markAttendance(
        user: UserProfile,
        enrollmentId: Int,
        sessionDateRaw: String,
        status: AttendanceStatus,
        remarksRaw: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (user.role != Role.TEACHER && user.role != Role.ADMIN) {
                return@withLock Result.failure(SecurityException("You do not have permission to mark attendance."))
            }
            val db = ensureLoaded()
            if (db.enrollments.none { it.id == enrollmentId }) {
                return@withLock Result.failure(IllegalArgumentException("Valid enrollment is required."))
            }
            val sessionDate = sessionDateRaw.trim()
            if (!Formatters.isValidIsoDate(sessionDate)) {
                return@withLock Result.failure(IllegalArgumentException("Use YYYY-MM-DD format for session date."))
            }
            val remarks = remarksRaw.trim().ifEmpty { null }
            val existingIdx = db.attendance.indexOfFirst {
                it.enrollmentId == enrollmentId && it.sessionDate == sessionDate
            }
            if (existingIdx >= 0) {
                val old = db.attendance[existingIdx]
                db.attendance[existingIdx] = old.copy(
                    status = status,
                    remarks = remarks,
                    markedBy = user.id,
                    updatedAt = Formatters.nowIso()
                )
            } else {
                db.attendance.add(
                    AttendanceRecord(
                        id = db.nextIds.attendance++,
                        enrollmentId = enrollmentId,
                        sessionDate = sessionDate,
                        status = status,
                        remarks = remarks,
                        markedBy = user.id,
                        updatedAt = Formatters.nowIso()
                    )
                )
            }
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getMyPayments(user: UserProfile): List<PaymentEntry> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val storedUser = db.users.firstOrNull { it.id == user.id }
            db.payments
                .filter { it.userId == user.id }
                .map { p ->
                    val course = db.courses.firstOrNull { it.id == p.courseId }
                    PaymentEntry(
                        id = p.id,
                        userId = p.userId,
                        courseId = p.courseId,
                        courseTitle = course?.title ?: "Course",
                        studentName = storedUser?.fullName ?: user.fullName,
                        studentCode = storedUser?.studentCode ?: user.studentCode,
                        provider = p.provider,
                        senderPhone = p.senderPhone,
                        amountUgx = p.amountUgx,
                        transactionRef = p.transactionRef,
                        paymentDate = p.paymentDate,
                        note = p.note,
                        status = p.status,
                        receiptNumber = p.receiptNumber,
                        verifiedAt = p.verifiedAt,
                        adminNote = p.adminNote,
                        createdAt = p.createdAt
                    )
                }
                .sortedByDescending { it.createdAt }
        }
    }

    suspend fun submitPayment(
        user: UserProfile,
        courseId: Int,
        provider: String,
        senderPhoneRaw: String,
        amountRaw: String,
        transactionRefRaw: String,
        paymentDateRaw: String,
        noteRaw: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val course = db.courses.firstOrNull { it.id == courseId }
                ?: return@withLock Result.failure(IllegalArgumentException("Select a valid course."))
            val senderPhone = Formatters.normalizePhone(senderPhoneRaw)
            val amount = amountRaw.trim().toIntOrNull() ?: 0
            val txRef = transactionRefRaw.trim().uppercase(Locale.US)
            val paymentDate = paymentDateRaw.trim().let {
                if (Formatters.isValidIsoDate(it)) it else Formatters.todayIsoDate()
            }
            val note = noteRaw.trim().ifEmpty { null }
            val normalizedProvider = when (provider) {
                "Airtel Money" -> "Airtel Money"
                "Bank Deposit" -> "Bank Deposit"
                "Online Payment" -> "Online Payment"
                else -> "MTN MoMo"
            }

            if (senderPhone.length < 9) {
                return@withLock Result.failure(IllegalArgumentException("Enter the Mobile Money phone number used."))
            }
            if (amount < 1000) {
                return@withLock Result.failure(IllegalArgumentException("Enter a valid UGX payment amount."))
            }
            if (txRef.length < 5) {
                return@withLock Result.failure(IllegalArgumentException("Enter the Mobile Money transaction ID / reference."))
            }
            val duplicate = db.payments.any {
                it.transactionRef.uppercase(Locale.US) == txRef && it.status != PaymentStatus.REJECTED
            }
            if (duplicate) {
                return@withLock Result.failure(IllegalStateException("This transaction reference has already been submitted."))
            }

            db.payments.add(
                PaymentRecord(
                    id = db.nextIds.payments++,
                    userId = user.id,
                    courseId = courseId,
                    provider = normalizedProvider,
                    senderPhone = senderPhone,
                    amountUgx = amount,
                    transactionRef = txRef,
                    paymentDate = paymentDate,
                    note = note,
                    status = PaymentStatus.PENDING,
                    receiptNumber = null,
                    verifiedBy = null,
                    verifiedAt = null,
                    adminNote = null,
                    createdAt = Formatters.nowIso()
                )
            )
            if (db.enrollments.none { it.userId == user.id && it.courseId == courseId }) {
                db.enrollments.add(
                    EnrollmentRecord(
                        id = db.nextIds.enrollments++,
                        userId = user.id,
                        courseId = courseId,
                        status = if (course.feeUgx == 0) EnrollmentStatus.ACTIVE else EnrollmentStatus.PENDING_PAYMENT,
                        enrolledAt = Formatters.nowIso(),
                        completedLessonIds = emptyList()
                    )
                )
            }
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getAdminPayments(user: UserProfile): Result<List<PaymentEntry>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (user.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Administrator access required."))
                }
                val db = ensureLoaded()
                val items = db.payments.map { p ->
                    val u = db.users.firstOrNull { it.id == p.userId }
                    val c = db.courses.firstOrNull { it.id == p.courseId }
                    PaymentEntry(
                        id = p.id,
                        userId = p.userId,
                        courseId = p.courseId,
                        courseTitle = c?.title ?: "Course",
                        studentName = u?.fullName ?: "Student",
                        studentCode = u?.studentCode ?: "-",
                        provider = p.provider,
                        senderPhone = p.senderPhone,
                        amountUgx = p.amountUgx,
                        transactionRef = p.transactionRef,
                        paymentDate = p.paymentDate,
                        note = p.note,
                        status = p.status,
                        receiptNumber = p.receiptNumber,
                        verifiedAt = p.verifiedAt,
                        adminNote = p.adminNote,
                        createdAt = p.createdAt
                    )
                }.sortedByDescending { it.createdAt }
                Result.success(items)
            }
        }

    suspend fun verifyPayment(
        admin: UserProfile,
        paymentId: Int,
        decision: PaymentStatus,
        adminNoteRaw: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (admin.role != Role.ADMIN) {
                return@withLock Result.failure(SecurityException("Administrator access required."))
            }
            val db = ensureLoaded()
            val idx = db.payments.indexOfFirst { it.id == paymentId }
            if (idx < 0) {
                return@withLock Result.failure(IllegalArgumentException("Payment record not found."))
            }
            val old = db.payments[idx]
            val finalDecision = if (decision == PaymentStatus.REJECTED) PaymentStatus.REJECTED else PaymentStatus.VERIFIED
            val receipt = if (finalDecision == PaymentStatus.VERIFIED) {
                val year = Calendar.getInstance().get(Calendar.YEAR)
                old.receiptNumber ?: "RCP-$year-${old.id.toString().padStart(4, '0')}"
            } else old.receiptNumber

            db.payments[idx] = old.copy(
                status = finalDecision,
                receiptNumber = receipt,
                verifiedBy = admin.id,
                verifiedAt = Formatters.nowIso(),
                adminNote = adminNoteRaw?.trim()?.ifEmpty { null }
            )

            if (finalDecision == PaymentStatus.VERIFIED) {
                val enrIdx = db.enrollments.indexOfFirst {
                    it.userId == old.userId && it.courseId == old.courseId
                }
                if (enrIdx >= 0) {
                    db.enrollments[enrIdx] = db.enrollments[enrIdx].copy(status = EnrollmentStatus.ACTIVE)
                } else {
                    db.enrollments.add(
                        EnrollmentRecord(
                            id = db.nextIds.enrollments++,
                            userId = old.userId,
                            courseId = old.courseId,
                            status = EnrollmentStatus.ACTIVE,
                            enrolledAt = Formatters.nowIso(),
                            completedLessonIds = emptyList()
                        )
                    )
                }
            }
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getAnnouncements(): List<AnnouncementRecord> = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureLoaded().announcements.sortedByDescending { it.createdAt }
        }
    }

    suspend fun postAnnouncement(
        user: UserProfile,
        titleRaw: String,
        categoryRaw: String,
        bodyRaw: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (user.role != Role.ADMIN && user.role != Role.TEACHER) {
                return@withLock Result.failure(SecurityException("Only staff can post announcements."))
            }
            val title = titleRaw.trim()
            val body = bodyRaw.trim()
            if (title.length < 3 || body.length < 5) {
                return@withLock Result.failure(IllegalArgumentException("Announcement title and body are required."))
            }
            val db = ensureLoaded()
            db.announcements.add(
                AnnouncementRecord(
                    id = db.nextIds.announcements++,
                    title = title,
                    body = body,
                    category = categoryRaw.trim().ifEmpty { "General" },
                    createdBy = user.id,
                    authorName = user.fullName,
                    createdAt = Formatters.nowIso()
                )
            )
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getFeedback(user: UserProfile): List<FeedbackItem> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val isStaff = user.role == Role.ADMIN || user.role == Role.TEACHER
            db.feedback
                .filter { isStaff || it.userId == user.id }
                .map { f ->
                    val u = db.users.firstOrNull { it.id == f.userId }
                    val c = f.courseId?.let { cid -> db.courses.firstOrNull { it.id == cid } }
                    FeedbackItem(
                        id = f.id,
                        userId = f.userId,
                        courseId = f.courseId,
                        courseTitle = c?.title ?: "General Portal Inquiry",
                        studentName = u?.fullName ?: "Student",
                        studentCode = u?.studentCode ?: "-",
                        subject = f.subject,
                        message = f.message,
                        reply = f.reply,
                        repliedByName = f.repliedByName,
                        repliedAt = f.repliedAt,
                        createdAt = f.createdAt
                    )
                }
                .sortedByDescending { it.createdAt }
        }
    }

    suspend fun submitFeedback(
        user: UserProfile,
        courseId: Int?,
        subjectRaw: String,
        messageRaw: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val subject = subjectRaw.trim()
            val message = messageRaw.trim()
            if (subject.length < 3 || message.length < 5) {
                return@withLock Result.failure(IllegalArgumentException("Enter a subject and your question or feedback."))
            }
            val db = ensureLoaded()
            val validCourseId = courseId?.takeIf { cid -> db.courses.any { it.id == cid } }
            db.feedback.add(
                FeedbackRecord(
                    id = db.nextIds.feedback++,
                    userId = user.id,
                    courseId = validCourseId,
                    subject = subject,
                    message = message,
                    reply = null,
                    repliedByName = null,
                    repliedAt = null,
                    createdAt = Formatters.nowIso()
                )
            )
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun replyFeedback(user: UserProfile, feedbackId: Int, replyRaw: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (user.role != Role.TEACHER && user.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Only teachers or admins can reply."))
                }
                val reply = replyRaw.trim()
                if (reply.length < 2) {
                    return@withLock Result.failure(IllegalArgumentException("Enter a reply message."))
                }
                val db = ensureLoaded()
                val idx = db.feedback.indexOfFirst { it.id == feedbackId }
                if (idx < 0) {
                    return@withLock Result.failure(IllegalArgumentException("Feedback entry not found."))
                }
                val old = db.feedback[idx]
                db.feedback[idx] = old.copy(
                    reply = reply,
                    repliedByName = user.fullName,
                    repliedAt = Formatters.nowIso()
                )
                persist(db)
                Result.success(Unit)
            }
        }

    suspend fun getAllUsers(admin: UserProfile): Result<List<UserProfile>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (admin.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Administrator access required."))
                }
                val db = ensureLoaded()
                Result.success(
                    db.users.map { u ->
                        u.toProfile(enrollmentCount = db.enrollments.count { it.userId == u.id })
                    }
                )
            }
        }

    suspend fun createUser(
        admin: UserProfile,
        fullNameRaw: String,
        phoneRaw: String,
        emailRaw: String?,
        password: String,
        role: Role
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (admin.role != Role.ADMIN) {
                return@withLock Result.failure(SecurityException("Administrator access required."))
            }
            val fullName = fullNameRaw.trim()
            val phone = Formatters.normalizePhone(phoneRaw)
            val email = emailRaw?.trim()?.lowercase(Locale.US)?.ifBlank { null }
            if (fullName.length < 3 || phone.length < 9 || password.length < 6) {
                return@withLock Result.failure(IllegalArgumentException("Provide valid full name, phone number, and password (min 6 chars)."))
            }
            if (email != null && !Formatters.isValidEmail(email)) {
                return@withLock Result.failure(IllegalArgumentException("Enter a valid email address."))
            }
            val db = ensureLoaded()
            val exists = db.users.any {
                (phone.isNotEmpty() && Formatters.normalizePhone(it.phoneNumber) == phone) || (email != null && it.email == email)
            }
            if (exists) {
                return@withLock Result.failure(IllegalStateException("Phone number or email is already registered."))
            }
            val id = db.nextIds.users++
            db.users.add(
                StoredUser(
                    id = id,
                    fullName = fullName,
                    phoneNumber = phone,
                    email = email,
                    passwordHash = PasswordHasher.hash(password),
                    role = role,
                    studentCode = generateStudentCode(id, role),
                    createdAt = Formatters.nowIso()
                )
            )
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getLiveSessions(user: UserProfile): List<LiveSessionItem> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val db = ensureLoaded()
            val isStaff = user.role == Role.ADMIN || user.role == Role.TEACHER
            val activeCourseIds = db.enrollments
                .filter { it.userId == user.id && it.status == EnrollmentStatus.ACTIVE }
                .map { it.courseId }
                .toSet()
            db.liveSessions.sortedBy { it.id }.map { s ->
                val courseTitle = db.courses.firstOrNull { it.id == s.courseId }?.title ?: "Twahirah Programme"
                val isStarterRoom = s.id <= 2
                LiveSessionItem(
                    id = s.id,
                    courseId = s.courseId,
                    courseTitle = courseTitle,
                    title = s.title,
                    platform = s.platform,
                    teacherName = s.teacherName,
                    scheduleLabel = s.scheduleLabel,
                    meetingUrl = s.meetingUrl,
                    notes = s.notes,
                    hasAccess = isStaff || isStarterRoom || s.courseId in activeCourseIds,
                    createdAt = s.createdAt
                )
            }
        }
    }

    suspend fun addLiveSession(
        user: UserProfile,
        courseId: Int,
        titleRaw: String,
        platform: LivePlatform,
        scheduleRaw: String,
        meetingUrlRaw: String,
        notesRaw: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (user.role != Role.ADMIN && user.role != Role.TEACHER) {
                return@withLock Result.failure(SecurityException("Only teachers or administrators can schedule live classes."))
            }
            val title = titleRaw.trim()
            val schedule = scheduleRaw.trim()
            val providedUrl = meetingUrlRaw.trim()
            val notes = notesRaw?.trim()?.ifBlank { null }
            if (title.length < 3) {
                return@withLock Result.failure(IllegalArgumentException("Enter a live session title."))
            }
            if (schedule.length < 3) {
                return@withLock Result.failure(IllegalArgumentException("Enter a schedule or meeting time."))
            }
            val resolvedUrl = when (platform) {
                LivePlatform.WHATSAPP -> providedUrl
                LivePlatform.IN_APP_LIVE -> {
                    if (providedUrl.isBlank()) {
                        val slug = title.filter { it.isLetterOrDigit() }.take(24).ifBlank { "Class" }
                        "https://meet.jit.si/Twahirah$slug${System.currentTimeMillis() % 10000}"
                    } else if (!providedUrl.startsWith("https://") && !providedUrl.startsWith("http://")) {
                        return@withLock Result.failure(IllegalArgumentException("Enter a valid https:// live stream or Jitsi room link."))
                    } else providedUrl
                }
                LivePlatform.ZOOM -> {
                    if (!providedUrl.startsWith("https://") && !providedUrl.startsWith("http://")) {
                        return@withLock Result.failure(IllegalArgumentException("Enter a valid https:// Zoom meeting link."))
                    }
                    providedUrl
                }
            }
            val db = ensureLoaded()
            if (db.courses.none { it.id == courseId }) {
                return@withLock Result.failure(IllegalArgumentException("Selected course not found."))
            }
            db.liveSessions.add(
                LiveSessionRecord(
                    id = db.nextIds.liveSessions++,
                    courseId = courseId,
                    title = title,
                    platform = platform,
                    teacherName = user.fullName,
                    scheduleLabel = schedule,
                    meetingUrl = resolvedUrl,
                    notes = notes,
                    createdBy = user.id,
                    createdAt = Formatters.nowIso()
                )
            )
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun deleteLiveSession(user: UserProfile, sessionId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (user.role != Role.ADMIN && user.role != Role.TEACHER) {
                return@withLock Result.failure(SecurityException("Only teachers or administrators can remove live sessions."))
            }
            val db = ensureLoaded()
            val removed = db.liveSessions.removeAll { it.id == sessionId }
            if (!removed) {
                return@withLock Result.failure(IllegalArgumentException("Live session not found."))
            }
            db.studyMessages.removeAll { it.sessionId == sessionId }
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getStudyMessages(sessionId: Int): List<StudyMessageRecord> = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureLoaded().studyMessages
                .filter { it.sessionId == sessionId }
                .sortedBy { it.id }
        }
    }

    suspend fun postStudyMessage(
        user: UserProfile,
        sessionId: Int,
        courseId: Int,
        bodyRaw: String,
        mediaUrlRaw: String?,
        voiceNotePathRaw: String? = null,
        voiceNoteDurationSec: Int? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val body = bodyRaw.trim()
            val mediaUrl = mediaUrlRaw?.trim()?.ifBlank { null }
            val safeVoicePath = voiceNotePathRaw?.trim()?.ifBlank { null }?.let { raw ->
                val candidate = File(raw)
                val baseDir = voiceNotesDir.canonicalPath + File.separator
                if (candidate.exists() && candidate.canonicalPath.startsWith(baseDir)) {
                    candidate.canonicalPath
                } else {
                    return@withLock Result.failure(IllegalArgumentException("Recorded voice note could not be found."))
                }
            }
            if (body.isEmpty() && mediaUrl == null && safeVoicePath == null) {
                return@withLock Result.failure(IllegalArgumentException("Write a message, record a voice note, or attach a lesson link."))
            }
            if (mediaUrl != null && !mediaUrl.startsWith("https://") && !mediaUrl.startsWith("http://")) {
                return@withLock Result.failure(IllegalArgumentException("Attached link must start with https:// or http://."))
            }
            val db = ensureLoaded()
            if (db.liveSessions.none { it.id == sessionId }) {
                return@withLock Result.failure(IllegalArgumentException("Study room not found."))
            }
            db.studyMessages.add(
                StudyMessageRecord(
                    id = db.nextIds.studyMessages++,
                    sessionId = sessionId,
                    courseId = courseId,
                    senderId = user.id,
                    senderName = user.fullName,
                    senderRole = user.role,
                    body = body,
                    mediaUrl = mediaUrl,
                    createdAt = Formatters.nowIso(),
                    voiceNotePath = safeVoicePath,
                    voiceNoteDurationSec = if (safeVoicePath != null) (voiceNoteDurationSec ?: 1).coerceAtLeast(1) else null
                )
            )
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun getAdminEnrollments(admin: UserProfile): Result<List<AdminEnrollmentItem>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (admin.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Administrator access required."))
                }
                val db = ensureLoaded()
                val items = db.enrollments.mapNotNull { e ->
                    val student = db.users.firstOrNull { it.id == e.userId } ?: return@mapNotNull null
                    val course = db.courses.firstOrNull { it.id == e.courseId } ?: return@mapNotNull null
                    val courseLessonIds = db.lessons.filter { it.courseId == course.id }.map { it.id }.toSet()
                    val totalLessons = courseLessonIds.size
                    val completedLessons = e.completedLessonIds.count { it in courseLessonIds }
                    val progressPct = if (totalLessons > 0) Math.round(completedLessons * 100f / totalLessons) else 0
                    val attCount = db.attendance.count { it.enrollmentId == e.id }
                    val hasVerified = db.payments.any {
                        it.userId == e.userId && it.courseId == e.courseId && it.status == PaymentStatus.VERIFIED
                    }
                    val hasPending = db.payments.any {
                        it.userId == e.userId && it.courseId == e.courseId && it.status == PaymentStatus.PENDING
                    }
                    AdminEnrollmentItem(
                        enrollmentId = e.id,
                        studentId = student.id,
                        studentName = student.fullName,
                        studentCode = student.studentCode,
                        studentPhone = student.phoneNumber,
                        studentEmail = student.email,
                        courseId = course.id,
                        courseTitle = course.title,
                        courseCategory = course.category,
                        status = e.status,
                        completedLessons = completedLessons,
                        totalLessons = totalLessons,
                        progressPct = progressPct,
                        attendanceCount = attCount,
                        hasVerifiedPayment = hasVerified,
                        hasPendingPayment = hasPending,
                        enrolledAt = e.enrolledAt
                    )
                }.sortedWith(
                    compareBy<AdminEnrollmentItem> { if (it.status == EnrollmentStatus.PENDING_PAYMENT) 0 else 1 }
                        .thenByDescending { it.hasPendingPayment }
                        .thenByDescending { it.enrollmentId }
                )
                Result.success(items)
            }
        }

    suspend fun setEnrollmentStatus(
        admin: UserProfile,
        enrollmentId: Int,
        newStatus: EnrollmentStatus
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (admin.role != Role.ADMIN) {
                return@withLock Result.failure(SecurityException("Administrator access required."))
            }
            val db = ensureLoaded()
            val idx = db.enrollments.indexOfFirst { it.id == enrollmentId }
            if (idx < 0) {
                return@withLock Result.failure(IllegalArgumentException("Enrollment not found."))
            }
            db.enrollments[idx] = db.enrollments[idx].copy(status = newStatus)
            persist(db)
            Result.success(Unit)
        }
    }

    suspend fun removeEnrollment(admin: UserProfile, enrollmentId: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (admin.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Administrator access required."))
                }
                val db = ensureLoaded()
                val removed = db.enrollments.removeAll { it.id == enrollmentId }
                if (!removed) {
                    return@withLock Result.failure(IllegalArgumentException("Enrollment not found."))
                }
                db.attendance.removeAll { it.enrollmentId == enrollmentId }
                persist(db)
                Result.success(Unit)
            }
        }

    suspend fun removeStudent(admin: UserProfile, userId: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (admin.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Administrator access required."))
                }
                val db = ensureLoaded()
                val target = db.users.firstOrNull { it.id == userId }
                    ?: return@withLock Result.failure(IllegalArgumentException("User account not found."))
                if (target.id == admin.id || target.role == Role.ADMIN) {
                    return@withLock Result.failure(IllegalStateException("Administrator accounts cannot be removed here."))
                }
                val enrollmentIds = db.enrollments.filter { it.userId == userId }.map { it.id }.toSet()
                db.users.removeAll { it.id == userId }
                db.enrollments.removeAll { it.userId == userId }
                db.attendance.removeAll { it.enrollmentId in enrollmentIds }
                db.payments.removeAll { it.userId == userId }
                db.feedback.removeAll { it.userId == userId }
                persist(db)
                Result.success(Unit)
            }
        }

    suspend fun getTeacherActivity(admin: UserProfile): Result<List<TeacherActivityItem>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (admin.role != Role.ADMIN) {
                    return@withLock Result.failure(SecurityException("Administrator access required."))
                }
                val db = ensureLoaded()
                val teachers = db.users.filter { it.role == Role.TEACHER }
                Result.success(
                    teachers.map { t ->
                        TeacherActivityItem(
                            teacherId = t.id,
                            fullName = t.fullName,
                            studentCode = t.studentCode,
                            phoneNumber = t.phoneNumber,
                            email = t.email,
                            lessonsAdded = db.lessons.count { it.createdByName.equals(t.fullName, ignoreCase = true) },
                            attendanceMarked = db.attendance.count { it.markedBy == t.id },
                            feedbackReplies = db.feedback.count { it.repliedByName.equals(t.fullName, ignoreCase = true) },
                            liveSessionsCount = db.liveSessions.count { it.createdBy == t.id }
                        )
                    }
                )
            }
        }

    // ---- JSON Serialization ----

    private fun serializeState(db: DbState): String {
        val root = JSONObject()
        root.put("catalog_version", db.catalogVersion)
        root.put(
            "nextIds",
            JSONObject()
                .put("users", db.nextIds.users)
                .put("courses", db.nextIds.courses)
                .put("lessons", db.nextIds.lessons)
                .put("enrollments", db.nextIds.enrollments)
                .put("attendance", db.nextIds.attendance)
                .put("payments", db.nextIds.payments)
                .put("announcements", db.nextIds.announcements)
                .put("feedback", db.nextIds.feedback)
                .put("liveSessions", db.nextIds.liveSessions)
                .put("studyMessages", db.nextIds.studyMessages)
        )
        root.put("users", JSONArray().apply {
            db.users.forEach { u ->
                put(
                    JSONObject()
                        .put("id", u.id)
                        .put("full_name", u.fullName)
                        .put("phone_number", u.phoneNumber)
                        .put("email", u.email ?: JSONObject.NULL)
                        .put("password_hash", u.passwordHash)
                        .put("role", u.role.wire)
                        .put("student_code", u.studentCode)
                        .put("created_at", u.createdAt)
                )
            }
        })
        root.put("courses", JSONArray().apply {
            db.courses.forEach { c ->
                put(
                    JSONObject()
                        .put("id", c.id)
                        .put("title", c.title)
                        .put("category", c.category)
                        .put("level", c.level)
                        .put("instructor_name", c.instructorName)
                        .put("fee_ugx", c.feeUgx)
                        .put("duration_weeks", c.durationWeeks)
                        .put("schedule_label", c.scheduleLabel)
                        .put("description", c.description)
                        .put("image_key", c.imageKey)
                        .put("featured", c.featured)
                )
            }
        })
        root.put("lessons", JSONArray().apply {
            db.lessons.forEach { l ->
                put(
                    JSONObject()
                        .put("id", l.id)
                        .put("course_id", l.courseId)
                        .put("module_number", l.moduleNumber)
                        .put("title", l.title)
                        .put("lesson_type", l.lessonType.wire)
                        .put("duration_minutes", l.durationMinutes)
                        .put("media_url", l.mediaUrl ?: JSONObject.NULL)
                        .put("arabic_excerpt", l.arabicExcerpt ?: JSONObject.NULL)
                        .put("transliteration", l.transliteration ?: JSONObject.NULL)
                        .put("english_translation", l.englishTranslation ?: JSONObject.NULL)
                        .put("summary", l.summary)
                        .put("key_points", JSONArray(l.keyPoints))
                        .put("created_by_name", l.createdByName)
                        .put("created_at", l.createdAt)
                )
            }
        })
        root.put("enrollments", JSONArray().apply {
            db.enrollments.forEach { e ->
                put(
                    JSONObject()
                        .put("id", e.id)
                        .put("user_id", e.userId)
                        .put("course_id", e.courseId)
                        .put("status", e.status.wire)
                        .put("enrolled_at", e.enrolledAt)
                        .put("completed_lesson_ids", JSONArray(e.completedLessonIds))
                )
            }
        })
        root.put("attendance", JSONArray().apply {
            db.attendance.forEach { a ->
                put(
                    JSONObject()
                        .put("id", a.id)
                        .put("enrollment_id", a.enrollmentId)
                        .put("session_date", a.sessionDate)
                        .put("status", a.status.wire)
                        .put("remarks", a.remarks ?: JSONObject.NULL)
                        .put("marked_by", a.markedBy)
                        .put("updated_at", a.updatedAt)
                )
            }
        })
        root.put("payments", JSONArray().apply {
            db.payments.forEach { p ->
                put(
                    JSONObject()
                        .put("id", p.id)
                        .put("user_id", p.userId)
                        .put("course_id", p.courseId)
                        .put("provider", p.provider)
                        .put("sender_phone", p.senderPhone)
                        .put("amount_ugx", p.amountUgx)
                        .put("transaction_ref", p.transactionRef)
                        .put("payment_date", p.paymentDate)
                        .put("note", p.note ?: JSONObject.NULL)
                        .put("status", p.status.wire)
                        .put("receipt_number", p.receiptNumber ?: JSONObject.NULL)
                        .put("verified_by", p.verifiedBy ?: JSONObject.NULL)
                        .put("verified_at", p.verifiedAt ?: JSONObject.NULL)
                        .put("admin_note", p.adminNote ?: JSONObject.NULL)
                        .put("created_at", p.createdAt)
                )
            }
        })
        root.put("announcements", JSONArray().apply {
            db.announcements.forEach { a ->
                put(
                    JSONObject()
                        .put("id", a.id)
                        .put("title", a.title)
                        .put("body", a.body)
                        .put("category", a.category)
                        .put("created_by", a.createdBy)
                        .put("author_name", a.authorName)
                        .put("created_at", a.createdAt)
                )
            }
        })
        root.put("feedback", JSONArray().apply {
            db.feedback.forEach { f ->
                put(
                    JSONObject()
                        .put("id", f.id)
                        .put("user_id", f.userId)
                        .put("course_id", f.courseId ?: JSONObject.NULL)
                        .put("subject", f.subject)
                        .put("message", f.message)
                        .put("reply", f.reply ?: JSONObject.NULL)
                        .put("replied_by_name", f.repliedByName ?: JSONObject.NULL)
                        .put("replied_at", f.repliedAt ?: JSONObject.NULL)
                        .put("created_at", f.createdAt)
                )
            }
        })
        root.put("live_sessions", JSONArray().apply {
            db.liveSessions.forEach { s ->
                put(
                    JSONObject()
                        .put("id", s.id)
                        .put("course_id", s.courseId)
                        .put("title", s.title)
                        .put("platform", s.platform.wire)
                        .put("teacher_name", s.teacherName)
                        .put("schedule_label", s.scheduleLabel)
                        .put("meeting_url", s.meetingUrl)
                        .put("notes", s.notes ?: JSONObject.NULL)
                        .put("created_by", s.createdBy)
                        .put("created_at", s.createdAt)
                )
            }
        })
        root.put("study_messages", JSONArray().apply {
            db.studyMessages.forEach { m ->
                put(
                    JSONObject()
                        .put("id", m.id)
                        .put("session_id", m.sessionId)
                        .put("course_id", m.courseId)
                        .put("sender_id", m.senderId)
                        .put("sender_name", m.senderName)
                        .put("sender_role", m.senderRole.wire)
                        .put("body", m.body)
                        .put("media_url", m.mediaUrl ?: JSONObject.NULL)
                        .put("voice_note_path", m.voiceNotePath ?: JSONObject.NULL)
                        .put("voice_note_duration_sec", m.voiceNoteDurationSec ?: JSONObject.NULL)
                        .put("created_at", m.createdAt)
                )
            }
        })
        return root.toString(2)
    }

    private fun JSONObject.optStringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).ifEmpty { null }
    }

    private fun JSONObject.optIntOrNull(key: String): Int? {
        if (!has(key) || isNull(key)) return null
        return optInt(key)
    }

    private fun parseState(raw: String): DbState {
        val root = JSONObject(raw)
        val catalogVersion = root.optInt("catalog_version", 1)
        val n = root.getJSONObject("nextIds")
        val nextIds = NextIds(
            users = n.optInt("users", 1),
            courses = n.optInt("courses", 15),
            lessons = n.optInt("lessons", 20),
            enrollments = n.optInt("enrollments", 1),
            attendance = n.optInt("attendance", 1),
            payments = n.optInt("payments", 1),
            announcements = n.optInt("announcements", 4),
            feedback = n.optInt("feedback", 1),
            liveSessions = n.optInt("liveSessions", 4),
            studyMessages = n.optInt("studyMessages", 3)
        )

        val users = mutableListOf<StoredUser>()
        root.optJSONArray("users")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                users.add(
                    StoredUser(
                        id = o.getInt("id"),
                        fullName = o.getString("full_name"),
                        phoneNumber = o.getString("phone_number"),
                        email = o.optStringOrNull("email"),
                        passwordHash = o.getString("password_hash"),
                        role = Role.fromWire(o.getString("role")),
                        studentCode = o.getString("student_code"),
                        createdAt = o.getString("created_at")
                    )
                )
            }
        }

        val courses = mutableListOf<CourseRecord>()
        root.optJSONArray("courses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                courses.add(
                    CourseRecord(
                        id = o.getInt("id"),
                        title = o.getString("title"),
                        category = o.getString("category"),
                        level = o.getString("level"),
                        instructorName = o.getString("instructor_name"),
                        feeUgx = o.getInt("fee_ugx"),
                        durationWeeks = o.getInt("duration_weeks"),
                        scheduleLabel = o.getString("schedule_label"),
                        description = o.getString("description"),
                        imageKey = o.getString("image_key"),
                        featured = o.optBoolean("featured", false)
                    )
                )
            }
        }

        val lessons = mutableListOf<LessonRecord>()
        root.optJSONArray("lessons")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val kps = mutableListOf<String>()
                o.optJSONArray("key_points")?.let { ka ->
                    for (j in 0 until ka.length()) kps.add(ka.getString(j))
                }
                lessons.add(
                    LessonRecord(
                        id = o.getInt("id"),
                        courseId = o.getInt("course_id"),
                        moduleNumber = o.getInt("module_number"),
                        title = o.getString("title"),
                        lessonType = LessonType.fromWire(o.getString("lesson_type")),
                        durationMinutes = o.getInt("duration_minutes"),
                        mediaUrl = o.optStringOrNull("media_url"),
                        arabicExcerpt = o.optStringOrNull("arabic_excerpt"),
                        transliteration = o.optStringOrNull("transliteration"),
                        englishTranslation = o.optStringOrNull("english_translation"),
                        summary = o.getString("summary"),
                        keyPoints = kps,
                        createdByName = o.getString("created_by_name"),
                        createdAt = o.getString("created_at")
                    )
                )
            }
        }

        val enrollments = mutableListOf<EnrollmentRecord>()
        root.optJSONArray("enrollments")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val completed = mutableListOf<Int>()
                o.optJSONArray("completed_lesson_ids")?.let { ca ->
                    for (j in 0 until ca.length()) completed.add(ca.getInt(j))
                }
                enrollments.add(
                    EnrollmentRecord(
                        id = o.getInt("id"),
                        userId = o.getInt("user_id"),
                        courseId = o.getInt("course_id"),
                        status = EnrollmentStatus.fromWire(o.getString("status")),
                        enrolledAt = o.getString("enrolled_at"),
                        completedLessonIds = completed
                    )
                )
            }
        }

        val attendance = mutableListOf<AttendanceRecord>()
        root.optJSONArray("attendance")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                attendance.add(
                    AttendanceRecord(
                        id = o.getInt("id"),
                        enrollmentId = o.getInt("enrollment_id"),
                        sessionDate = o.getString("session_date"),
                        status = AttendanceStatus.fromWire(o.getString("status")),
                        remarks = o.optStringOrNull("remarks"),
                        markedBy = o.getInt("marked_by"),
                        updatedAt = o.getString("updated_at")
                    )
                )
            }
        }

        val payments = mutableListOf<PaymentRecord>()
        root.optJSONArray("payments")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                payments.add(
                    PaymentRecord(
                        id = o.getInt("id"),
                        userId = o.getInt("user_id"),
                        courseId = o.getInt("course_id"),
                        provider = o.getString("provider"),
                        senderPhone = o.getString("sender_phone"),
                        amountUgx = o.getInt("amount_ugx"),
                        transactionRef = o.getString("transaction_ref"),
                        paymentDate = o.getString("payment_date"),
                        note = o.optStringOrNull("note"),
                        status = PaymentStatus.fromWire(o.getString("status")),
                        receiptNumber = o.optStringOrNull("receipt_number"),
                        verifiedBy = o.optIntOrNull("verified_by"),
                        verifiedAt = o.optStringOrNull("verified_at"),
                        adminNote = o.optStringOrNull("admin_note"),
                        createdAt = o.getString("created_at")
                    )
                )
            }
        }

        val announcements = mutableListOf<AnnouncementRecord>()
        root.optJSONArray("announcements")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                announcements.add(
                    AnnouncementRecord(
                        id = o.getInt("id"),
                        title = o.getString("title"),
                        body = o.getString("body"),
                        category = o.getString("category"),
                        createdBy = o.getInt("created_by"),
                        authorName = o.getString("author_name"),
                        createdAt = o.getString("created_at")
                    )
                )
            }
        }

        val feedback = mutableListOf<FeedbackRecord>()
        root.optJSONArray("feedback")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                feedback.add(
                    FeedbackRecord(
                        id = o.getInt("id"),
                        userId = o.getInt("user_id"),
                        courseId = o.optIntOrNull("course_id"),
                        subject = o.getString("subject"),
                        message = o.getString("message"),
                        reply = o.optStringOrNull("reply"),
                        repliedByName = o.optStringOrNull("replied_by_name"),
                        repliedAt = o.optStringOrNull("replied_at"),
                        createdAt = o.getString("created_at")
                    )
                )
            }
        }

        val liveSessions = mutableListOf<LiveSessionRecord>()
        root.optJSONArray("live_sessions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                liveSessions.add(
                    LiveSessionRecord(
                        id = o.getInt("id"),
                        courseId = o.getInt("course_id"),
                        title = o.getString("title"),
                        platform = LivePlatform.fromWire(o.optString("platform", "zoom")),
                        teacherName = o.getString("teacher_name"),
                        scheduleLabel = o.getString("schedule_label"),
                        meetingUrl = o.getString("meeting_url"),
                        notes = o.optStringOrNull("notes"),
                        createdBy = o.optInt("created_by", 0),
                        createdAt = o.getString("created_at")
                    )
                )
            }
        }

        val studyMessages = mutableListOf<StudyMessageRecord>()
        root.optJSONArray("study_messages")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                studyMessages.add(
                    StudyMessageRecord(
                        id = o.getInt("id"),
                        sessionId = o.getInt("session_id"),
                        courseId = o.getInt("course_id"),
                        senderId = o.getInt("sender_id"),
                        senderName = o.getString("sender_name"),
                        senderRole = Role.fromWire(o.optString("sender_role", "student")),
                        body = o.getString("body"),
                        mediaUrl = o.optStringOrNull("media_url"),
                        createdAt = o.getString("created_at"),
                        voiceNotePath = o.optStringOrNull("voice_note_path"),
                        voiceNoteDurationSec = o.optIntOrNull("voice_note_duration_sec")
                    )
                )
            }
        }

        return DbState(
            catalogVersion = catalogVersion,
            nextIds = nextIds,
            users = users,
            courses = if (courses.isEmpty()) SeedData.courses().toMutableList() else courses,
            lessons = if (lessons.isEmpty()) SeedData.lessons().toMutableList() else lessons,
            enrollments = enrollments,
            attendance = attendance,
            payments = payments,
            announcements = announcements,
            feedback = feedback,
            liveSessions = if (liveSessions.isEmpty()) SeedData.liveSessions().toMutableList() else liveSessions,
            studyMessages = if (studyMessages.isEmpty()) SeedData.studyMessages().toMutableList() else studyMessages
        )
    }
}
