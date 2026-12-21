/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useCallback, useEffect, useState } from 'react';
import { BookOpen, Menu } from 'lucide-react';
import { api, setAuthToken } from './lib/api';
import type {
  Announcement,
  AttendanceSummary,
  Course,
  EnrollmentItem,
  NavRoute,
  SetupStatus,
  UserProfile,
} from './types';
import { AuthView } from './components/AuthView';
import { Sidebar } from './components/Sidebar';
import { DashboardView } from './components/DashboardView';
import { CoursesView } from './components/CoursesView';
import { ClassroomView } from './components/ClassroomView';
import { AttendanceView } from './components/AttendanceView';
import { PaymentsView } from './components/PaymentsView';
import { FeedbackView } from './components/FeedbackView';
import {
  AddLessonView,
  AdminPaymentsView,
  AdminUsersView,
} from './components/AdminStudioViews';

export default function App() {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [setupStatus, setSetupStatus] = useState<SetupStatus | null>(null);
  const [courses, setCourses] = useState<Course[]>([]);
  const [enrollments, setEnrollments] = useState<EnrollmentItem[]>([]);
  const [announcements, setAnnouncements] = useState<Announcement[]>([]);
  const [attendanceSummary, setAttendanceSummary] = useState<AttendanceSummary | null>(null);

  const [route, setRoute] = useState<NavRoute>('dashboard');
  const [classroomCourseId, setClassroomCourseId] = useState<number>(1);
  const [paymentCourseId, setPaymentCourseId] = useState<number | null>(null);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [initialLoading, setInitialLoading] = useState(true);
  const [portalLoading, setPortalLoading] = useState(false);
  const [portalError, setPortalError] = useState<string | null>(null);

  const loadPublicData = useCallback(async () => {
    try {
      const [statusRes, coursesRes] = await Promise.all([
        api.get<SetupStatus>('/auth/setup-status'),
        api.get<{ courses: Course[] }>('/courses'),
      ]);
      setSetupStatus(statusRes);
      setCourses(coursesRes.courses);
    } catch {
      // Allow UI to render gracefully even if initial call is slow
    } finally {
      setInitialLoading(false);
    }
  }, []);

  const loadPortalData = useCallback(async () => {
    setPortalLoading(true);
    setPortalError(null);
    try {
      const [coursesRes, enrollRes, annRes, attRes] = await Promise.all([
        api.get<{ courses: Course[] }>('/courses'),
        api.get<{ enrollments: EnrollmentItem[] }>('/courses/my-enrollments'),
        api.get<{ announcements: Announcement[] }>('/community/announcements'),
        api.get<{ summary: AttendanceSummary }>('/attendance/my'),
      ]);
      setCourses(coursesRes.courses);
      setEnrollments(enrollRes.enrollments);
      setAnnouncements(annRes.announcements);
      setAttendanceSummary(attRes.summary);
    } catch (err) {
      setPortalError(err instanceof Error ? err.message : 'Unable to refresh portal data.');
    } finally {
      setPortalLoading(false);
    }
  }, []);

  useEffect(() => {
    loadPublicData();
  }, [loadPublicData]);

  useEffect(() => {
    if (user) {
      loadPortalData();
    }
  }, [user, loadPortalData]);

  function handleLogout() {
    setAuthToken(null);
    setUser(null);
    setEnrollments([]);
    setAnnouncements([]);
    setAttendanceSummary(null);
    setRoute('dashboard');
    loadPublicData();
  }

  function handleOpenClassroom(courseId: number) {
    setClassroomCourseId(courseId);
    setRoute('classroom');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function handleGoToPayments(courseId: number) {
    setPaymentCourseId(courseId);
    setRoute('payments');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function handleNavigate(next: NavRoute) {
    setRoute(next);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  if (initialLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#F6F7F4]">
        <div className="text-center space-y-3">
          <BookOpen className="w-7 h-7 text-[#0F6B4E] mx-auto" strokeWidth={1.6} />
          <p className="text-sm text-[#50615A]">Loading Twahirah Islamic Center...</p>
        </div>
      </div>
    );
  }

  if (!user) {
    return (
      <AuthView
        setupStatus={setupStatus}
        courses={courses}
        onAuthenticated={(profile) => {
          setUser(profile);
          setRoute('dashboard');
        }}
        onRefreshSetupStatus={loadPublicData}
      />
    );
  }

  const routeTitles: Record<NavRoute, string> = {
    dashboard: 'Dashboard',
    courses: 'All Courses',
    classroom: 'Classroom',
    attendance: 'Attendance',
    payments: 'Mobile Money',
    feedback: 'Teacher Feedback',
    admin_payments: 'Verify MoMo',
    admin_add_lesson: 'Add Lesson',
    admin_users: 'Accounts',
  };

  return (
    <div className="min-h-screen flex bg-[#F6F7F4] text-[#14201C]">
      <Sidebar
        user={user}
        activeRoute={route}
        onNavigate={handleNavigate}
        onLogout={handleLogout}
        mobileOpen={mobileMenuOpen}
        onCloseMobile={() => setMobileMenuOpen(false)}
      />

      <div className="flex-1 min-w-0 flex flex-col">
        {/* Compact mobile top bar */}
        <header className="lg:hidden sticky top-0 z-30 h-14 px-4 bg-white border-b border-[#E1E6E0] flex items-center justify-between gap-4 no-print">
          <button
            type="button"
            onClick={() => setMobileMenuOpen(true)}
            aria-label="Open menu"
            className="p-2 -ml-2 text-[#14201C] hover:bg-[#F6F7F4] rounded-lg cursor-pointer"
          >
            <Menu className="w-5 h-5" />
          </button>
          <span className="font-display text-base font-semibold text-[#14201C] truncate">
            {routeTitles[route]}
          </span>
          <span className="text-xs font-mono tabular-nums text-[#50615A] shrink-0">
            {user.student_code}
          </span>
        </header>

        <main className="flex-1 w-full max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-10 py-6 sm:py-8 lg:py-10">
          {portalError && (
            <div
              role="alert"
              className="mb-6 px-4 py-3 text-sm text-[#8F2424] bg-[#FDF2F2] border border-[#F2CCCC] rounded-lg flex items-center justify-between gap-4"
            >
              <span>{portalError}</span>
              <button
                type="button"
                onClick={loadPortalData}
                className="text-xs font-medium underline cursor-pointer shrink-0"
              >
                Retry
              </button>
            </div>
          )}

          {portalLoading && route === 'dashboard' && enrollments.length === 0 ? (
            <div className="bg-white border border-[#E1E6E0] rounded-xl p-10 text-center text-sm text-[#50615A]">
              Loading your dashboard...
            </div>
          ) : (
            <>
              {route === 'dashboard' && (
                <DashboardView
                  user={user}
                  enrollments={enrollments}
                  announcements={announcements}
                  attendanceSummary={attendanceSummary}
                  onNavigate={handleNavigate}
                  onOpenClassroom={handleOpenClassroom}
                  onRefresh={loadPortalData}
                />
              )}

              {route === 'courses' && (
                <CoursesView
                  courses={courses}
                  enrollments={enrollments}
                  onOpenClassroom={handleOpenClassroom}
                  onGoToPayments={handleGoToPayments}
                  onRefresh={loadPortalData}
                />
              )}

              {route === 'classroom' && (
                <ClassroomView
                  courseId={classroomCourseId}
                  onBack={() => handleNavigate('dashboard')}
                  onGoToPayments={handleGoToPayments}
                  onProgressChanged={loadPortalData}
                />
              )}

              {route === 'attendance' && (
                <AttendanceView user={user} onRefreshParent={loadPortalData} />
              )}

              {route === 'payments' && (
                <PaymentsView
                  user={user}
                  courses={courses}
                  initialCourseId={paymentCourseId}
                  onRefreshParent={loadPortalData}
                />
              )}

              {route === 'feedback' && <FeedbackView user={user} courses={courses} />}

              {route === 'admin_payments' && user.role === 'admin' && (
                <AdminPaymentsView onRefreshParent={loadPortalData} />
              )}

              {route === 'admin_add_lesson' &&
                (user.role === 'admin' || user.role === 'teacher') && (
                  <AddLessonView
                    courses={courses}
                    onLessonAdded={async () => {
                      await loadPortalData();
                    }}
                  />
                )}

              {route === 'admin_users' && user.role === 'admin' && <AdminUsersView />}
            </>
          )}
        </main>
      </div>
    </div>
  );
}
