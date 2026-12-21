import { useMemo, useState } from 'react';
import { ArrowRight, Search } from 'lucide-react';
import { api, formatUgx } from '../lib/api';
import type { Course, EnrollmentItem } from '../types';
import { MediaImage } from './MediaImage';

interface CoursesViewProps {
  courses: Course[];
  enrollments: EnrollmentItem[];
  onOpenClassroom: (courseId: number) => void;
  onGoToPayments: (courseId: number) => void;
  onRefresh: () => Promise<void>;
}

const CATEGORIES = [
  'All',
  'Quran & Tajweed',
  'Arabic Language',
  'Fiqh & Aqeedah',
  'Seerah & History',
];

export function CoursesView({
  courses,
  enrollments,
  onOpenClassroom,
  onGoToPayments,
  onRefresh,
}: CoursesViewProps) {
  const [category, setCategory] = useState('All');
  const [query, setQuery] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);

  const enrollmentMap = useMemo(
    () => new Map(enrollments.map((e) => [e.course_id, e])),
    [enrollments]
  );

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return courses.filter((c) => {
      const catMatch = category === 'All' || c.category === category;
      const textMatch =
        !q ||
        c.title.toLowerCase().includes(q) ||
        c.instructor_name.toLowerCase().includes(q) ||
        c.description.toLowerCase().includes(q);
      return catMatch && textMatch;
    });
  }, [courses, category, query]);

  async function handleEnroll(course: Course) {
    setBusyId(course.id);
    setNotice(null);
    try {
      const res = await api.post<{ message: string; enrollment: { status: string } }>(
        `/courses/${course.id}/enroll`,
        {}
      );
      await onRefresh();
      setNotice({ text: res.message });
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to enroll in this course.',
        isError: true,
      });
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
            Course Catalog
          </h1>
          <p className="text-sm text-[#50615A] mt-1">
            Enroll in structured courses with live sessions, guided audio/video lessons, and Arabic
            study notes.
          </p>
        </div>

        <div className="relative w-full md:w-72 shrink-0">
          <Search className="w-4 h-4 text-[#50615A] absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search courses or teachers..."
            aria-label="Search courses"
            className="w-full h-10 pl-9 pr-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
          />
        </div>
      </div>

      {/* Category segmented filter bar */}
      <div className="flex items-center gap-1 p-1 bg-[#EAEFEA] rounded-lg overflow-x-auto max-w-full w-fit">
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            type="button"
            onClick={() => setCategory(cat)}
            className={`px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              category === cat
                ? 'bg-white text-[#14201C] shadow-xs'
                : 'text-[#50615A] hover:text-[#14201C]'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {notice && (
        <div
          role={notice.isError ? 'alert' : 'status'}
          className={`px-4 py-3 text-sm rounded-lg border ${
            notice.isError
              ? 'bg-[#FDF2F2] text-[#8F2424] border-[#F2CCCC]'
              : 'bg-[#EDF5F1] text-[#0F6B4E] border-[#CFE2D8]'
          }`}
        >
          {notice.text}
        </div>
      )}

      {filtered.length === 0 ? (
        <div className="bg-white border border-[#E1E6E0] rounded-xl p-10 text-center">
          <p className="text-sm text-[#50615A] mb-3">
            No courses match your current search or category filter.
          </p>
          <button
            type="button"
            onClick={() => {
              setCategory('All');
              setQuery('');
            }}
            className="text-sm font-medium text-[#0F6B4E] hover:underline cursor-pointer"
          >
            Reset filters
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {filtered.map((course) => {
            const enr = enrollmentMap.get(course.id);
            return (
              <article
                key={course.id}
                className="bg-white border border-[#E1E6E0] rounded-xl overflow-hidden flex flex-col"
              >
                <div className="aspect-[16/9] w-full bg-[#EDF5F1]">
                  <MediaImage
                    src={course.image_url}
                    alt={course.title}
                    fallbackTitle={course.title}
                    className="w-full h-full object-cover"
                  />
                </div>
                <div className="p-6 flex flex-col flex-1">
                  <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs text-[#50615A] mb-2 tabular-nums">
                    <span>{course.category}</span>
                    <span aria-hidden="true">·</span>
                    <span>{course.level}</span>
                    <span aria-hidden="true">·</span>
                    <span>{course.lesson_count} lessons</span>
                    <span aria-hidden="true">·</span>
                    <span>{course.duration_weeks} weeks</span>
                  </div>

                  <h2 className="text-xl font-semibold text-[#14201C] mb-2 leading-snug">
                    {course.title}
                  </h2>
                  <p className="text-sm text-[#50615A] leading-relaxed mb-4 flex-1">
                    {course.description}
                  </p>

                  <div className="text-xs text-[#50615A] mb-5">
                    <span className="font-medium text-[#14201C]">{course.instructor_name}</span>
                    <span aria-hidden="true"> · </span>
                    <span>{course.schedule_label}</span>
                  </div>

                  <div className="pt-4 border-t border-[#E1E6E0] flex flex-wrap items-center justify-between gap-3">
                    <span className="font-mono text-sm font-medium tabular-nums text-[#0F6B4E]">
                      {formatUgx(course.fee_ugx)}
                    </span>

                    <div className="flex items-center gap-2">
                      {!enr ? (
                        <button
                          type="button"
                          disabled={busyId === course.id}
                          onClick={() => handleEnroll(course)}
                          className="inline-flex items-center gap-1.5 px-4 py-2 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] disabled:opacity-60 rounded-lg transition-colors whitespace-nowrap cursor-pointer"
                        >
                          {busyId === course.id ? 'Enrolling...' : 'Enroll Now'}
                        </button>
                      ) : enr.status === 'pending_payment' ? (
                        <>
                          <button
                            type="button"
                            onClick={() => onOpenClassroom(course.id)}
                            className="px-3.5 py-2 text-xs font-medium text-[#14201C] bg-[#F2F4F1] hover:bg-[#E5E9E4] rounded-lg transition-colors whitespace-nowrap cursor-pointer"
                          >
                            Preview Lesson 1
                          </button>
                          <button
                            type="button"
                            onClick={() => onGoToPayments(course.id)}
                            className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors whitespace-nowrap cursor-pointer"
                          >
                            Pay via MoMo
                          </button>
                        </>
                      ) : (
                        <button
                          type="button"
                          onClick={() => onOpenClassroom(course.id)}
                          className="inline-flex items-center gap-1.5 px-4 py-2 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors whitespace-nowrap cursor-pointer"
                        >
                          Open Classroom
                          <ArrowRight className="w-4 h-4" />
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}
