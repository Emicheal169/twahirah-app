import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { CheckCircle2, Clock, UserPlus, XCircle } from 'lucide-react';
import { api, formatDate, formatUgx } from '../lib/api';
import type { Course, LessonType, PaymentEntry, Role, UserProfile } from '../types';

export function AdminPaymentsView({ onRefreshParent }: { onRefreshParent: () => void }) {
  const [payments, setPayments] = useState<PaymentEntry[]>([]);
  const [filter, setFilter] = useState<'all' | 'pending' | 'verified' | 'rejected'>('pending');
  const [busyId, setBusyId] = useState<number | null>(null);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get<{ payments: PaymentEntry[] }>('/admin/payments');
      setPayments(res.payments);
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to load payment queue.',
        isError: true,
      });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  async function handleDecision(id: number, decision: 'verified' | 'rejected') {
    setBusyId(id);
    setNotice(null);
    try {
      await api.post(`/admin/payments/${id}/verify`, {
        status: decision,
        admin_note: decision === 'rejected' ? 'Reference could not be matched with MoMo statement.' : null,
      });
      setNotice({
        text:
          decision === 'verified'
            ? 'Payment verified, receipt generated, and course enrollment activated.'
            : 'Payment marked as rejected.',
      });
      await load();
      onRefreshParent();
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to update payment.',
        isError: true,
      });
    } finally {
      setBusyId(null);
    }
  }

  const visible = payments.filter((p) => (filter === 'all' ? true : p.status === filter));

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
            Verify Mobile Money
          </h1>
          <p className="text-sm text-[#50615A] mt-1">
            Review incoming MTN MoMo and Airtel Money references to issue receipts and unlock
            courses.
          </p>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EAEFEA] rounded-lg w-fit">
          {(['pending', 'verified', 'rejected', 'all'] as const).map((tab) => (
            <button
              key={tab}
              type="button"
              onClick={() => setFilter(tab)}
              className={`px-3 py-1.5 text-xs font-medium rounded-md capitalize cursor-pointer ${
                filter === tab
                  ? 'bg-white text-[#14201C] shadow-xs'
                  : 'text-[#50615A] hover:text-[#14201C]'
              }`}
            >
              {tab}
            </button>
          ))}
        </div>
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

      <section className="bg-white border border-[#E1E6E0] rounded-xl overflow-hidden">
        {loading ? (
          <p className="p-6 text-sm text-[#50615A]">Loading submissions...</p>
        ) : visible.length === 0 ? (
          <p className="p-10 text-sm text-[#50615A] text-center">
            No {filter === 'all' ? '' : filter} Mobile Money submissions found.
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-[#F6F7F4] text-xs font-medium text-[#50615A] border-b border-[#E1E6E0]">
                <tr>
                  <th className="py-3 px-5">Student</th>
                  <th className="py-3 px-4">Course &amp; Ref</th>
                  <th className="py-3 px-4 text-right">Amount</th>
                  <th className="py-3 px-4">Status</th>
                  <th className="py-3 px-5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#E1E6E0]">
                {visible.map((p) => (
                  <tr key={p.id} className="hover:bg-[#F9FAF8]">
                    <td className="py-3.5 px-5">
                      <div className="font-medium text-[#14201C]">{p.student_name}</div>
                      <div className="text-xs font-mono text-[#50615A]">
                        {p.student_code} · {p.sender_phone}
                      </div>
                    </td>
                    <td className="py-3.5 px-4">
                      <div className="font-medium text-[#14201C]">{p.course_title}</div>
                      <div className="text-xs font-mono text-[#50615A]">
                        {p.provider} · {p.transaction_ref} · {formatDate(p.payment_date)}
                      </div>
                    </td>
                    <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums whitespace-nowrap">
                      {formatUgx(p.amount_ugx)}
                    </td>
                    <td className="py-3.5 px-4 whitespace-nowrap">
                      {p.status === 'verified' ? (
                        <span className="inline-flex items-center gap-1 text-xs font-medium text-[#0F6B4E]">
                          <CheckCircle2 className="w-3.5 h-3.5" />
                          Verified
                        </span>
                      ) : p.status === 'rejected' ? (
                        <span className="inline-flex items-center gap-1 text-xs font-medium text-[#9A2B2B]">
                          <XCircle className="w-3.5 h-3.5" />
                          Rejected
                        </span>
                      ) : (
                        <span className="inline-flex items-center gap-1 text-xs font-medium text-[#9E7428]">
                          <Clock className="w-3.5 h-3.5" />
                          Pending
                        </span>
                      )}
                    </td>
                    <td className="py-3.5 px-5 text-right whitespace-nowrap">
                      {p.status === 'pending' ? (
                        <div className="inline-flex items-center gap-2">
                          <button
                            type="button"
                            disabled={busyId === p.id}
                            onClick={() => handleDecision(p.id, 'verified')}
                            className="px-3 py-1.5 text-xs font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg cursor-pointer disabled:opacity-60"
                          >
                            Approve
                          </button>
                          <button
                            type="button"
                            disabled={busyId === p.id}
                            onClick={() => handleDecision(p.id, 'rejected')}
                            className="px-3 py-1.5 text-xs font-medium text-[#9A2B2B] bg-[#FDF2F2] hover:bg-[#F9E3E3] rounded-lg cursor-pointer disabled:opacity-60"
                          >
                            Reject
                          </button>
                        </div>
                      ) : (
                        <span className="text-xs font-mono text-[#50615A]">
                          {p.receipt_number || '—'}
                        </span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}

export function AddLessonView({
  courses,
  onLessonAdded,
}: {
  courses: Course[];
  onLessonAdded: (courseId: number) => void;
}) {
  const [courseId, setCourseId] = useState<number>(courses[0]?.id ?? 1);
  const [moduleNumber, setModuleNumber] = useState('5');
  const [title, setTitle] = useState('');
  const [lessonType, setLessonType] = useState<LessonType>('reading');
  const [durationMinutes, setDurationMinutes] = useState('25');
  const [mediaUrl, setMediaUrl] = useState('');
  const [arabicExcerpt, setArabicExcerpt] = useState('');
  const [transliteration, setTransliteration] = useState('');
  const [translation, setTranslation] = useState('');
  const [summary, setSummary] = useState('');
  const [keyPoints, setKeyPoints] = useState('');
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setNotice(null);
    try {
      await api.post(`/courses/${courseId}/lessons`, {
        module_number: Number(moduleNumber) || undefined,
        title: title.trim(),
        lesson_type: lessonType,
        duration_minutes: Number(durationMinutes) || 20,
        media_url: mediaUrl.trim() || null,
        arabic_excerpt: arabicExcerpt.trim() || null,
        transliteration: transliteration.trim() || null,
        english_translation: translation.trim() || null,
        summary: summary.trim(),
        key_points: keyPoints,
      });
      setTitle('');
      setMediaUrl('');
      setArabicExcerpt('');
      setTransliteration('');
      setTranslation('');
      setSummary('');
      setKeyPoints('');
      setNotice({ text: 'Lesson published to the course syllabus.' });
      onLessonAdded(courseId);
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to add lesson.',
        isError: true,
      });
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
          Add Lesson
        </h1>
        <p className="text-sm text-[#50615A] mt-1">
          Publish a new reading, audio recitation, or video lesson to any active course syllabus.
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

      <form
        onSubmit={handleSubmit}
        className="bg-white border border-[#E1E6E0] rounded-xl p-6 sm:p-8 space-y-5"
      >
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div className="sm:col-span-2">
            <label htmlFor="al-course" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Course
            </label>
            <select
              id="al-course"
              value={courseId}
              onChange={(e) => setCourseId(Number(e.target.value))}
              className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            >
              {courses.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.title}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="al-mod" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Module #
            </label>
            <input
              id="al-mod"
              type="number"
              min={1}
              value={moduleNumber}
              onChange={(e) => setModuleNumber(e.target.value)}
              className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg font-mono tabular-nums focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>
        </div>

        <div>
          <label htmlFor="al-title" className="block text-sm font-medium text-[#14201C] mb-1.5">
            Lesson Title
          </label>
          <input
            id="al-title"
            type="text"
            required
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g. Rules of Meem Sakinah (Ikhfa Shafawi)"
            className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label htmlFor="al-type" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Format
            </label>
            <select
              id="al-type"
              value={lessonType}
              onChange={(e) => setLessonType(e.target.value as LessonType)}
              className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            >
              <option value="reading">Reading &amp; Notes</option>
              <option value="audio">Audio Recitation / Lecture</option>
              <option value="video">Video Demonstration</option>
            </select>
          </div>
          <div>
            <label htmlFor="al-dur" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Duration (minutes)
            </label>
            <input
              id="al-dur"
              type="number"
              min={1}
              max={240}
              value={durationMinutes}
              onChange={(e) => setDurationMinutes(e.target.value)}
              className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg font-mono tabular-nums focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>
        </div>

        {(lessonType === 'audio' || lessonType === 'video') && (
          <div>
            <label htmlFor="al-url" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Media URL <span className="font-normal text-[#50615A]">(https:// link, optional)</span>
            </label>
            <input
              id="al-url"
              type="url"
              value={mediaUrl}
              onChange={(e) => setMediaUrl(e.target.value)}
              placeholder="https://example.org/lesson.mp3"
              className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>
        )}

        <div>
          <label htmlFor="al-summary" className="block text-sm font-medium text-[#14201C] mb-1.5">
            Study Summary
          </label>
          <textarea
            id="al-summary"
            required
            rows={3}
            value={summary}
            onChange={(e) => setSummary(e.target.value)}
            placeholder="Summarize the lesson concept clearly for students..."
            className="w-full p-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-2 border-t border-[#E1E6E0]">
          <div className="sm:col-span-2">
            <label htmlFor="al-ar" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Arabic Excerpt <span className="font-normal text-[#50615A]">(Optional)</span>
            </label>
            <input
              id="al-ar"
              type="text"
              dir="rtl"
              value={arabicExcerpt}
              onChange={(e) => setArabicExcerpt(e.target.value)}
              placeholder="إِنَّا أَنزَلْنَاهُ"
              className="w-full h-12 px-3 text-xl font-arabic border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>
          <div>
            <label htmlFor="al-tr" className="block text-sm font-medium text-[#14201C] mb-1.5">
              Transliteration
            </label>
            <input
              id="al-tr"
              type="text"
              value={transliteration}
              onChange={(e) => setTransliteration(e.target.value)}
              placeholder="Inna anzalnahu"
              className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>
          <div>
            <label htmlFor="al-en" className="block text-sm font-medium text-[#14201C] mb-1.5">
              English Translation
            </label>
            <input
              id="al-en"
              type="text"
              value={translation}
              onChange={(e) => setTranslation(e.target.value)}
              placeholder="Indeed, We sent it down."
              className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
            />
          </div>
        </div>

        <div>
          <label htmlFor="al-points" className="block text-sm font-medium text-[#14201C] mb-1.5">
            Key Takeaways <span className="font-normal text-[#50615A]">(one per line)</span>
          </label>
          <textarea
            id="al-points"
            rows={3}
            value={keyPoints}
            onChange={(e) => setKeyPoints(e.target.value)}
            placeholder="First takeaway&#10;Second takeaway&#10;Third takeaway"
            className="w-full p-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
          />
        </div>

        <button
          type="submit"
          disabled={saving}
          className="px-5 py-2.5 bg-[#0F6B4E] hover:bg-[#0B543D] disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors cursor-pointer"
        >
          {saving ? 'Publishing...' : 'Publish Lesson'}
        </button>
      </form>
    </div>
  );
}

export function AdminUsersView() {
  const [users, setUsers] = useState<UserProfile[]>([]);
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<Role>('teacher');
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);

  const load = useCallback(async () => {
    try {
      const res = await api.get<{ users: UserProfile[] }>('/admin/users');
      setUsers(res.users);
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to load accounts.',
        isError: true,
      });
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  async function handleCreate(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setNotice(null);
    try {
      await api.post('/admin/users', {
        full_name: fullName.trim(),
        phone_number: phone.trim(),
        email: email.trim() || null,
        password,
        role,
      });
      setFullName('');
      setPhone('');
      setEmail('');
      setPassword('');
      setNotice({ text: 'Account created successfully.' });
      await load();
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to create account.',
        isError: true,
      });
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
          Accounts
        </h1>
        <p className="text-sm text-[#50615A] mt-1">
          View registered students and add teacher or administrator accounts.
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
          onSubmit={handleCreate}
          className="xl:col-span-5 bg-white border border-[#E1E6E0] rounded-xl p-6 space-y-4"
        >
          <h2 className="text-lg font-semibold text-[#14201C] font-sans flex items-center gap-2">
            <UserPlus className="w-4 h-4 text-[#0F6B4E]" />
            Add Staff or Student Account
          </h2>
          <input
            type="text"
            required
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            placeholder="Full name"
            className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg"
          />
          <input
            type="tel"
            required
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            placeholder="Phone number (+256...)"
            className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg"
          />
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="Email (optional)"
            className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg"
          />
          <div className="grid grid-cols-2 gap-3">
            <select
              value={role}
              onChange={(e) => setRole(e.target.value as Role)}
              className="h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg"
            >
              <option value="teacher">Teacher</option>
              <option value="student">Student</option>
              <option value="admin">Admin</option>
            </select>
            <input
              type="password"
              required
              minLength={6}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Temp password"
              className="h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg"
            />
          </div>
          <button
            type="submit"
            disabled={saving}
            className="w-full h-11 bg-[#0F6B4E] hover:bg-[#0B543D] text-white text-sm font-medium rounded-lg cursor-pointer disabled:opacity-60"
          >
            {saving ? 'Creating...' : 'Create Account'}
          </button>
        </form>

        <section className="xl:col-span-7 bg-white border border-[#E1E6E0] rounded-xl overflow-hidden">
          <div className="px-6 py-4 border-b border-[#E1E6E0]">
            <h2 className="text-lg font-semibold text-[#14201C] font-sans">Directory</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-[#F6F7F4] text-xs font-medium text-[#50615A] border-b border-[#E1E6E0]">
                <tr>
                  <th className="py-3 px-5">Name</th>
                  <th className="py-3 px-4">Code</th>
                  <th className="py-3 px-4">Role</th>
                  <th className="py-3 px-5 text-right">Enrollments</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#E1E6E0]">
                {users.map((u) => (
                  <tr key={u.id}>
                    <td className="py-3.5 px-5">
                      <div className="font-medium text-[#14201C]">{u.full_name}</div>
                      <div className="text-xs text-[#50615A]">{u.phone_number}</div>
                    </td>
                    <td className="py-3.5 px-4 font-mono text-xs tabular-nums text-[#50615A]">
                      {u.student_code}
                    </td>
                    <td className="py-3.5 px-4 capitalize text-[#14201C]">{u.role}</td>
                    <td className="py-3.5 px-5 text-right font-mono text-xs tabular-nums text-[#50615A]">
                      {u.enrollment_count ?? 0}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  );
}
