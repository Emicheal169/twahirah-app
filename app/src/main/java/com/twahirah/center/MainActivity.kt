package com.twahirah.center

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.twahirah.center.model.EnrollmentStatus
import com.twahirah.center.model.NavRoute
import com.twahirah.center.model.PaymentStatus
import com.twahirah.center.ui.PortalViewModel
import com.twahirah.center.ui.screens.AddLessonScreen
import com.twahirah.center.ui.screens.AdminEnrollmentsScreen
import com.twahirah.center.ui.screens.AdminPaymentsScreen
import com.twahirah.center.ui.screens.AdminUsersScreen
import com.twahirah.center.ui.screens.AttendanceScreen
import com.twahirah.center.ui.screens.AuthScreen
import com.twahirah.center.ui.screens.ClassroomScreen
import com.twahirah.center.ui.screens.CoursesScreen
import com.twahirah.center.ui.screens.DashboardScreen
import com.twahirah.center.ui.screens.DuasScreen
import com.twahirah.center.ui.screens.FeedbackScreen
import com.twahirah.center.ui.screens.InAppStudyRoomScreen
import com.twahirah.center.ui.screens.IslamicCalendarScreen
import com.twahirah.center.ui.screens.IslamicToolsScreen
import com.twahirah.center.ui.screens.LiveStudyScreen
import com.twahirah.center.ui.screens.PaymentsScreen
import com.twahirah.center.ui.screens.PortalShell
import com.twahirah.center.ui.screens.PrayerTimesScreen
import com.twahirah.center.ui.screens.QiblaFinderScreen
import com.twahirah.center.ui.screens.QuranReaderScreen
import com.twahirah.center.ui.theme.CanvasBg
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.TwahirahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TwahirahTheme {
                val vm: PortalViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()

                if (state.initialLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CanvasBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = "Twahirah Islamic Center",
                                tint = EmeraldBrand,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Loading Twahirah Islamic Center...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                    }
                    return@TwahirahTheme
                }

                val currentUser = state.user
                if (currentUser == null) {
                    AuthScreen(
                        setupStatus = state.setupStatus,
                        courses = state.courses,
                        busy = state.authBusy,
                        error = state.authError,
                        shouldAttemptAutoSignIn = state.shouldAttemptAutoSignIn,
                        onMarkAutoSignInAttempted = vm::markAutoSignInAttempted,
                        onClearError = vm::clearAuthError,
                        onSetBusy = vm::setAuthBusy,
                        onSetError = vm::setAuthError,
                        onGoogleAuthSuccess = vm::signInWithGoogle,
                        onLogin = vm::login,
                        onRegister = vm::register,
                        onClaimAdmin = vm::claimAdmin
                    )
                    return@TwahirahTheme
                }

                if (state.route != NavRoute.DASHBOARD &&
                    state.route != NavRoute.CLASSROOM &&
                    state.route != NavRoute.STUDY_ROOM
                ) {
                    BackHandler { vm.navigateBack() }
                }

                PortalShell(
                    user = currentUser,
                    activeRoute = state.route,
                    portalError = state.portalError,
                    notice = state.notice,
                    onDismissNotice = vm::clearNotice,
                    onRetryError = vm::refreshPortalData,
                    onNavigate = vm::navigate,
                    onLogout = vm::logout
                ) {
                    when (state.route) {
                        NavRoute.DASHBOARD -> DashboardScreen(
                            user = currentUser,
                            enrollments = state.enrollments,
                            announcements = state.announcements,
                            attendanceSummary = state.attendanceSummary,
                            pendingEnrollmentsCount = state.adminEnrollments.count { it.status == EnrollmentStatus.PENDING_PAYMENT },
                            pendingPaymentsCount = state.adminPayments.count { it.status == PaymentStatus.PENDING },
                            activeEnrollmentsCount = state.adminEnrollments.count { it.status == EnrollmentStatus.ACTIVE },
                            teachersCount = state.teacherActivity.size,
                            studentAttendance = state.recentStaffAttendance,
                            teachers = state.teacherActivity,
                            onNavigate = vm::navigate,
                            onOpenClassroom = vm::openClassroom,
                            onPostAnnouncement = vm::postAnnouncement
                        )
                        NavRoute.COURSES -> CoursesScreen(
                            courses = state.courses,
                            enrollments = state.enrollments,
                            onEnroll = vm::enroll,
                            onOpenClassroom = vm::openClassroom,
                            onGoToPayments = vm::goToPayments
                        )
                        NavRoute.LIVE_CLASSES -> LiveStudyScreen(
                            user = currentUser,
                            courses = state.courses,
                            sessions = state.liveSessions,
                            onAddSession = vm::addLiveSession,
                            onDeleteSession = vm::deleteLiveSession,
                            onOpenStudyRoom = vm::openStudyRoom,
                            onGoToPayments = vm::goToPayments
                        )
                        NavRoute.STUDY_ROOM -> {
                            val session = state.activeStudySession
                            if (session != null) {
                                InAppStudyRoomScreen(
                                    user = currentUser,
                                    session = session,
                                    messages = state.studyMessages,
                                    onBack = { vm.navigate(NavRoute.LIVE_CLASSES) },
                                    onSendMessage = vm::sendStudyMessage
                                )
                            } else {
                                LiveStudyScreen(
                                    user = currentUser,
                                    courses = state.courses,
                                    sessions = state.liveSessions,
                                    onAddSession = vm::addLiveSession,
                                    onDeleteSession = vm::deleteLiveSession,
                                    onOpenStudyRoom = vm::openStudyRoom,
                                    onGoToPayments = vm::goToPayments
                                )
                            }
                        }
                        NavRoute.CLASSROOM -> ClassroomScreen(
                            curriculum = state.curriculum,
                            loading = state.curriculumLoading,
                            onBack = { vm.navigate(NavRoute.DASHBOARD) },
                            onGoToPayments = vm::goToPayments,
                            onToggleComplete = vm::toggleLessonComplete
                        )
                        NavRoute.ATTENDANCE -> AttendanceScreen(
                            user = currentUser,
                            myRecords = state.myAttendance,
                            summary = state.attendanceSummary,
                            roster = state.roster,
                            recentStaff = state.recentStaffAttendance,
                            onMarkAttendance = vm::markAttendance
                        )
                        NavRoute.PAYMENTS -> PaymentsScreen(
                            user = currentUser,
                            courses = state.courses,
                            payments = state.myPayments,
                            initialCourseId = state.paymentCourseId,
                            onSubmitPayment = vm::submitPayment
                        )
                        NavRoute.FEEDBACK -> FeedbackScreen(
                            user = currentUser,
                            courses = state.courses,
                            items = state.feedbackItems,
                            onSubmitFeedback = vm::submitFeedback,
                            onReplyFeedback = vm::replyFeedback
                        )
                        NavRoute.ISLAMIC_TOOLS -> IslamicToolsScreen(
                            onNavigate = vm::navigate
                        )
                        NavRoute.PRAYER_TIMES -> PrayerTimesScreen()
                        NavRoute.QURAN -> QuranReaderScreen()
                        NavRoute.QIBLA -> QiblaFinderScreen()
                        NavRoute.ISLAMIC_CALENDAR -> IslamicCalendarScreen()
                        NavRoute.DUAS -> DuasScreen()
                        NavRoute.ADMIN_ENROLLMENTS -> AdminEnrollmentsScreen(
                            enrollments = state.adminEnrollments,
                            teachers = state.teacherActivity,
                            onApproveEnrollment = vm::approveEnrollment,
                            onSuspendEnrollment = vm::suspendEnrollment,
                            onRemoveEnrollment = vm::removeEnrollment
                        )
                        NavRoute.ADMIN_PAYMENTS -> AdminPaymentsScreen(
                            payments = state.adminPayments,
                            onDecision = vm::verifyPayment
                        )
                        NavRoute.ADMIN_ADD_LESSON -> AddLessonScreen(
                            courses = state.courses,
                            onAddLesson = vm::addLesson
                        )
                        NavRoute.ADMIN_USERS -> AdminUsersScreen(
                            users = state.allUsers,
                            onCreateUser = vm::createUser,
                            onRemoveUser = vm::removeStudent
                        )
                    }
                }
            }
        }
    }
}
