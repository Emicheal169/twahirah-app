import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Check, Clock, MinusCircle, XCircle } from 'lucide-react';
import { api, formatDate } from '../lib/api';
import type {
  AttendanceEntry,
  AttendanceStatus,
  AttendanceSummary,
  RosterItem,
  UserProfile,
} from '../types';

interface AttendanceViewProps {
  user: UserProfile;
  onRefreshParent: () => void;
}

function statusMeta(status: AttendanceStatus) {
  switch (status) {
    case 'present':
      return { label: 'Present', color: 'text-[#0F6B4E]', Icon: Check };
    case 'late':
      return { label: 'Late', color: 'text-[#9E7428]', Icon: Clock };
    case 'excused':
      return { label: 'Excused', color: 'text-[#50615A]', Icon: MinusCircle };
    case 'absent':
      return { label: 'Absent', color: 'text-[#9A2B2B]', Icon: XCircle };
  }
}

export function AttendanceView({ user, onRefreshParent }: AttendanceViewProps) {
  const isStaff = user.role === 'teacher' || user.role === 'admin';
  const [records, setRecords] = useState<AttendanceEntry[]>([]);
  const [summary, setSummary] = useState<AttendanceSummary>({
    present: 0,
    late: 0,
    excused: 0,
    absent: 0,
    total: 0,
  });

  const [roster, setRoster] = useState<RosterItem[]>([]);
  const [recentStaff, setRecentStaff] = useState<AttendanceEntry[]>([]);
  const [enrollmentId, setEnrollmentId] = useState<number>(0);
  const [sessionDate, setSessionDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [status, setStatus] = useState<AttendanceStatus>('present');
  const [remarks, setRemarks] = useState('');
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);
  const [loading, setLoading] = useState(true);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const myRes = await api.get<{ records: AttendanceEntry[]; summary: AttendanceSummary }>(
        '/attendance/my'
      );
      setRecords(myRes.records);
      setSummary(myRes.summary);

      if (isStaff) {
        const staffRes = await api.get<{ roster: RosterItem[]; recent: AttendanceEntry[] }>(
          '/attendance/roster'
        );
        setRoster(staffRes.roster);
        setRecentStaff(staffRes.recent);
        setEnrollmentId((prev) =>
          prev && staffRes.roster.some((r) => r.enrollment_id === prev)
            ? prev
            : staffRes.roster[0]?.enrollment_id ?? 0
        );
      }
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to load attendance.',
        isError: true,
      });
    } finally {
      setLoading(false);
    }
  }, [isStaff]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  async function handleMark(e: FormEvent) {
    e.preventDefault();
    if (!enrollmentId) return;
    setSaving(true);
    setNotice(null);
    try {
      await api.post('/attendance/mark', {
        enrollment_id: enrollmentId,
        session_date: sessionDate,
        status,
        remarks: remarks.trim() || null,
      });
      setRemarks('');
      setNotice({ text: 'Attendance record saved.' });
      await loadData();
      onRefreshParent();
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Failed to save attendance.',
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
          Attendance
        </h1>
        <p className="text-sm text-[#50615A] mt-1">
          {isStaff
            ? 'Record class attendance for enrolled students and review recent sessions.'
            : 'Track your recorded attendance across all Twahirah Islamic Center sessions.'}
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

      {isStaff ? (
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-6 items-start">
          {/* Mark attendance form */}
          <form
            onSubmit={handleMark}
            className="xl:col-span-5 bg-white border border-[#E1E6E0] rounded-xl p-6 space-y-4"
          >
            <h2 className="text-lg font-semibold text-[#14201C] font-sans">Mark Session Attendance</h2>
            {roster.length === 0 ? (
              <p className="text-sm text-[#50615A]">
                No students are enrolled yet. Once students register and enroll in courses, they
                will appear in this roster.
              </p>
            ) : (
              <>
                <div>
                  <label
                    htmlFor="att-roster"
                    className="block text-sm font-medium text-[#14201C] mb-1.5"
                  >
                    Student &amp; Course
                  </label>
                  <select
                    id="att-roster"
                    value={enrollmentId}
                    onChange={(e) => setEnrollmentId(Number(e.target.value))}
                    className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                  >
                    {roster.map((item) => (
                      <option key={item.enrollment_id} value={item.enrollment_id}>
                        {item.student_name} ({item.student_code}) — {item.course_title}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label
                      htmlFor="att-date"
                      className="block text-sm font-medium text-[#14201C] mb-1.5"
                    >
                      Session Date
                    </label>
                    <input
                      id="att-date"
                      type="date"
                      required
                      value={sessionDate}
                      onChange={(e) => setSessionDate(e.target.value)}
                      className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg font-mono tabular-nums focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                    />
                  </div>
                  <div>
                    <label
                      htmlFor="att-status"
                      className="block text-sm font-medium text-[#14201C] mb-1.5"
                    >
                      Status
                    </label>
                    <select
                      id="att-status"
                      value={status}
                      onChange={(e) => setStatus(e.target.value as AttendanceStatus)}
                      className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                    >
                      <option value="present">Present</option>
                      <option value="late">Late</option>
                      <option value="excused">Excused</option>
                      <option value="absent">Absent</option>
                    </select>
                  </div>
                </div>

                <div>
                  <label
                    htmlFor="att-remarks"
                    className="block text-sm font-medium text-[#14201C] mb-1.5"
                  >
                    Remarks <span className="font-normal text-[#50615A]">(Optional)</span>
                  </label>
                  <input
                    id="att-remarks"
                    type="text"
                    value={remarks}
                    onChange={(e) => setRemarks(e.target.value)}
                    placeholder="e.g. Recited Surah Al-Mulk accurately"
                    className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                  />
                </div>

                <button
                  type="submit"
                  disabled={saving}
                  className="w-full h-11 bg-[#0F6B4E] hover:bg-[#0B543D] text-white text-sm font-medium rounded-lg transition-colors cursor-pointer disabled:opacity-60"
                >
                  {saving ? 'Saving...' : 'Save Attendance'}
                </button>
              </>
            )}
          </form>

          {/* Recent marked attendance log */}
          <section className="xl:col-span-7 bg-white border border-[#E1E6E0] rounded-xl overflow-hidden">
            <div className="px-6 py-4 border-b border-[#E1E6E0]">
              <h2 className="text-lg font-semibold text-[#14201C] font-sans">Recent Entries</h2>
            </div>
            {recentStaff.length === 0 ? (
              <p className="p-6 text-sm text-[#50615A]">No attendance records marked yet.</p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-sm text-left">
                  <thead className="bg-[#F6F7F4] text-xs font-medium text-[#50615A] border-b border-[#E1E6E0]">
                    <tr>
                      <th className="py-3 px-5">Date</th>
                      <th className="py-3 px-4">Student</th>
                      <th className="py-3 px-4">Course</th>
                      <th className="py-3 px-4">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E1E6E0]">
                    {recentStaff.map((row) => {
                      const meta = statusMeta(row.status);
                      const Icon = meta.Icon;
                      return (
                        <tr key={row.id} className="hover:bg-[#F9FAF8]">
                          <td className="py-3.5 px-5 font-mono text-xs tabular-nums text-[#50615A] whitespace-nowrap">
                            {formatDate(row.session_date)}
                          </td>
                          <td className="py-3.5 px-4">
                            <div className="font-medium text-[#14201C]">{row.student_name}</div>
                            <div className="text-xs font-mono text-[#50615A]">
                              {row.student_code}
                            </div>
                          </td>
                          <td className="py-3.5 px-4 text-[#50615A]">{row.course_title}</td>
                          <td className="py-3.5 px-4 whitespace-nowrap">
                            <span className={`inline-flex items-center gap-1.5 font-medium ${meta.color}`}>
                              <Icon className="w-4 h-4" />
                              {meta.label}
                            </span>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </div>
      ) : (
        <>
          {/* Student summary metrics */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {[
              { label: 'Present', value: summary.present, color: 'text-[#0F6B4E]' },
              { label: 'Late', value: summary.late, color: 'text-[#9E7428]' },
              { label: 'Excused', value: summary.excused, color: 'text-[#50615A]' },
              { label: 'Absent', value: summary.absent, color: 'text-[#9A2B2B]' },
            ].map((item) => (
              <div
                key={item.label}
                className="bg-white border border-[#E1E6E0] rounded-xl p-5"
              >
                <div className="text-xs text-[#50615A] mb-1">{item.label}</div>
                <div className={`text-2xl font-mono font-medium tabular-nums ${item.color}`}>
                  {item.value}
                </div>
              </div>
            ))}
          </div>

          <section className="bg-white border border-[#E1E6E0] rounded-xl overflow-hidden">
            <div className="px-6 py-4 border-b border-[#E1E6E0]">
              <h2 className="text-lg font-semibold text-[#14201C] font-sans">Session Log</h2>
            </div>

            {loading ? (
              <p className="p-6 text-sm text-[#50615A]">Loading attendance log...</p>
            ) : records.length === 0 ? (
              <p className="p-8 text-sm text-[#50615A] text-center">
                No attendance entries have been recorded yet. Your teacher will log each live
                session here.
              </p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-sm text-left">
                  <thead className="bg-[#F6F7F4] text-xs font-medium text-[#50615A] border-b border-[#E1E6E0]">
                    <tr>
                      <th className="py-3 px-6">Session Date</th>
                      <th className="py-3 px-4">Course</th>
                      <th className="py-3 px-4">Status</th>
                      <th className="py-3 px-6">Remarks</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E1E6E0]">
                    {records.map((row) => {
                      const meta = statusMeta(row.status);
                      const Icon = meta.Icon;
                      return (
                        <tr key={row.id} className="hover:bg-[#F9FAF8]">
                          <td className="py-3.5 px-6 font-mono text-xs tabular-nums text-[#50615A] whitespace-nowrap">
                            {formatDate(row.session_date)}
                          </td>
                          <td className="py-3.5 px-4 font-medium text-[#14201C]">
                            {row.course_title}
                          </td>
                          <td className="py-3.5 px-4 whitespace-nowrap">
                            <span className={`inline-flex items-center gap-1.5 font-medium ${meta.color}`}>
                              <Icon className="w-4 h-4" />
                              {meta.label}
                            </span>
                          </td>
                          <td className="py-3.5 px-6 text-[#50615A]">{row.remarks || '—'}</td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}
