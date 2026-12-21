import { useCallback, useEffect, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  BookOpen,
  CheckCircle2,
  Circle,
  ExternalLink,
  Headphones,
  Lock,
  PlayCircle,
  Wallet,
} from 'lucide-react';
import { api, safeMediaUrl } from '../lib/api';
import type { Course, Lesson } from '../types';

interface ClassroomViewProps {
  courseId: number;
  onBack: () => void;
  onGoToPayments: (courseId: number) => void;
  onProgressChanged: () => void;
}

interface CurriculumPayload {
  course: Course;
  enrollment: { id: number; status: 'active' | 'pending_payment' } | null;
  has_full_access: boolean;
  lessons: Lesson[];
}

export function ClassroomView({
  courseId,
  onBack,
  onGoToPayments,
  onProgressChanged,
}: ClassroomViewProps) {
  const [data, setData] = useState<CurriculumPayload | null>(null);
  const [activeLessonId, setActiveLessonId] = useState<number | null>(null);
  const [playbackRate, setPlaybackRate] = useState(1);
  const [loading, setLoading] = useState(true);
  const [toggling, setToggling] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadCurriculum = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const payload = await api.get<CurriculumPayload>(`/courses/${courseId}/lessons`);
      setData(payload);
      setActiveLessonId((prev) =>
        prev && payload.lessons.some((l) => l.id === prev)
          ? prev
          : payload.lessons[0]?.id ?? null
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load classroom lessons.');
    } finally {
      setLoading(false);
    }
  }, [courseId]);

  useEffect(() => {
    loadCurriculum();
  }, [loadCurriculum]);

  const lessons = data?.lessons ?? [];
  const activeIndex = lessons.findIndex((l) => l.id === activeLessonId);
  const activeLesson = activeIndex >= 0 ? lessons[activeIndex] : null;
  const completedCount = lessons.filter((l) => l.completed).length;
  const progressPct = lessons.length > 0 ? Math.round((completedCount / lessons.length) * 100) : 0;

  async function handleToggleComplete(lesson: Lesson) {
    if (!lesson.unlocked) return;
    setToggling(true);
    try {
      const res = await api.post<{ completed: boolean }>(`/lessons/${lesson.id}/complete`, {
        completed: !lesson.completed,
      });
      setData((prev) => {
        if (!prev) return prev;
        return {
          ...prev,
          lessons: prev.lessons.map((l) =>
            l.id === lesson.id ? { ...l, completed: res.completed } : l
          ),
        };
      });
      onProgressChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update lesson status.');
    } finally {
      setToggling(false);
    }
  }

  function lessonIcon(type: Lesson['lesson_type']) {
    if (type === 'audio') return Headphones;
    if (type === 'video') return PlayCircle;
    return BookOpen;
  }

  if (loading) {
    return (
      <div className="bg-white border border-[#E1E6E0] rounded-xl p-10 text-center text-sm text-[#50615A]">
        Loading classroom curriculum...
      </div>
    );
  }

  if (error || !data) {
    return (
      <div className="bg-white border border-[#E1E6E0] rounded-xl p-8 space-y-4">
        <p className="text-sm text-[#8F2424]">{error || 'Course not found.'}</p>
        <button
          type="button"
          onClick={onBack}
          className="inline-flex items-center gap-2 text-sm font-medium text-[#0F6B4E] hover:underline cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" />
          Back to dashboard
        </button>
      </div>
    );
  }

  const safeUrl = safeMediaUrl(activeLesson?.media_url);

  return (
    <div className="space-y-6">
      {/* Header breadcrumb */}
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <button
            type="button"
            onClick={onBack}
            className="inline-flex items-center gap-1.5 text-xs font-medium text-[#50615A] hover:text-[#0F6B4E] mb-2 cursor-pointer"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            Back to Dashboard
          </button>
          <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
            {data.course.title}
          </h1>
          <p className="text-xs text-[#50615A] mt-1 tabular-nums">
            {data.course.instructor_name} · {data.course.schedule_label} · {completedCount} of{' '}
            {lessons.length} completed ({progressPct}%)
          </p>
        </div>

        {!data.has_full_access && (
          <button
            type="button"
            onClick={() => onGoToPayments(data.course.id)}
            className="inline-flex items-center gap-2 px-4 py-2.5 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Wallet className="w-4 h-4" />
            Submit MoMo to Unlock All Lessons
          </button>
        )}
      </div>

      {/* Two-column Classroom Layout */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Curriculum Syllabus */}
        <aside className="lg:col-span-4 bg-white border border-[#E1E6E0] rounded-xl overflow-hidden order-2 lg:order-1">
          <div className="px-5 py-4 border-b border-[#E1E6E0] flex items-center justify-between">
            <h2 className="text-sm font-semibold text-[#14201C] font-sans">Course Syllabus</h2>
            <span className="text-xs font-mono tabular-nums text-[#50615A]">
              {completedCount}/{lessons.length}
            </span>
          </div>
          <ul className="divide-y divide-[#E1E6E0]">
            {lessons.map((lesson) => {
              const Icon = lessonIcon(lesson.lesson_type);
              const selected = lesson.id === activeLesson?.id;
              return (
                <li key={lesson.id}>
                  <button
                    type="button"
                    onClick={() => setActiveLessonId(lesson.id)}
                    className={`w-full px-5 py-4 text-left flex items-start gap-3 transition-colors cursor-pointer ${
                      selected ? 'bg-[#EDF5F1]' : 'hover:bg-[#F6F7F4]'
                    }`}
                  >
                    <div className="mt-0.5 shrink-0">
                      {!lesson.unlocked ? (
                        <Lock className="w-4 h-4 text-[#87948E]" />
                      ) : lesson.completed ? (
                        <CheckCircle2 className="w-4 h-4 text-[#0F6B4E]" />
                      ) : (
                        <Circle className="w-4 h-4 text-[#B6C0BA]" />
                      )}
                    </div>
                    <div className="min-w-0 flex-1">
                      <div className="text-xs text-[#50615A] mb-0.5 tabular-nums flex items-center gap-1.5">
                        <span>Module {lesson.module_number}</span>
                        <span aria-hidden="true">·</span>
                        <Icon className="w-3 h-3" />
                        <span className="capitalize">{lesson.lesson_type}</span>
                        <span aria-hidden="true">·</span>
                        <span>{lesson.duration_minutes}m</span>
                      </div>
                      <div
                        className={`text-sm font-medium leading-snug ${
                          selected ? 'text-[#0F6B4E]' : 'text-[#14201C]'
                        }`}
                      >
                        {lesson.title}
                      </div>
                    </div>
                  </button>
                </li>
              );
            })}
          </ul>
        </aside>

        {/* Active Lesson Reader / Player */}
        <section className="lg:col-span-8 bg-white border border-[#E1E6E0] rounded-xl p-6 sm:p-8 space-y-6 order-1 lg:order-2">
          {!activeLesson ? (
            <p className="text-sm text-[#50615A]">No lessons have been published yet.</p>
          ) : !activeLesson.unlocked ? (
            <div className="py-10 text-center max-w-md mx-auto space-y-4">
              <div className="w-12 h-12 rounded-full bg-[#EDF5F1] text-[#0F6B4E] flex items-center justify-center mx-auto">
                <Lock className="w-5 h-5" />
              </div>
              <h2 className="text-xl font-semibold text-[#14201C]">{activeLesson.title}</h2>
              <p className="text-sm text-[#50615A] leading-relaxed">
                Preview access covers Module 1. Submit your MTN MoMo or Airtel Money tuition
                reference to unlock the remaining lessons and study guides.
              </p>
              <button
                type="button"
                onClick={() => onGoToPayments(data.course.id)}
                className="inline-flex items-center gap-2 px-5 py-2.5 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors cursor-pointer"
              >
                <Wallet className="w-4 h-4" />
                Submit Payment Reference
              </button>
            </div>
          ) : (
            <>
              <div className="space-y-2 border-b border-[#E1E6E0] pb-5">
                <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs text-[#50615A] tabular-nums">
                  <span>Module {activeLesson.module_number}</span>
                  <span aria-hidden="true">·</span>
                  <span className="capitalize">{activeLesson.lesson_type} lesson</span>
                  <span aria-hidden="true">·</span>
                  <span>{activeLesson.duration_minutes} minutes</span>
                  <span aria-hidden="true">·</span>
                  <span>{activeLesson.created_by_name}</span>
                </div>
                <h2 className="text-2xl font-semibold text-[#14201C] leading-tight">
                  {activeLesson.title}
                </h2>
              </div>

              {/* Media Player (when teacher supplied an http/https audio or video URL) */}
              {activeLesson.lesson_type === 'audio' && (
                <div className="bg-[#F6F7F4] border border-[#E1E6E0] rounded-xl p-5 space-y-3">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-2 text-sm font-medium text-[#14201C]">
                      <Headphones className="w-4 h-4 text-[#0F6B4E]" />
                      Audio Recitation &amp; Lecture
                    </div>
                    <div className="flex items-center gap-1 bg-white border border-[#E1E6E0] rounded-lg p-0.5">
                      {[0.75, 1, 1.25, 1.5].map((rate) => (
                        <button
                          key={rate}
                          type="button"
                          onClick={() => setPlaybackRate(rate)}
                          className={`px-2 py-1 text-xs font-mono tabular-nums rounded cursor-pointer ${
                            playbackRate === rate
                              ? 'bg-[#0F6B4E] text-white'
                              : 'text-[#50615A] hover:text-[#14201C]'
                          }`}
                        >
                          {rate}x
                        </button>
                      ))}
                    </div>
                  </div>
                  {safeUrl ? (
                    <audio
                      key={safeUrl}
                      controls
                      preload="metadata"
                      src={safeUrl}
                      ref={(el) => {
                        if (el) el.playbackRate = playbackRate;
                      }}
                      className="w-full"
                    />
                  ) : (
                    <p className="text-xs text-[#50615A] leading-relaxed">
                      Recorded audio notes are reviewed during the live {data.course.schedule_label}{' '}
                      session. Teachers can attach a direct MP3/stream link under Staff Tools → Add
                      Lesson.
                    </p>
                  )}
                </div>
              )}

              {activeLesson.lesson_type === 'video' && (
                <div className="bg-[#F6F7F4] border border-[#E1E6E0] rounded-xl p-5 space-y-3">
                  <div className="flex items-center justify-between gap-3">
                    <div className="flex items-center gap-2 text-sm font-medium text-[#14201C]">
                      <PlayCircle className="w-4 h-4 text-[#0F6B4E]" />
                      Video Demonstration
                    </div>
                    {safeUrl && (
                      <a
                        href={safeUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="inline-flex items-center gap-1 text-xs font-medium text-[#0F6B4E] hover:underline"
                      >
                        Open video link
                        <ExternalLink className="w-3.5 h-3.5" />
                      </a>
                    )}
                  </div>
                  {safeUrl ? (
                    <video
                      key={safeUrl}
                      controls
                      preload="metadata"
                      src={safeUrl}
                      className="w-full rounded-lg bg-black max-h-[380px]"
                    />
                  ) : (
                    <p className="text-xs text-[#50615A] leading-relaxed">
                      Live video demonstrations run during {data.course.schedule_label}. Review the
                      script excerpt and key takeaways below before class.
                    </p>
                  )}
                </div>
              )}

              {/* Arabic Script Callout */}
              {activeLesson.arabic_excerpt && (
                <div className="bg-[#F6F7F4] border border-[#E1E6E0] rounded-xl p-6 text-center space-y-2.5">
                  <p
                    className="font-arabic text-3xl sm:text-4xl text-[#14201C] leading-relaxed"
                    dir="rtl"
                  >
                    {activeLesson.arabic_excerpt}
                  </p>
                  {activeLesson.transliteration && (
                    <p className="text-sm font-medium text-[#0F6B4E]">
                      {activeLesson.transliteration}
                    </p>
                  )}
                  {activeLesson.english_translation && (
                    <p className="text-sm text-[#50615A] max-w-xl mx-auto">
                      {activeLesson.english_translation}
                    </p>
                  )}
                </div>
              )}

              {/* Summary & Key Takeaways */}
              <div className="space-y-4">
                <div>
                  <h3 className="text-base font-semibold text-[#14201C] font-sans mb-2">
                    Lesson Overview
                  </h3>
                  <p className="text-[15px] text-[#35443E] leading-relaxed">
                    {activeLesson.summary}
                  </p>
                </div>

                {activeLesson.key_points.length > 0 && (
                  <div className="pt-2">
                    <h3 className="text-base font-semibold text-[#14201C] font-sans mb-3">
                      Key Takeaways
                    </h3>
                    <ol className="space-y-2.5">
                      {activeLesson.key_points.map((pt, i) => (
                        <li
                          key={i}
                          className="flex items-start gap-3 text-sm text-[#35443E] leading-relaxed"
                        >
                          <span className="font-mono text-xs tabular-nums text-[#0F6B4E] mt-1 shrink-0">
                            0{i + 1}.
                          </span>
                          <span>{pt}</span>
                        </li>
                      ))}
                    </ol>
                  </div>
                )}
              </div>

              {/* Completion & Navigation Footer */}
              <div className="pt-6 border-t border-[#E1E6E0] flex flex-wrap items-center justify-between gap-3">
                <button
                  type="button"
                  disabled={toggling}
                  onClick={() => handleToggleComplete(activeLesson)}
                  className={`inline-flex items-center gap-2 px-4 py-2.5 text-sm font-medium rounded-lg transition-colors cursor-pointer disabled:opacity-60 ${
                    activeLesson.completed
                      ? 'bg-[#EDF5F1] text-[#0F6B4E] hover:bg-[#DFECE6]'
                      : 'bg-[#0F6B4E] text-white hover:bg-[#0B543D]'
                  }`}
                >
                  <CheckCircle2 className="w-4 h-4" />
                  {activeLesson.completed ? 'Completed' : 'Mark Lesson Complete'}
                </button>

                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    disabled={activeIndex <= 0}
                    onClick={() => setActiveLessonId(lessons[activeIndex - 1]?.id ?? null)}
                    className="inline-flex items-center gap-1.5 px-3.5 py-2 text-sm font-medium text-[#14201C] bg-[#F2F4F1] hover:bg-[#E5E9E4] disabled:opacity-40 rounded-lg transition-colors cursor-pointer"
                  >
                    <ArrowLeft className="w-4 h-4" />
                    Previous
                  </button>
                  <button
                    type="button"
                    disabled={activeIndex >= lessons.length - 1}
                    onClick={() => setActiveLessonId(lessons[activeIndex + 1]?.id ?? null)}
                    className="inline-flex items-center gap-1.5 px-3.5 py-2 text-sm font-medium text-[#14201C] bg-[#F2F4F1] hover:bg-[#E5E9E4] disabled:opacity-40 rounded-lg transition-colors cursor-pointer"
                  >
                    Next
                    <ArrowRight className="w-4 h-4" />
                  </button>
                </div>
              </div>
            </>
          )}
        </section>
      </div>
    </div>
  );
}
