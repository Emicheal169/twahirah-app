import { useState, type FormEvent } from 'react';
import {
  ArrowRight,
  CalendarCheck,
  Library,
  Plus,
  Wallet,
  X,
} from 'lucide-react';
import { api, formatDate } from '../lib/api';
import type {
  Announcement,
  AttendanceSummary,
  EnrollmentItem,
  NavRoute,
  UserProfile,
} from '../types';
import { MediaImage } from './MediaImage';

const HERO_BANNER = '/src/assets/images/hero_twahirah_courtyard_1797845151189.jpg';

interface DashboardViewProps {
  user: UserProfile;
  enrollments: EnrollmentItem[];
  announcements: Announcement[];
  attendanceSummary: AttendanceSummary | null;
  onNavigate: (route: NavRoute) => void;
  onOpenClassroom: (courseId: number) => void;
  onRefresh: () => void;
}

export function DashboardView({
  user,
  enrollments,
  announcements,
  attendanceSummary,
  onNavigate,
  onOpenClassroom,
  onRefresh,
}: DashboardViewProps) {
  const [composeOpen, setComposeOpen] = useState(false);
  const [annTitle, setAnnTitle] = useState('');
  const [annCategory, setAnnCategory] = useState('Academic Calendar');
  const [annBody, setAnnBody] = useState('');
  const [posting, setPosting] = useState(false);
  const [postError, setPostError] = useState<string | null>(null);

  const isStaff = user.role === 'admin' || user.role === 'teacher';

  async function handlePostAnnouncement(e: FormEvent) {
    e.preventDefault();
    setPostError(null);
    setPosting(true);
    try {
      await api.post('/community/announcements', {
        title: annTitle.trim(),
        category: annCategory,
        body: annBody.trim(),
      });
      setAnnTitle('');
      setAnnBody('');
      setComposeOpen(false);
      onRefresh();
    } catch (err) {
      setPostError(err instanceof Error ? err.message : 'Unable to post announcement.');
    } finally {
      setPosting(false);
    }
  }

  return (
    <div className="space-y-8">
      {/* Greeting Banner */}
      <section className="relative rounded-2xl overflow-hidden bg-[#0F6B4E] text-white min-h-[188px] flex items-end">
        <MediaImage
          src={HERO_BANNER}
          alt="Twahirah Islamic Center courtyard"
          className="absolute inset-0 w-full h-full object-cover"
        />
        <div
          className="absolute inset-0 bg-gradient-to-r from-[#0C2E23]/92 via-[#0C2E23]/72 to-[#0C2E23]/30"
          aria-hidden="true"
        />
        <div className="relative z-10 w-full p-6 sm:p-8 flex flex-col md:flex-row md:items-end justify-between gap-6">
          <div className="max-w-xl">
            <p className="text-xs font-mono tabular-nums text-white/80 mb-2">
              {user.student_code} · {user.role.charAt(0).toUpperCase() + user.role.slice(1)} Portal
            </p>
            <h1 className="text-2xl sm:text-3xl font-semibold tracking-tight leading-snug mb-1.5">
              Assalamu Alaikum, {user.full_name}
            </h1>
            <p className="text-sm text-white/85">
              Continue your active lessons, check class attendance, and review center notices.
            </p>
          </div>

          <button
            type="button"
            onClick={() => onNavigate('courses')}
            className="inline-flex items-center justify-center gap-2 px-5 py-2.5 bg-white text-[#0F6B4E] hover:bg-[#EDF5F1] text-sm font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            Explore Courses
            <ArrowRight className="w-4 h-4" />
          </button>
        </div>
      </section>

      {/* Quick Actions */}
      <section className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <button
          type="button"
          onClick={() => onNavigate('courses')}
          className="flex items-center justify-between p-4 bg-white border border-[#E1E6E0] hover:border-[#0F6B4E]/45 rounded-xl text-left transition-colors cursor-pointer group"
        >
          <div>
            <div className="text-sm font-semibold text-[#14201C] group-hover:text-[#0F6B4E] transition-colors">
              All Courses
            </div>
            <div className="text-xs text-[#50615A] mt-0.5 tabular-nums">
              {enrollments.length} enrolled
            </div>
          </div>
          <Library className="w-5 h-5 text-[#0F6B4E] shrink-0" strokeWidth={1.7} />
        </button>

        <button
          type="button"
          onClick={() => onNavigate('payments')}
          className="flex items-center justify-between p-4 bg-white border border-[#E1E6E0] hover:border-[#0F6B4E]/45 rounded-xl text-left transition-colors cursor-pointer group"
        >
          <div>
            <div className="text-sm font-semibold text-[#14201C] group-hover:text-[#0F6B4E] transition-colors">
              Submit MoMo
            </div>
            <div className="text-xs text-[#50615A] mt-0.5">MTN &amp; Airtel receipts</div>
          </div>
          <Wallet className="w-5 h-5 text-[#0F6B4E] shrink-0" strokeWidth={1.7} />
        </button>

        <button
          type="button"
          onClick={() => onNavigate('attendance')}
          className="flex items-center justify-between p-4 bg-white border border-[#E1E6E0] hover:border-[#0F6B4E]/45 rounded-xl text-left transition-colors cursor-pointer group"
        >
          <div>
            <div className="text-sm font-semibold text-[#14201C] group-hover:text-[#0F6B4E] transition-colors">
              Attendance
            </div>
            <div className="text-xs text-[#50615A] mt-0.5 tabular-nums">
              {attendanceSummary && attendanceSummary.total > 0
                ? `${attendanceSummary.present} present of ${attendanceSummary.total}`
                : 'View session log'}
            </div>
          </div>
          <CalendarCheck className="w-5 h-5 text-[#0F6B4E] shrink-0" strokeWidth={1.7} />
        </button>
      </section>

      {/* Main content split: My Learning + Announcements */}
      <div className="grid grid-cols-1 xl:grid-cols-12 gap-8 items-start">
        <section className="xl:col-span-7 space-y-4">
          <div className="flex items-center justify-between gap-4">
            <h2 className="text-xl font-semibold text-[#14201C]">My Learning</h2>
            <button
              type="button"
              onClick={() => onNavigate('courses')}
              className="text-sm font-medium text-[#0F6B4E] hover:underline whitespace-nowrap shrink-0 cursor-pointer"
            >
              Browse catalog
            </button>
          </div>

          {enrollments.length === 0 ? (
            <div className="bg-white border border-[#E1E6E0] rounded-xl p-8 text-center">
              <p className="text-sm text-[#50615A] mb-4">
                You are not enrolled in any courses yet. Browse the catalog to begin learning.
              </p>
              <button
                type="button"
                onClick={() => onNavigate('courses')}
                className="px-4 py-2 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors cursor-pointer"
              >
                Browse All Courses
              </button>
            </div>
          ) : (
            <div className="space-y-4">
              {enrollments.map((item) => (
                <article
                  key={item.id}
                  className="bg-white border border-[#E1E6E0] rounded-xl overflow-hidden grid grid-cols-1 sm:grid-cols-12 items-stretch"
                >
                  <div className="sm:col-span-4 aspect-[16/10] sm:aspect-auto bg-[#EDF5F1]">
                    <MediaImage
                      src={item.image_url}
                      alt={item.title}
                      fallbackTitle={item.title}
                      className="w-full h-full object-cover"
                    />
                  </div>
                  <div className="sm:col-span-8 p-5 flex flex-col justify-between gap-4">
                    <div>
                      <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs text-[#50615A] mb-1.5">
                        <span>{item.category}</span>
                        <span aria-hidden="true">·</span>
                        <span>
                          {item.status === 'active' ? 'Active access' : 'Awaiting MoMo verification'}
                        </span>
                      </div>
                      <h3 className="text-lg font-semibold text-[#14201C] leading-snug mb-1">
                        {item.title}
                      </h3>
                      <p className="text-xs text-[#50615A]">{item.instructor_name}</p>
                    </div>

                    <div className="space-y-2.5">
                      <div>
                        <div className="flex items-center justify-between text-xs text-[#50615A] mb-1.5 tabular-nums">
                          <span>
                            {item.completed_count} of {item.lesson_count} lessons completed
                          </span>
                          <span className="font-mono font-medium text-[#14201C]">
                            {item.progress_pct}%
                          </span>
                        </div>
                        <div className="h-1.5 w-full bg-[#EDF1EC] rounded-full overflow-hidden">
                          <div
                            className="h-full bg-[#0F6B4E] rounded-full transition-transform origin-left"
                            style={{ transform: `scaleX(${Math.max(0, Math.min(1, item.progress_pct / 100))})` }}
                          />
                        </div>
                      </div>

                      <div className="flex items-center justify-between gap-3 pt-1">
                        <span className="text-xs text-[#50615A] truncate">
                          {item.next_lesson_title ? `Next: ${item.next_lesson_title}` : 'Open syllabus'}
                        </span>
                        <button
                          type="button"
                          onClick={() => onOpenClassroom(item.course_id)}
                          className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                        >
                          Open Classroom
                          <ArrowRight className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>

        {/* Announcements */}
        <section className="xl:col-span-5 space-y-4">
          <div className="flex items-center justify-between gap-4">
            <h2 className="text-xl font-semibold text-[#14201C]">Center Announcements</h2>
            {isStaff && (
              <button
                type="button"
                onClick={() => setComposeOpen((prev) => !prev)}
                className="inline-flex items-center gap-1.5 text-sm font-medium text-[#0F6B4E] hover:underline whitespace-nowrap shrink-0 cursor-pointer"
              >
                {composeOpen ? <X className="w-4 h-4" /> : <Plus className="w-4 h-4" />}
                {composeOpen ? 'Cancel' : 'Post notice'}
              </button>
            )}
          </div>

          {composeOpen && isStaff && (
            <form
              onSubmit={handlePostAnnouncement}
              className="bg-white border border-[#E1E6E0] rounded-xl p-5 space-y-3"
            >
              {postError && (
                <p className="text-xs text-[#8F2424] bg-[#FDF2F2] px-3 py-2 rounded-lg">
                  {postError}
                </p>
              )}
              <input
                type="text"
                required
                value={annTitle}
                onChange={(e) => setAnnTitle(e.target.value)}
                placeholder="Announcement title"
                className="w-full h-10 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
              />
              <select
                value={annCategory}
                onChange={(e) => setAnnCategory(e.target.value)}
                className="w-full h-10 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
              >
                <option>Academic Calendar</option>
                <option>Payments</option>
                <option>Community</option>
                <option>Class Schedule</option>
              </select>
              <textarea
                required
                rows={3}
                value={annBody}
                onChange={(e) => setAnnBody(e.target.value)}
                placeholder="Share a clear message for students..."
                className="w-full p-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
              />
              <div className="flex justify-end">
                <button
                  type="submit"
                  disabled={posting}
                  className="px-4 py-2 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors cursor-pointer disabled:opacity-60"
                >
                  {posting ? 'Publishing...' : 'Publish Announcement'}
                </button>
              </div>
            </form>
          )}

          <div className="bg-white border border-[#E1E6E0] rounded-xl divide-y divide-[#E1E6E0]">
            {announcements.length === 0 ? (
              <p className="p-6 text-sm text-[#50615A]">No announcements posted yet.</p>
            ) : (
              announcements.map((a) => (
                <article key={a.id} className="p-5">
                  <div className="flex flex-wrap items-center gap-x-2 gap-y-0.5 text-xs text-[#50615A] mb-1.5 tabular-nums">
                    <span>{a.category}</span>
                    <span aria-hidden="true">·</span>
                    <span>{formatDate(a.created_at)}</span>
                  </div>
                  <h3 className="text-base font-semibold text-[#14201C] mb-1.5 font-sans">
                    {a.title}
                  </h3>
                  <p className="text-sm text-[#50615A] leading-relaxed mb-2">{a.body}</p>
                  <p className="text-xs text-[#50615A]">{a.author_name}</p>
                </article>
              ))
            )}
          </div>
        </section>
      </div>
    </div>
  );
}
