import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { MessageSquare, Send } from 'lucide-react';
import { api, formatDate } from '../lib/api';
import type { Course, FeedbackItem, UserProfile } from '../types';

interface FeedbackViewProps {
  user: UserProfile;
  courses: Course[];
}

export function FeedbackView({ user, courses }: FeedbackViewProps) {
  const isStaff = user.role === 'teacher' || user.role === 'admin';
  const [items, setItems] = useState<FeedbackItem[]>([]);
  const [courseId, setCourseId] = useState<string>('');
  const [subject, setSubject] = useState('');
  const [message, setMessage] = useState('');
  const [replyDrafts, setReplyDrafts] = useState<Record<number, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [replyingId, setReplyingId] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);

  const loadFeedback = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get<{ feedback: FeedbackItem[] }>('/community/feedback');
      setItems(res.feedback);
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to load feedback.',
        isError: true,
      });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadFeedback();
  }, [loadFeedback]);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setNotice(null);
    setSubmitting(true);
    try {
      await api.post('/community/feedback', {
        course_id: courseId ? Number(courseId) : null,
        subject: subject.trim(),
        message: message.trim(),
      });
      setSubject('');
      setMessage('');
      setNotice({ text: 'Your question has been sent to your teacher.' });
      await loadFeedback();
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to submit feedback.',
        isError: true,
      });
    } finally {
      setSubmitting(false);
    }
  }

  async function handleReply(id: number) {
    const reply = (replyDrafts[id] || '').trim();
    if (!reply) return;
    setReplyingId(id);
    setNotice(null);
    try {
      await api.post(`/community/feedback/${id}/reply`, { reply });
      setReplyDrafts((prev) => ({ ...prev, [id]: '' }));
      setNotice({ text: 'Reply sent to student.' });
      await loadFeedback();
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to send reply.',
        isError: true,
      });
    } finally {
      setReplyingId(null);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
          Teacher Feedback
        </h1>
        <p className="text-sm text-[#50615A] mt-1">
          {isStaff
            ? 'Review student questions and respond directly with guidance.'
            : 'Send lesson questions, recitation notes, or portal feedback to your instructors.'}
        </p>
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

      <div className="grid grid-cols-1 xl:grid-cols-12 gap-6 items-start">
        <form
          onSubmit={handleSubmit}
          className="xl:col-span-5 bg-white border border-[#E1E6E0] rounded-xl p-6 space-y-4"
        >
          <h2 className="text-lg font-semibold text-[#14201C] font-sans">Send a Message</h2>

          <div>
            <label
              htmlFor="fb-course"
              className="block text-sm font-medium text-[#14201C] mb-1.5"
            >
              Related Course
            </label>
            <select
              id="fb-course"
              value={courseId}
              onChange={(e) => setCourseId(e.target.value)}
              className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            >
              <option value="">General Portal Inquiry</option>
              {courses.map((c) => (
                <option key={c.id} value={String(c.id)}>
                  {c.title}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="fb-subject"
              className="block text-sm font-medium text-[#14201C] mb-1.5"
            >
              Subject
            </label>
            <input
              id="fb-subject"
              type="text"
              required
              value={subject}
              onChange={(e) => setSubject(e.target.value)}
              placeholder="e.g. Question on Idgham with Ghunnah"
              className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>

          <div>
            <label
              htmlFor="fb-message"
              className="block text-sm font-medium text-[#14201C] mb-1.5"
            >
              Message
            </label>
            <textarea
              id="fb-message"
              required
              rows={4}
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              placeholder="Write your question or feedback clearly..."
              className="w-full p-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full h-11 inline-flex items-center justify-center gap-2 bg-[#0F6B4E] hover:bg-[#0B543D] disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors cursor-pointer"
          >
            <Send className="w-4 h-4" />
            {submitting ? 'Sending...' : 'Submit Feedback'}
          </button>
        </form>

        <section className="xl:col-span-7 bg-white border border-[#E1E6E0] rounded-xl divide-y divide-[#E1E6E0]">
          <div className="px-6 py-4">
            <h2 className="text-lg font-semibold text-[#14201C] font-sans">
              {isStaff ? 'Student Inquiries' : 'My Messages & Replies'}
            </h2>
          </div>

          {loading ? (
            <p className="p-6 text-sm text-[#50615A]">Loading messages...</p>
          ) : items.length === 0 ? (
            <div className="p-10 text-center space-y-2">
              <MessageSquare className="w-7 h-7 text-[#98A49E] mx-auto" strokeWidth={1.5} />
              <p className="text-sm text-[#50615A]">No feedback threads yet.</p>
            </div>
          ) : (
            items.map((item) => (
              <article key={item.id} className="p-6 space-y-3">
                <div>
                  <div className="flex flex-wrap items-center gap-x-2 gap-y-0.5 text-xs text-[#50615A] mb-1 tabular-nums">
                    <span>{item.course_title}</span>
                    <span aria-hidden="true">·</span>
                    <span>
                      {item.student_name} ({item.student_code})
                    </span>
                    <span aria-hidden="true">·</span>
                    <span>{formatDate(item.created_at)}</span>
                  </div>
                  <h3 className="text-base font-semibold text-[#14201C] font-sans">
                    {item.subject}
                  </h3>
                  <p className="text-sm text-[#35443E] leading-relaxed mt-1">{item.message}</p>
                </div>

                {item.reply && (
                  <div className="bg-[#EDF5F1] border border-[#CFE2D8] rounded-lg p-4 space-y-1">
                    <div className="text-xs font-medium text-[#0F6B4E]">
                      {item.replied_by_name}
                      {item.replied_at ? ` · ${formatDate(item.replied_at)}` : ''}
                    </div>
                    <p className="text-sm text-[#14201C] leading-relaxed">{item.reply}</p>
                  </div>
                )}

                {isStaff && !item.reply && (
                  <div className="flex items-center gap-2 pt-1">
                    <input
                      type="text"
                      value={replyDrafts[item.id] || ''}
                      onChange={(e) =>
                        setReplyDrafts((prev) => ({ ...prev, [item.id]: e.target.value }))
                      }
                      placeholder="Write a helpful reply..."
                      className="flex-1 h-10 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                    />
                    <button
                      type="button"
                      disabled={replyingId === item.id}
                      onClick={() => handleReply(item.id)}
                      className="px-4 h-10 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors whitespace-nowrap cursor-pointer disabled:opacity-60"
                    >
                      {replyingId === item.id ? 'Sending...' : 'Reply'}
                    </button>
                  </div>
                )}
              </article>
            ))
          )}
        </section>
      </div>
    </div>
  );
}
