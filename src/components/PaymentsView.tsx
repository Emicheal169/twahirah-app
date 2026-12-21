import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { CheckCircle2, Clock, Printer, Receipt, X, XCircle } from 'lucide-react';
import { api, formatDate, formatUgx } from '../lib/api';
import type { Course, PaymentEntry, UserProfile } from '../types';

interface PaymentsViewProps {
  user: UserProfile;
  courses: Course[];
  initialCourseId?: number | null;
  onRefreshParent: () => void;
}

export function PaymentsView({
  user,
  courses,
  initialCourseId,
  onRefreshParent,
}: PaymentsViewProps) {
  const paidCourses = courses.filter((c) => c.fee_ugx > 0);
  const defaultCourse =
    paidCourses.find((c) => c.id === initialCourseId) || paidCourses[0] || courses[0];

  const [payments, setPayments] = useState<PaymentEntry[]>([]);
  const [courseId, setCourseId] = useState<number>(defaultCourse?.id ?? 1);
  const [provider, setProvider] = useState<'MTN MoMo' | 'Airtel Money'>('MTN MoMo');
  const [senderPhone, setSenderPhone] = useState(user.phone_number !== 'Admin Passcode' ? user.phone_number : '');
  const [amountUgx, setAmountUgx] = useState(String(defaultCourse?.fee_ugx ?? 85000));
  const [transactionRef, setTransactionRef] = useState('');
  const [paymentDate, setPaymentDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [note, setNote] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState<{ text: string; isError?: boolean } | null>(null);
  const [receiptModal, setReceiptModal] = useState<PaymentEntry | null>(null);

  const loadPayments = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get<{ payments: PaymentEntry[] }>('/payments/my');
      setPayments(res.payments);
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to load payment history.',
        isError: true,
      });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadPayments();
  }, [loadPayments]);

  useEffect(() => {
    if (initialCourseId) {
      const found = courses.find((c) => c.id === initialCourseId);
      if (found) {
        setCourseId(found.id);
        setAmountUgx(String(found.fee_ugx || 85000));
      }
    }
  }, [initialCourseId, courses]);

  function handleCourseChange(nextId: number) {
    setCourseId(nextId);
    const course = courses.find((c) => c.id === nextId);
    if (course && course.fee_ugx > 0) {
      setAmountUgx(String(course.fee_ugx));
    }
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setNotice(null);
    setSubmitting(true);
    try {
      await api.post('/payments/submit', {
        course_id: courseId,
        provider,
        sender_phone: senderPhone.trim(),
        amount_ugx: Number(amountUgx),
        transaction_ref: transactionRef.trim(),
        payment_date: paymentDate,
        note: note.trim() || null,
      });
      setTransactionRef('');
      setNote('');
      setNotice({
        text: 'Payment reference submitted. Once verified by the administrator, your official receipt and full course access will activate.',
      });
      await loadPayments();
      onRefreshParent();
    } catch (err) {
      setNotice({
        text: err instanceof Error ? err.message : 'Unable to submit payment.',
        isError: true,
      });
    } finally {
      setSubmitting(false);
    }
  }

  function paymentBadge(status: PaymentEntry['status']) {
    if (status === 'verified') {
      return (
        <span className="inline-flex items-center gap-1.5 text-xs font-medium text-[#0F6B4E]">
          <CheckCircle2 className="w-3.5 h-3.5" />
          Verified
        </span>
      );
    }
    if (status === 'rejected') {
      return (
        <span className="inline-flex items-center gap-1.5 text-xs font-medium text-[#9A2B2B]">
          <XCircle className="w-3.5 h-3.5" />
          Rejected
        </span>
      );
    }
    return (
      <span className="inline-flex items-center gap-1.5 text-xs font-medium text-[#9E7428]">
        <Clock className="w-3.5 h-3.5" />
        Pending Review
      </span>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight">
          Mobile Money &amp; Receipts
        </h1>
        <p className="text-sm text-[#50615A] mt-1">
          Submit your MTN MoMo or Airtel Money transaction reference and download verified tuition
          receipts.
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
        {/* Submission Form */}
        <section className="xl:col-span-5 bg-white border border-[#E1E6E0] rounded-xl p-6 space-y-5">
          <div className="pb-4 border-b border-[#E1E6E0]">
            <h2 className="text-lg font-semibold text-[#14201C] font-sans mb-2">
              Submit Payment Reference
            </h2>
            <div className="text-xs text-[#50615A] space-y-1 bg-[#F6F7F4] rounded-lg p-3.5">
              <p className="font-medium text-[#14201C]">Center Mobile Money Channels</p>
              <p className="font-mono tabular-nums">MTN MoMo: +256 772 000 112 (Twahirah Center)</p>
              <p className="font-mono tabular-nums">Airtel Money: +256 752 000 112 (Twahirah Center)</p>
              <p className="pt-1">Use your Student ID ({user.student_code}) as the reason.</p>
            </div>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label
                htmlFor="pay-course"
                className="block text-sm font-medium text-[#14201C] mb-1.5"
              >
                Course
              </label>
              <select
                id="pay-course"
                value={courseId}
                onChange={(e) => handleCourseChange(Number(e.target.value))}
                className="w-full h-11 px-3 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
              >
                {courses.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.title} ({formatUgx(c.fee_ugx)})
                  </option>
                ))}
              </select>
            </div>

            <div className="grid grid-cols-2 gap-3">
              {(['MTN MoMo', 'Airtel Money'] as const).map((p) => (
                <button
                  key={p}
                  type="button"
                  onClick={() => setProvider(p)}
                  className={`h-10 text-sm font-medium rounded-lg border transition-colors cursor-pointer ${
                    provider === p
                      ? 'bg-[#EDF5F1] border-[#0F6B4E] text-[#0F6B4E]'
                      : 'bg-white border-[#CFD7D1] text-[#50615A] hover:text-[#14201C]'
                  }`}
                >
                  {p}
                </button>
              ))}
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="pay-phone"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Sender Phone
                </label>
                <input
                  id="pay-phone"
                  type="tel"
                  required
                  value={senderPhone}
                  onChange={(e) => setSenderPhone(e.target.value)}
                  placeholder="+256700123456"
                  className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg font-mono tabular-nums focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>

              <div>
                <label
                  htmlFor="pay-amount"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Amount (UGX)
                </label>
                <input
                  id="pay-amount"
                  type="number"
                  min={1000}
                  step={500}
                  required
                  value={amountUgx}
                  onChange={(e) => setAmountUgx(e.target.value)}
                  className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg font-mono tabular-nums focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="pay-ref"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Transaction ID
                </label>
                <input
                  id="pay-ref"
                  type="text"
                  required
                  value={transactionRef}
                  onChange={(e) => setTransactionRef(e.target.value)}
                  placeholder="e.g. MOMO24891023"
                  className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg font-mono uppercase focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>
              <div>
                <label
                  htmlFor="pay-date"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Payment Date
                </label>
                <input
                  id="pay-date"
                  type="date"
                  required
                  value={paymentDate}
                  onChange={(e) => setPaymentDate(e.target.value)}
                  className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg font-mono tabular-nums focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>
            </div>

            <div>
              <label
                htmlFor="pay-note"
                className="block text-sm font-medium text-[#14201C] mb-1.5"
              >
                Note <span className="font-normal text-[#50615A]">(Optional)</span>
              </label>
              <input
                id="pay-note"
                type="text"
                value={note}
                onChange={(e) => setNote(e.target.value)}
                placeholder="Name on MoMo account if different"
                className="w-full h-11 px-3 text-sm border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
              />
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full h-11 bg-[#0F6B4E] hover:bg-[#0B543D] disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors cursor-pointer"
            >
              {submitting ? 'Submitting...' : 'Submit Payment Reference'}
            </button>
          </form>
        </section>

        {/* Payment History Table */}
        <section className="xl:col-span-7 bg-white border border-[#E1E6E0] rounded-xl overflow-hidden">
          <div className="px-6 py-4 border-b border-[#E1E6E0]">
            <h2 className="text-lg font-semibold text-[#14201C] font-sans">Payment History</h2>
          </div>

          {loading ? (
            <p className="p-6 text-sm text-[#50615A]">Loading payments...</p>
          ) : payments.length === 0 ? (
            <p className="p-8 text-sm text-[#50615A] text-center">
              No Mobile Money submissions yet. Submitted payments and verified receipts will appear
              here.
            </p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-[#F6F7F4] text-xs font-medium text-[#50615A] border-b border-[#E1E6E0]">
                  <tr>
                    <th className="py-3 px-5">Course &amp; Ref</th>
                    <th className="py-3 px-4 text-right">Amount</th>
                    <th className="py-3 px-4">Status</th>
                    <th className="py-3 px-5 text-right">Receipt</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#E1E6E0]">
                  {payments.map((p) => (
                    <tr key={p.id} className="hover:bg-[#F9FAF8]">
                      <td className="py-3.5 px-5">
                        <div className="font-medium text-[#14201C]">{p.course_title}</div>
                        <div className="text-xs font-mono tabular-nums text-[#50615A] mt-0.5">
                          {p.provider} · {p.transaction_ref} · {formatDate(p.payment_date)}
                        </div>
                        {p.admin_note && (
                          <div className="text-xs text-[#9A2B2B] mt-1">{p.admin_note}</div>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums text-[#14201C] whitespace-nowrap">
                        {formatUgx(p.amount_ugx)}
                      </td>
                      <td className="py-3.5 px-4 whitespace-nowrap">{paymentBadge(p.status)}</td>
                      <td className="py-3.5 px-5 text-right whitespace-nowrap">
                        {p.status === 'verified' ? (
                          <button
                            type="button"
                            onClick={() => setReceiptModal(p)}
                            className="inline-flex items-center gap-1.5 text-xs font-medium text-[#0F6B4E] hover:underline cursor-pointer"
                          >
                            <Receipt className="w-3.5 h-3.5" />
                            View Receipt
                          </button>
                        ) : (
                          <span className="text-xs text-[#87948E]">—</span>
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

      {/* Printable Official Receipt Modal */}
      {receiptModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-[#14201C]/45">
          <div className="print-only-receipt bg-white border border-[#E1E6E0] rounded-2xl max-w-md w-full p-7 shadow-xl space-y-6">
            <div className="flex items-start justify-between gap-4 border-b border-[#E1E6E0] pb-4">
              <div>
                <h3 className="font-display text-xl font-semibold text-[#14201C]">
                  Twahirah Islamic Center
                </h3>
                <p className="text-xs text-[#50615A] mt-0.5">Official Tuition Payment Receipt</p>
              </div>
              <button
                type="button"
                onClick={() => setReceiptModal(null)}
                aria-label="Close receipt"
                className="no-print p-1.5 text-[#50615A] hover:text-[#14201C] cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <dl className="space-y-3 text-sm">
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Receipt No.</dt>
                <dd className="font-mono font-medium tabular-nums text-[#0F6B4E]">
                  {receiptModal.receipt_number}
                </dd>
              </div>
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Student</dt>
                <dd className="font-medium text-[#14201C] text-right">
                  {receiptModal.student_name}
                </dd>
              </div>
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Student Code</dt>
                <dd className="font-mono tabular-nums text-[#14201C]">
                  {receiptModal.student_code}
                </dd>
              </div>
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Course</dt>
                <dd className="text-[#14201C] text-right">{receiptModal.course_title}</dd>
              </div>
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Payment Channel</dt>
                <dd className="text-[#14201C]">{receiptModal.provider}</dd>
              </div>
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Transaction Ref</dt>
                <dd className="font-mono tabular-nums text-[#14201C]">
                  {receiptModal.transaction_ref}
                </dd>
              </div>
              <div className="flex justify-between gap-4">
                <dt className="text-[#50615A]">Verified Date</dt>
                <dd className="font-mono tabular-nums text-[#14201C]">
                  {formatDate(receiptModal.verified_at || receiptModal.created_at)}
                </dd>
              </div>
              <div className="flex justify-between gap-4 pt-3 border-t border-[#E1E6E0] text-base font-semibold">
                <dt className="text-[#14201C]">Amount Paid</dt>
                <dd className="font-mono tabular-nums text-[#0F6B4E]">
                  {formatUgx(receiptModal.amount_ugx)}
                </dd>
              </div>
            </dl>

            <div className="no-print flex items-center justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setReceiptModal(null)}
                className="px-4 py-2 text-sm font-medium text-[#50615A] hover:text-[#14201C] cursor-pointer"
              >
                Close
              </button>
              <button
                type="button"
                onClick={() => window.print()}
                className="inline-flex items-center gap-2 px-4 py-2 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors cursor-pointer"
              >
                <Printer className="w-4 h-4" />
                Print Receipt
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
