package com.twahirah.center.ui

import android.app.Application
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.twahirah.center.auth.GoogleAuthResult
import com.twahirah.center.auth.signOutFromGoogle
import com.twahirah.center.data.TwahirahRepository
import com.twahirah.center.model.AdminEnrollmentItem
import com.twahirah.center.model.AnnouncementRecord
import com.twahirah.center.model.AttendanceEntry
import com.twahirah.center.model.AttendanceStatus
import com.twahirah.center.model.AttendanceSummary
import com.twahirah.center.model.Course
import com.twahirah.center.model.CurriculumPayload
import com.twahirah.center.model.EnrollmentItem
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.model.FeedbackItem
import com.twahirah.center.model.LessonType
import com.twahirah.center.model.LivePlatform
import com.twahirah.center.model.LiveSessionItem
import com.twahirah.center.model.NavRoute
import com.twahirah.center.model.PaymentEntry
import com.twahirah.center.model.PaymentStatus
import com.twahirah.center.model.Role
import com.twahirah.center.model.RosterItem
import com.twahirah.center.model.SetupStatus
import com.twahirah.center.model.StudyMessageRecord
import com.twahirah.center.model.TeacherActivityItem
import com.twahirah.center.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoticeBanner(
    val text: String,
    val isError: Boolean = false
)

data class PortalUiState(
    val initialLoading: Boolean = true,
    val user: UserProfile? = null,
    val setupStatus: SetupStatus = SetupStatus(
        adminSetupRequired = true,
        envAdminConfigured = false,
        hasAdmin = false
    ),
    val route: NavRoute = NavRoute.DASHBOARD,
    val backStack: List<NavRoute> = emptyList(),
    val classroomCourseId: Int = 1,
    val paymentCourseId: Int? = null,
    val authBusy: Boolean = false,
    val authError: String? = null,
    val shouldAttemptAutoSignIn: Boolean = true,
    val courses: List<Course> = emptyList(),
    val enrollments: List<EnrollmentItem> = emptyList(),
    val announcements: List<AnnouncementRecord> = emptyList(),
    val attendanceSummary: AttendanceSummary = AttendanceSummary(),
    val myAttendance: List<AttendanceEntry> = emptyList(),
    val roster: List<RosterItem> = emptyList(),
    val recentStaffAttendance: List<AttendanceEntry> = emptyList(),
    val myPayments: List<PaymentEntry> = emptyList(),
    val adminPayments: List<PaymentEntry> = emptyList(),
    val feedbackItems: List<FeedbackItem> = emptyList(),
    val allUsers: List<UserProfile> = emptyList(),
    val liveSessions: List<LiveSessionItem> = emptyList(),
    val activeStudySession: LiveSessionItem? = null,
    val studyMessages: List<StudyMessageRecord> = emptyList(),
    val adminEnrollments: List<AdminEnrollmentItem> = emptyList(),
    val teacherActivity: List<TeacherActivityItem> = emptyList(),
    val curriculum: CurriculumPayload? = null,
    val curriculumLoading: Boolean = false,
    val portalError: String? = null,
    val notice: NoticeBanner? = null
)

class PortalViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = TwahirahRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PortalUiState())
    val uiState: StateFlow<PortalUiState> = _uiState.asStateFlow()

    init {
        refreshPublicData()
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun setAuthBusy(busy: Boolean) {
        _uiState.update { it.copy(authBusy = busy) }
    }

    fun setAuthError(message: String?) {
        _uiState.update { it.copy(authBusy = false, authError = message) }
    }

    fun markAutoSignInAttempted() {
        _uiState.update { it.copy(shouldAttemptAutoSignIn = false) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun refreshPublicData() {
        viewModelScope.launch {
            try {
                val status = repo.getSetupStatus()
                val courses = repo.getCourses()
                _uiState.update {
                    it.copy(
                        initialLoading = false,
                        setupStatus = status,
                        courses = courses
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(initialLoading = false) }
            }
        }
    }

    fun refreshPortalData() {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            try {
                val courses = repo.getCourses()
                val enrollments = repo.getMyEnrollments(currentUser)
                val announcements = repo.getAnnouncements()
                val (attRecords, attSummary) = repo.getMyAttendance(currentUser)
                val myPayments = repo.getMyPayments(currentUser)
                val feedback = repo.getFeedback(currentUser)
                val isStaff = currentUser.role == Role.TEACHER || currentUser.role == Role.ADMIN
                val isAdmin = currentUser.role == Role.ADMIN

                var roster = emptyList<RosterItem>()
                var recentAtt = emptyList<AttendanceEntry>()
                if (isStaff) {
                    repo.getAttendanceRoster(currentUser).onSuccess { (r, rec) ->
                        roster = r
                        recentAtt = rec
                    }
                }
                val adminPayments = if (isAdmin) {
                    repo.getAdminPayments(currentUser).getOrDefault(emptyList())
                } else emptyList()
                val allUsers = if (isAdmin) {
                    repo.getAllUsers(currentUser).getOrDefault(emptyList())
                } else emptyList()
                val liveSessions = repo.getLiveSessions(currentUser)
                val adminEnrollments = if (isAdmin) {
                    repo.getAdminEnrollments(currentUser).getOrDefault(emptyList())
                } else emptyList()
                val teacherActivity = if (isAdmin) {
                    repo.getTeacherActivity(currentUser).getOrDefault(emptyList())
                } else emptyList()

                val activeRoom = _uiState.value.activeStudySession
                val updatedRoom = activeRoom?.let { curr ->
                    liveSessions.find { it.id == curr.id } ?: curr
                }
                val studyMessages = if (updatedRoom != null) {
                    repo.getStudyMessages(updatedRoom.id)
                } else emptyList()

                _uiState.update {
                    it.copy(
                        courses = courses,
                        enrollments = enrollments,
                        announcements = announcements,
                        myAttendance = attRecords,
                        attendanceSummary = attSummary,
                        roster = roster,
                        recentStaffAttendance = recentAtt,
                        myPayments = myPayments,
                        adminPayments = adminPayments,
                        feedbackItems = feedback,
                        allUsers = allUsers,
                        liveSessions = liveSessions,
                        activeStudySession = updatedRoom,
                        studyMessages = studyMessages,
                        adminEnrollments = adminEnrollments,
                        teacherActivity = teacherActivity,
                        portalError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(portalError = e.message ?: "Unable to refresh portal data.")
                }
            }
        }
    }

    fun login(identifier: String, password: String, expectedRole: Role = Role.STUDENT) {
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null) }
            repo.login(identifier, password, expectedRole).fold(
                onSuccess = { profile ->
                    _uiState.update {
                        it.copy(
                            user = profile,
                            authBusy = false,
                            authError = null,
                            route = NavRoute.DASHBOARD,
                            backStack = emptyList(),
                            notice = null
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Unable to sign in.")
                    }
                }
            )
        }
    }

    fun register(fullName: String, phone: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null) }
            repo.registerStudent(fullName, phone, email.ifBlank { null }, password).fold(
                onSuccess = { profile ->
                    _uiState.update {
                        it.copy(
                            user = profile,
                            authBusy = false,
                            authError = null,
                            route = NavRoute.DASHBOARD,
                            backStack = emptyList(),
                            notice = null
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Unable to create account.")
                    }
                }
            )
        }
    }

    fun claimAdmin(fullName: String, phone: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null) }
            repo.claimAdmin(fullName, phone, email.ifBlank { null }, password).fold(
                onSuccess = { profile ->
                    val status = repo.getSetupStatus()
                    _uiState.update {
                        it.copy(
                            user = profile,
                            setupStatus = status,
                            authBusy = false,
                            authError = null,
                            route = NavRoute.DASHBOARD,
                            backStack = emptyList(),
                            notice = null
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Unable to set up administrator account.")
                    }
                }
            )
        }
    }

    fun signInWithGoogle(result: GoogleAuthResult, expectedRole: Role = Role.STUDENT) {
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null, shouldAttemptAutoSignIn = false) }
            repo.signInWithGoogle(result.email, result.displayName, expectedRole).fold(
                onSuccess = { profile ->
                    _uiState.update {
                        it.copy(
                            user = profile,
                            authBusy = false,
                            authError = null,
                            shouldAttemptAutoSignIn = false,
                            route = NavRoute.DASHBOARD,
                            backStack = emptyList(),
                            notice = null
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = err.message ?: "Unable to finish Google Sign-In."
                        )
                    }
                }
            )
        }
    }

    fun logout() {
        val credentialManager = CredentialManager.create(getApplication())
        signOutFromGoogle(
            credentialManager = credentialManager,
            scope = viewModelScope,
            onSignOutComplete = {
                _uiState.update {
                    PortalUiState(
                        initialLoading = false,
                        shouldAttemptAutoSignIn = false,
                        setupStatus = it.setupStatus,
                        courses = it.courses
                    )
                }
                refreshPublicData()
            }
        )
    }

    fun navigate(next: NavRoute) {
        _uiState.update { current ->
            if (current.route == next) current.copy(notice = null)
            else {
                val updatedStack = if (next == NavRoute.DASHBOARD) emptyList()
                else current.backStack + current.route
                current.copy(route = next, backStack = updatedStack, notice = null)
            }
        }
        if (next == NavRoute.ATTENDANCE ||
            next == NavRoute.LIVE_CLASSES ||
            next == NavRoute.PAYMENTS ||
            next == NavRoute.FEEDBACK ||
            next == NavRoute.ADMIN_ENROLLMENTS ||
            next == NavRoute.ADMIN_PAYMENTS ||
            next == NavRoute.ADMIN_USERS ||
            next == NavRoute.DASHBOARD ||
            next == NavRoute.COURSES
        ) {
            refreshPortalData()
        }
    }

    fun navigateBack() {
        _uiState.update { current ->
            if (current.backStack.isEmpty()) {
                current.copy(route = NavRoute.DASHBOARD, notice = null)
            } else {
                val previous = current.backStack.last()
                current.copy(
                    route = previous,
                    backStack = current.backStack.dropLast(1),
                    notice = null
                )
            }
        }
    }

    fun openClassroom(courseId: Int) {
        _uiState.update { current ->
            val updatedStack = if (current.route == NavRoute.CLASSROOM) current.backStack
            else current.backStack + current.route
            current.copy(
                classroomCourseId = courseId,
                route = NavRoute.CLASSROOM,
                backStack = updatedStack,
                curriculumLoading = true,
                notice = null
            )
        }
        loadCurriculum(courseId)
    }

    fun goToPayments(courseId: Int) {
        _uiState.update { current ->
            current.copy(
                paymentCourseId = courseId,
                route = NavRoute.PAYMENTS,
                backStack = current.backStack + current.route,
                notice = null
            )
        }
        refreshPortalData()
    }

    fun loadCurriculum(courseId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(curriculumLoading = true) }
            repo.getCurriculum(currentUser, courseId).fold(
                onSuccess = { payload ->
                    _uiState.update {
                        it.copy(curriculum = payload, curriculumLoading = false)
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            curriculumLoading = false,
                            notice = NoticeBanner(err.message ?: "Unable to load classroom.", isError = true)
                        )
                    }
                }
            )
        }
    }

    fun enroll(courseId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.enrollInCourse(currentUser, courseId).fold(
                onSuccess = { message ->
                    _uiState.update { it.copy(notice = NoticeBanner(message)) }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to enroll.", isError = true))
                    }
                }
            )
        }
    }

    fun toggleLessonComplete(lessonId: Int, nextCompleted: Boolean) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.toggleLessonComplete(currentUser, lessonId, nextCompleted).fold(
                onSuccess = { completed ->
                    _uiState.update { state ->
                        val curr = state.curriculum ?: return@update state
                        state.copy(
                            curriculum = curr.copy(
                                lessons = curr.lessons.map { l ->
                                    if (l.id == lessonId) l.copy(completed = completed) else l
                                }
                            )
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Could not update lesson status.", isError = true))
                    }
                }
            )
        }
    }

    fun postAnnouncement(title: String, category: String, body: String, onSuccess: () -> Unit) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.postAnnouncement(currentUser, title, category, body).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Announcement published.")) }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to post announcement.", isError = true))
                    }
                }
            )
        }
    }

    fun markAttendance(
        enrollmentId: Int,
        sessionDate: String,
        status: AttendanceStatus,
        remarks: String,
        onSuccess: () -> Unit
    ) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.markAttendance(currentUser, enrollmentId, sessionDate, status, remarks).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Attendance record saved.")) }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Failed to save attendance.", isError = true))
                    }
                }
            )
        }
    }

    fun submitPayment(
        courseId: Int,
        provider: String,
        senderPhone: String,
        amountUgx: String,
        transactionRef: String,
        paymentDate: String,
        note: String,
        onSuccess: () -> Unit
    ) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.submitPayment(
                currentUser,
                courseId,
                provider,
                senderPhone,
                amountUgx,
                transactionRef,
                paymentDate,
                note
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            notice = NoticeBanner(
                                "Payment reference submitted. Once verified by the administrator, your official receipt and full course access will activate."
                            )
                        )
                    }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to submit payment.", isError = true))
                    }
                }
            )
        }
    }

    fun verifyPayment(paymentId: Int, decision: PaymentStatus) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            val adminNote = if (decision == PaymentStatus.REJECTED) {
                "Reference could not be matched with MoMo statement."
            } else null
            repo.verifyPayment(currentUser, paymentId, decision, adminNote).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            notice = NoticeBanner(
                                if (decision == PaymentStatus.VERIFIED) {
                                    "Payment verified, receipt generated, and course enrollment activated."
                                } else {
                                    "Payment marked as rejected."
                                }
                            )
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to update payment.", isError = true))
                    }
                }
            )
        }
    }

    fun submitFeedback(courseId: Int?, subject: String, message: String, onSuccess: () -> Unit) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.submitFeedback(currentUser, courseId, subject, message).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Your question has been sent to your teacher.")) }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to submit feedback.", isError = true))
                    }
                }
            )
        }
    }

    fun replyFeedback(feedbackId: Int, reply: String, onSuccess: () -> Unit) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.replyFeedback(currentUser, feedbackId, reply).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Reply sent to student.")) }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to send reply.", isError = true))
                    }
                }
            )
        }
    }

    fun addLesson(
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
    ) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.addLesson(
                user = currentUser,
                courseId = courseId,
                moduleNumberRaw = moduleNumber,
                titleRaw = title,
                lessonType = lessonType,
                durationRaw = durationMinutes,
                mediaUrlRaw = mediaUrl,
                arabicRaw = arabicExcerpt,
                translitRaw = transliteration,
                translationRaw = translation,
                summaryRaw = summary,
                keyPointsRaw = keyPoints
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(notice = NoticeBanner("Lesson published to the course syllabus."))
                    }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to add lesson.", isError = true))
                    }
                }
            )
        }
    }

    fun createUser(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: Role,
        onSuccess: () -> Unit
    ) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.createUser(currentUser, fullName, phone, email.ifBlank { null }, password, role).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Account created successfully.")) }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to create account.", isError = true))
                    }
                }
            )
        }
    }

    fun addLiveSession(
        courseId: Int,
        title: String,
        platform: LivePlatform,
        scheduleLabel: String,
        meetingUrl: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.addLiveSession(currentUser, courseId, title, platform, scheduleLabel, meetingUrl, notes).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Live study session published.")) }
                    onSuccess()
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to publish live session.", isError = true))
                    }
                }
            )
        }
    }

    fun deleteLiveSession(sessionId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.deleteLiveSession(currentUser, sessionId).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            activeStudySession = if (state.activeStudySession?.id == sessionId) null else state.activeStudySession,
                            studyMessages = if (state.activeStudySession?.id == sessionId) emptyList() else state.studyMessages,
                            notice = NoticeBanner("Live session removed.")
                        )
                    }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to remove session.", isError = true))
                    }
                }
            )
        }
    }

    fun openStudyRoom(session: LiveSessionItem) {
        _uiState.update { current ->
            val updatedStack = if (current.route == NavRoute.STUDY_ROOM) current.backStack
            else current.backStack + current.route
            current.copy(
                activeStudySession = session,
                studyMessages = emptyList(),
                route = NavRoute.STUDY_ROOM,
                backStack = updatedStack,
                notice = null
            )
        }
        viewModelScope.launch {
            val msgs = repo.getStudyMessages(session.id)
            _uiState.update { state ->
                if (state.activeStudySession?.id == session.id) {
                    state.copy(studyMessages = msgs)
                } else state
            }
        }
    }

    fun sendStudyMessage(
        body: String,
        mediaUrl: String,
        voiceNotePath: String? = null,
        voiceNoteDurationSec: Int? = null,
        onSuccess: () -> Unit
    ) {
        val currentUser = _uiState.value.user ?: return
        val session = _uiState.value.activeStudySession ?: return
        viewModelScope.launch {
            repo.postStudyMessage(
                user = currentUser,
                sessionId = session.id,
                courseId = session.courseId,
                bodyRaw = body,
                mediaUrlRaw = mediaUrl,
                voiceNotePathRaw = voiceNotePath,
                voiceNoteDurationSec = voiceNoteDurationSec
            ).fold(
                onSuccess = {
                    val msgs = repo.getStudyMessages(session.id)
                    _uiState.update { state ->
                        if (state.activeStudySession?.id == session.id) {
                            state.copy(studyMessages = msgs, notice = null)
                        } else state
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to send message.", isError = true))
                    }
                }
            )
        }
    }

    fun approveEnrollment(enrollmentId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.setEnrollmentStatus(currentUser, enrollmentId, EnrollmentStatus.ACTIVE).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Student enrollment approved and unlocked.")) }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to approve enrollment.", isError = true))
                    }
                }
            )
        }
    }

    fun suspendEnrollment(enrollmentId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.setEnrollmentStatus(currentUser, enrollmentId, EnrollmentStatus.PENDING_PAYMENT).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Enrollment moved back to pending.")) }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to update enrollment.", isError = true))
                    }
                }
            )
        }
    }

    fun removeEnrollment(enrollmentId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.removeEnrollment(currentUser, enrollmentId).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Student enrollment removed.")) }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to remove enrollment.", isError = true))
                    }
                }
            )
        }
    }

    fun removeStudent(userId: Int) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            repo.removeStudent(currentUser, userId).fold(
                onSuccess = {
                    _uiState.update { it.copy(notice = NoticeBanner("Account and related records removed.")) }
                    refreshPortalData()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(notice = NoticeBanner(err.message ?: "Unable to remove account.", isError = true))
                    }
                }
            )
        }
    }
}
