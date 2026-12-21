export type Role = 'student' | 'teacher' | 'admin';
export type AttendanceStatus = 'present' | 'absent' | 'late' | 'excused';
export type PaymentStatus = 'pending' | 'verified' | 'rejected';
export type LessonType = 'reading' | 'audio' | 'video';

export type NavRoute =
  | 'dashboard'
  | 'courses'
  | 'classroom'
  | 'attendance'
  | 'payments'
  | 'feedback'
  | 'admin_payments'
  | 'admin_add_lesson'
  | 'admin_users';

export interface UserProfile {
  id: number;
  full_name: string;
  phone_number: string;
  email: string | null;
  role: Role;
  student_code: string;
  created_at: string;
  enrollment_count?: number;
}

export interface Course {
  id: number;
  title: string;
  category: string;
  level: string;
  instructor_name: string;
  fee_ugx: number;
  duration_weeks: number;
  schedule_label: string;
  description: string;
  image_url: string;
  featured: boolean;
  lesson_count: number;
  enrolled_count: number;
}

export interface EnrollmentItem {
  id: number;
  course_id: number;
  status: 'active' | 'pending_payment';
  enrolled_at: string;
  title: string;
  category: string;
  level: string;
  instructor_name: string;
  fee_ugx: number;
  schedule_label: string;
  image_url: string;
  lesson_count: number;
  completed_count: number;
  progress_pct: number;
  next_lesson_title: string | null;
}

export interface Lesson {
  id: number;
  course_id: number;
  module_number: number;
  title: string;
  lesson_type: LessonType;
  duration_minutes: number;
  media_url: string | null;
  arabic_excerpt: string | null;
  transliteration: string | null;
  english_translation: string | null;
  summary: string;
  key_points: string[];
  created_by_name: string;
  created_at: string;
  unlocked: boolean;
  completed: boolean;
}

export interface AttendanceEntry {
  id: number;
  enrollment_id: number;
  session_date: string;
  status: AttendanceStatus;
  remarks: string | null;
  course_id?: number;
  course_title: string;
  student_name?: string;
  student_code?: string;
}

export interface AttendanceSummary {
  present: number;
  late: number;
  excused: number;
  absent: number;
  total: number;
}

export interface RosterItem {
  enrollment_id: number;
  student_id: number;
  student_name: string;
  student_code: string;
  course_id: number;
  course_title: string;
  enrollment_status: 'active' | 'pending_payment';
}

export interface PaymentEntry {
  id: number;
  user_id: number;
  course_id: number;
  course_title: string;
  student_name: string;
  student_code: string;
  provider: 'MTN MoMo' | 'Airtel Money';
  sender_phone: string;
  amount_ugx: number;
  transaction_ref: string;
  payment_date: string;
  note: string | null;
  status: PaymentStatus;
  receipt_number: string | null;
  verified_at: string | null;
  admin_note: string | null;
  created_at: string;
}

export interface Announcement {
  id: number;
  title: string;
  body: string;
  category: string;
  author_name: string;
  created_at: string;
}

export interface FeedbackItem {
  id: number;
  user_id: number;
  course_id: number | null;
  course_title: string;
  student_name: string;
  student_code: string;
  subject: string;
  message: string;
  reply: string | null;
  replied_by_name: string | null;
  replied_at: string | null;
  created_at: string;
}

export interface SetupStatus {
  adminSetupRequired: boolean;
  envAdminConfigured: boolean;
  hasAdmin: boolean;
}
