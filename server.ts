import 'dotenv/config';
import express from 'express';
import type { Request, Response, NextFunction } from 'express';
import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

type Role = 'student' | 'teacher' | 'admin';
type AttendanceStatus = 'present' | 'absent' | 'late' | 'excused';
type PaymentStatus = 'pending' | 'verified' | 'rejected';
type LessonType = 'reading' | 'audio' | 'video';

interface UserRecord {
  id: number;
  full_name: string;
  phone_number: string;
  email: string | null;
  password_hash: string;
  role: Role;
  student_code: string;
  created_at: string;
}

interface CourseRecord {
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
}

interface LessonRecord {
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
}

interface EnrollmentRecord {
  id: number;
  user_id: number;
  course_id: number;
  status: 'active' | 'pending_payment';
  enrolled_at: string;
  completed_lesson_ids: number[];
}

interface AttendanceRecord {
  id: number;
  enrollment_id: number;
  session_date: string;
  status: AttendanceStatus;
  remarks: string | null;
  marked_by: number;
  updated_at: string;
}

interface PaymentRecord {
  id: number;
  user_id: number;
  course_id: number;
  provider: 'MTN MoMo' | 'Airtel Money';
  sender_phone: string;
  amount_ugx: number;
  transaction_ref: string;
  payment_date: string;
  note: string | null;
  status: PaymentStatus;
  receipt_number: string | null;
  verified_by: number | null;
  verified_at: string | null;
  admin_note: string | null;
  created_at: string;
}

interface AnnouncementRecord {
  id: number;
  title: string;
  body: string;
  category: string;
  created_by: number;
  author_name: string;
  created_at: string;
}

interface FeedbackRecord {
  id: number;
  user_id: number;
  course_id: number | null;
  subject: string;
  message: string;
  reply: string | null;
  replied_by_name: string | null;
  replied_at: string | null;
  created_at: string;
}

interface DatabaseState {
  nextIds: {
    users: number;
    courses: number;
    lessons: number;
    enrollments: number;
    attendance: number;
    payments: number;
    announcements: number;
    feedback: number;
  };
  users: UserRecord[];
  courses: CourseRecord[];
  lessons: LessonRecord[];
  enrollments: EnrollmentRecord[];
  attendance: AttendanceRecord[];
  payments: PaymentRecord[];
  announcements: AnnouncementRecord[];
  feedback: FeedbackRecord[];
}

interface AuthUserPayload {
  id: number;
  role: Role;
  full_name: string;
  student_code: string;
}

interface AuthenticatedRequest extends Request {
  user?: AuthUserPayload;
}

const PORT = Number(process.env.PORT) || 3000;
const SESSION_SECRET = process.env.SESSION_SECRET || crypto.randomBytes(32).toString('hex');
const ENV_ADMIN_PASSCODE = (process.env.ADMIN_PASSCODE || '').trim();

const DATA_DIR = path.resolve(__dirname, 'data');
const STORE_PATH = path.resolve(DATA_DIR, 'twahirah_store.json');

function createSeedState(): DatabaseState {
  const now = new Date().toISOString();
  return {
    nextIds: {
      users: 1,
      courses: 5,
      lessons: 17,
      enrollments: 1,
      attendance: 1,
      payments: 1,
      announcements: 4,
      feedback: 1,
    },
    users: [],
    courses: [
      {
        id: 1,
        title: 'Foundations of Tajweed & Quran Recitation',
        category: 'Quran & Tajweed',
        level: 'Beginner – Intermediate',
        instructor_name: 'Ustadh Yusuf Ssekandi',
        fee_ugx: 85000,
        duration_weeks: 10,
        schedule_label: 'Sat & Sun · 08:30 EAT',
        description:
          'Master accurate letter articulation (Makharij), essential characteristics (Sifaat), Noon Sakinah and Meem Sakinah rules, and measured recitation rhythm with guided practice on Juz Amma.',
        image_url: '/src/assets/images/course_quran_tajweed_1797845151297.jpg',
        featured: true,
      },
      {
        id: 2,
        title: 'Classical Arabic for Reading & Comprehension',
        category: 'Arabic Language',
        level: 'Foundation',
        instructor_name: 'Ustadha Amina Nakato',
        fee_ugx: 110000,
        duration_weeks: 12,
        schedule_label: 'Tue & Thu · 18:00 EAT',
        description:
          'Build functional Arabic literacy from core grammar (Nahw) and word patterns (Sarf) directly through Quranic vocabulary, everyday expressions, and structured reading passages.',
        image_url: '/src/assets/images/course_arabic_calligraphy_1797845151367.jpg',
        featured: true,
      },
      {
        id: 3,
        title: 'Fiqh of Worship & Daily Practice',
        category: 'Fiqh & Aqeedah',
        level: 'All Levels',
        instructor_name: 'Sheikh Ibrahim Mukasa',
        fee_ugx: 75000,
        duration_weeks: 8,
        schedule_label: 'Wed · 19:00 EAT',
        description:
          'Clear, practical instruction on purification (Taharah), prayer (Salah), fasting (Sawm), Zakah obligations, and common contemporary questions drawn from classical jurisprudence.',
        image_url: '/src/assets/images/course_fiqh_library_1797845151572.jpg',
        featured: false,
      },
      {
        id: 4,
        title: 'Prophetic Biography (Seerah) & Character',
        category: 'Seerah & History',
        level: 'Open Access',
        instructor_name: 'Ustadh Bilal Kizza',
        fee_ugx: 0,
        duration_weeks: 6,
        schedule_label: 'Fri · After Maghrib',
        description:
          'Walk through the Makkan and Madinan chapters of the Prophet’s life with reflections on mercy, resilience, community building, and ethical leadership in modern daily life.',
        image_url: '/src/assets/images/course_seerah_manuscript_1797845152134.jpg',
        featured: true,
      },
    ],
    lessons: [
      {
        id: 1,
        course_id: 1,
        module_number: 1,
        title: 'Introduction to Tajweed & Sincere Intention',
        lesson_type: 'reading',
        duration_minutes: 18,
        media_url: null,
        arabic_excerpt: 'وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا',
        transliteration: 'Wa rattilil-Qur’ana tarteela',
        english_translation: 'And recite the Quran with measured recitation. (Surah Al-Muzzammil 73:4)',
        summary:
          'An orientation to the purpose of Tajweed, distinguishing clear mistakes (Lahn Jali) from subtle mistakes (Lahn Khafi), and establishing a calm daily recitation routine.',
        key_points: [
          'Tajweed safeguards both pronunciation and meaning of every verse.',
          'Recite slowly with presence of heart rather than chasing speed.',
          'Practice aloud for 15 minutes daily and record one passage weekly.',
        ],
        created_by_name: 'Ustadh Yusuf Ssekandi',
        created_at: now,
      },
      {
        id: 2,
        course_id: 1,
        module_number: 2,
        title: 'Makharij al-Huruf: Throat & Tongue Articulation',
        lesson_type: 'audio',
        duration_minutes: 24,
        media_url: null,
        arabic_excerpt: 'ء هـ · ع ح · غ خ',
        transliteration: 'Hamzah & Ha · Ayn & Ha · Ghayn & Kha',
        english_translation: 'The six throat letters arranged from deepest throat to upper throat.',
        summary:
          'Guided listening drills isolating the three articulation zones of the throat so each letter carries its distinct tone without strain or tension.',
        key_points: [
          'Lower throat: Hamzah (ء) and Ha (هـ).',
          'Middle throat: Ayn (ع) and smooth Ha (ح).',
          'Upper throat: Ghayn (غ) and Kha (خ).',
        ],
        created_by_name: 'Ustadh Yusuf Ssekandi',
        created_at: now,
      },
      {
        id: 3,
        course_id: 1,
        module_number: 3,
        title: 'Rules of Noon Sakinah & Tanween (Izhar & Idgham)',
        lesson_type: 'video',
        duration_minutes: 32,
        media_url: null,
        arabic_excerpt: 'مِنْ خَوْفٍ · مِن رَّبِّهِمْ',
        transliteration: 'Min khawf · Mir-rabbihim',
        english_translation: 'Clear pronunciation before throat letters; merging into letters of YARMALOON.',
        summary:
          'Step-by-step demonstration showing when to pronounce the Noon clearly (Izhar) versus blending smoothly with or without nasalization (Idgham with Ghunnah / without Ghunnah).',
        key_points: [
          'Izhar occurs before the six throat letters with no extra hold.',
          'Idgham with Ghunnah holds a 2-count nasal resonance on ي ن م و.',
          'Idgham without Ghunnah merges completely into ل and ر.',
        ],
        created_by_name: 'Ustadh Yusuf Ssekandi',
        created_at: now,
      },
      {
        id: 4,
        course_id: 1,
        module_number: 4,
        title: 'Applied Recitation Clinic: Surah Al-Fatihah',
        lesson_type: 'audio',
        duration_minutes: 21,
        media_url: null,
        arabic_excerpt: 'اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ',
        transliteration: 'Ihdinas-siratal-mustaqeem',
        english_translation: 'Guide us to the straight path. (Surah Al-Fatihah 1:6)',
        summary:
          'Verse-by-verse check of heavy letters, balanced elongation on Al-Madd al-Lazim in verse 7, and clean stopping points.',
        key_points: [
          'Maintain crisp heavy quality on ص in الصِّرَاطَ without rounding the lips.',
          'Hold the mandatory 6-count stretch on الضَّالِّينَ evenly.',
          'Avoid rushing the ending letter Nun during stops.',
        ],
        created_by_name: 'Ustadh Yusuf Ssekandi',
        created_at: now,
      },
      {
        id: 5,
        course_id: 2,
        module_number: 1,
        title: 'The Three Parts of Speech: Ism, Fi’l, and Harf',
        lesson_type: 'reading',
        duration_minutes: 20,
        media_url: null,
        arabic_excerpt: 'الْكَلِمَةُ: اسْمٌ وَفِعْلٌ وَحَرْفٌ',
        transliteration: 'Al-kalimatu: ismun wa fi’lun wa harf',
        english_translation: 'Every Arabic word is a noun, a verb, or a particle.',
        summary:
          'Learn how recognizing the three classical word categories immediately unlocks sentence structure across Quranic verses and everyday texts.',
        key_points: [
          'Nouns (Ism) accept Al- (ال), tanween, or follow prepositions.',
          'Verbs (Fi’l) express actions anchored in past, present, or command tense.',
          'Particles (Harf) link meanings together, such as فِي (in) and إِلَى (to).',
        ],
        created_by_name: 'Ustadha Amina Nakato',
        created_at: now,
      },
      {
        id: 6,
        course_id: 2,
        module_number: 2,
        title: 'Definite & Indefinite Nouns with Core Vocabulary',
        lesson_type: 'audio',
        duration_minutes: 22,
        media_url: null,
        arabic_excerpt: 'كِتَابٌ · الْكِتَابُ · مَسْجِدٌ · الْمَسْجِدُ',
        transliteration: 'Kitabun · Al-kitabu · Masjidun · Al-masjidu',
        english_translation: 'A book · The book · A mosque · The mosque.',
        summary:
          'Audio pronunciation guide contrasting sun letters (Huruf Shamsiyyah) and moon letters (Huruf Qamariyyah) across 30 high-frequency words.',
        key_points: [
          'Adding ال removes tanween automatically.',
          'Moon letters articulate the lam clearly (Al-Qamar).',
          'Sun letters double the following consonant (Ash-Shams).',
        ],
        created_by_name: 'Ustadha Amina Nakato',
        created_at: now,
      },
      {
        id: 7,
        course_id: 2,
        module_number: 3,
        title: 'Constructing Nominal Sentences (Jumla Ismiyyah)',
        lesson_type: 'video',
        duration_minutes: 28,
        media_url: null,
        arabic_excerpt: 'الْعِلْمُ نُورٌ',
        transliteration: 'Al-‘ilmu noorun',
        english_translation: 'Knowledge is light.',
        summary:
          'Discover how Arabic expresses "is / are" effortlessly by pairing a definite subject (Mubtada) with an indefinite predicate (Khabar).',
        key_points: [
          'Both Mubtada and Khabar carry the nominative case (Raf’).',
          'Matching gender and number keeps every nominal sentence natural.',
          'Practice reading 10 short Quranic nominal clauses aloud.',
        ],
        created_by_name: 'Ustadha Amina Nakato',
        created_at: now,
      },
      {
        id: 8,
        course_id: 2,
        module_number: 4,
        title: 'Three-Letter Roots & Meaning Families',
        lesson_type: 'reading',
        duration_minutes: 26,
        media_url: null,
        arabic_excerpt: 'ع - ل - م : عِلْم · عَالِم · تَعْلِيم · مُعَلِّم',
        transliteration: '‘A-L-M: ‘Ilm · ‘Alim · Ta’leem · Mu’allim',
        english_translation: 'Knowledge · Scholar · Education · Teacher.',
        summary:
          'See how one three-letter root generates dozens of related nouns and verbs so your reading comprehension expands exponentially.',
        key_points: [
          'Spot root letters by peeling away common prefixes and suffixes.',
          'Keep a two-column vocabulary notebook sorted by root.',
          'Trace five roots appearing across Surah Al-‘Alaq.',
        ],
        created_by_name: 'Ustadha Amina Nakato',
        created_at: now,
      },
      {
        id: 9,
        course_id: 3,
        module_number: 1,
        title: 'Principles of Taharah & Performing Wudu Correctly',
        lesson_type: 'reading',
        duration_minutes: 19,
        media_url: null,
        arabic_excerpt: 'الطُّهُورُ شَطْرُ الْإِيمَانِ',
        transliteration: 'At-tuhooru shatrul-iman',
        english_translation: 'Purity is half of faith. (Sahih Muslim)',
        summary:
          'A clear breakdown of obligatory pillars versus Sunnah acts in ablution, water types, and practical rulings on wiping over socks.',
        key_points: [
          'Distinguish between the 4 core Quranic pillars and prophetic enhancements.',
          'Conserve water during ablution as taught by the Sunnah.',
          'Understand what invalidates Wudu and what requires only renewal.',
        ],
        created_by_name: 'Sheikh Ibrahim Mukasa',
        created_at: now,
      },
      {
        id: 10,
        course_id: 3,
        module_number: 2,
        title: 'Pillars, Conditions & Tranquility in Salah',
        lesson_type: 'video',
        duration_minutes: 34,
        media_url: null,
        arabic_excerpt: 'أَقِيمُوا الصَّلَاةَ',
        transliteration: 'Aqeemus-salah',
        english_translation: 'Establish the prayer. (Surah Al-Baqarah 2:43)',
        summary:
          'Detailed walkthrough of prayer times, proper covering, composure (Tuma’ninah) in bowing and prostration, and rectifying forgetfulness (Sujud as-Sahw).',
        key_points: [
          'Pause steadily in every posture until bones settle comfortably.',
          'Learn the conditions required before beginning the opening Takbir.',
          'Apply the simple Sujud as-Sahw rules with calm certainty.',
        ],
        created_by_name: 'Sheikh Ibrahim Mukasa',
        created_at: now,
      },
      {
        id: 11,
        course_id: 3,
        module_number: 3,
        title: 'Understanding Zakah Calculation & Eligible Recipients',
        lesson_type: 'reading',
        duration_minutes: 25,
        media_url: null,
        arabic_excerpt: 'وَآتُوا الزَّكَاةَ',
        transliteration: 'Wa atuz-zakah',
        english_translation: 'And give Zakah. (Surah Al-Baqarah 2:43)',
        summary:
          'Step-by-step guidance on Nisab thresholds, the lunar year (Hawl), zakatable assets including savings and business stock, and local charitable distribution.',
        key_points: [
          'Standard Zakah rate is 2.5% of qualifying wealth held for one lunar year.',
          'Track cash, gold, silver, and inventory separately from personal essentials.',
          'Eight categories of recipients are clearly defined in Surah At-Tawbah 9:60.',
        ],
        created_by_name: 'Sheikh Ibrahim Mukasa',
        created_at: now,
      },
      {
        id: 12,
        course_id: 3,
        module_number: 4,
        title: 'Fasting in Ramadan: Etiquette, Exemptions & Fidyah',
        lesson_type: 'audio',
        duration_minutes: 22,
        media_url: null,
        arabic_excerpt: 'يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ',
        transliteration: 'Ya ayyuhalladhina amanu kutiba ‘alaykumus-siyam',
        english_translation: 'O you who believe, fasting has been prescribed for you. (Surah Al-Baqarah 2:183)',
        summary:
          'Practical rulings on intention, Suhoor, travelers, elders, nursing mothers, and turning Ramadan into a lasting renewal of character.',
        key_points: [
          'Establish intention before dawn each day (or at the start of the month).',
          'Recognize mercy-based exemptions for illness and travel.',
          'Pair physical restraint with guarding speech and generous charity.',
        ],
        created_by_name: 'Sheikh Ibrahim Mukasa',
        created_at: now,
      },
      {
        id: 13,
        course_id: 4,
        module_number: 1,
        title: 'Early Life in Makkah & Trustworthiness (Al-Amin)',
        lesson_type: 'reading',
        duration_minutes: 17,
        media_url: null,
        arabic_excerpt: 'وَإِنَّكَ لَعَلَىٰ خُلُقٍ عَظِيمٍ',
        transliteration: 'Wa innaka la‘ala khuluqin ‘azeem',
        english_translation: 'And indeed, you are of a great moral character. (Surah Al-Qalam 68:4)',
        summary:
          'Exploring the forty years prior to revelation: uprightness in trade, compassion toward the vulnerable, and earning universal trust as Al-Amin.',
        key_points: [
          'Character and honesty formed the foundation before public calling began.',
          'Participation in Hilf al-Fudul models standing for justice in community life.',
          'Reflect on reliability as an act of everyday worship.',
        ],
        created_by_name: 'Ustadh Bilal Kizza',
        created_at: now,
      },
      {
        id: 14,
        course_id: 4,
        module_number: 2,
        title: 'First Revelation in Cave Hira & Family Support',
        lesson_type: 'audio',
        duration_minutes: 21,
        media_url: null,
        arabic_excerpt: 'اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ',
        transliteration: 'Iqra’ bismi rabbikalladhi khalaq',
        english_translation: 'Read in the name of your Lord who created. (Surah Al-‘Alaq 96:1)',
        summary:
          'Reflections on the moment of revelation, Khadijah’s (may Allah be pleased with her) steadfast encouragement, and the central dignity of learning.',
        key_points: [
          'The first command in the Quran honored reading and seeking knowledge.',
          'Supportive family relationships anchor people through weighty responsibilities.',
          'Quiet humility always preceded public leadership.',
        ],
        created_by_name: 'Ustadh Bilal Kizza',
        created_at: now,
      },
      {
        id: 15,
        course_id: 4,
        module_number: 3,
        title: 'The Hijrah & Building Community in Madinah',
        lesson_type: 'video',
        duration_minutes: 30,
        media_url: null,
        arabic_excerpt: 'إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ',
        transliteration: 'Innamal-mu’minoona ikhwah',
        english_translation: 'The believers are but brothers. (Surah Al-Hujurat 49:10)',
        summary:
          'How establishing the mosque, pairing the Muhajirun and Ansar in brotherhood, and drafting the Charter of Madinah fostered lasting cohesion.',
        key_points: [
          'Faithful planning and trust in Allah work hand in hand.',
          'The prophetic mosque served simultaneously as sanctuary, school, and aid center.',
          'Brotherhood was practiced concretely through hospitality and mutual support.',
        ],
        created_by_name: 'Ustadh Bilal Kizza',
        created_at: now,
      },
      {
        id: 16,
        course_id: 4,
        module_number: 4,
        title: 'Mercy in Victory & Lessons for Contemporary Life',
        lesson_type: 'reading',
        duration_minutes: 20,
        media_url: null,
        arabic_excerpt: 'وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً لِّلْعَالَمِينَ',
        transliteration: 'Wa ma arsalnaka illa rahmatan lil-‘alameen',
        english_translation: 'And We have not sent you except as a mercy to the worlds. (Surah Al-Anbiya 21:107)',
        summary:
          'From the amnesty at Makkah to the Farewell Sermon, distilling enduring ethical principles of dignity, forgiveness, and stewardship.',
        key_points: [
          'True strength chooses forgiveness when retaliation is within reach.',
          'The Farewell Sermon affirmed universal human equality and dignity.',
          'Carry one concrete prophetic habit into your home or workplace this week.',
        ],
        created_by_name: 'Ustadh Bilal Kizza',
        created_at: now,
      },
    ],
    enrollments: [],
    attendance: [],
    payments: [],
    announcements: [
      {
        id: 1,
        title: 'New Term Registration & Orientation',
        body: 'Assalamu Alaikum. Term enrollment is now open across Quran & Tajweed, Classical Arabic, Fiqh of Worship, and Seerah. Free access is active immediately for the Prophetic Biography course.',
        category: 'Academic Calendar',
        created_by: 0,
        author_name: 'Twahirah Academic Office',
        created_at: new Date(Date.now() - 1000 * 60 * 60 * 36).toISOString(),
      },
      {
        id: 2,
        title: 'Mobile Money Tuition Verification Window',
        body: 'After sending tuition via MTN MoMo or Airtel Money, submit your transaction reference under Mobile Money & Receipts. Accounts are verified every evening between 18:00 and 21:00 EAT with downloadable receipts.',
        category: 'Payments',
        created_by: 0,
        author_name: 'Center Bursar',
        created_at: new Date(Date.now() - 1000 * 60 * 60 * 14).toISOString(),
      },
      {
        id: 3,
        title: 'Friday Evening Seerah Halaqah',
        body: 'Our weekly open Seerah session convenes every Friday after Maghrib in the main study courtyard. Students enrolled online can review the lesson notes and audio summaries immediately afterward.',
        category: 'Community',
        created_by: 0,
        author_name: 'Ustadh Bilal Kizza',
        created_at: new Date(Date.now() - 1000 * 60 * 60 * 4).toISOString(),
      },
    ],
    feedback: [],
  };
}

function loadDatabase(): DatabaseState {
  try {
    if (fs.existsSync(STORE_PATH)) {
      const raw = fs.readFileSync(STORE_PATH, 'utf8');
      const parsed = JSON.parse(raw) as DatabaseState;
      if (parsed && Array.isArray(parsed.courses) && Array.isArray(parsed.lessons)) {
        return parsed;
      }
    }
  } catch {
    // Re-seed if file is unreadable
  }
  const initial = createSeedState();
  saveDatabase(initial);
  return initial;
}

function saveDatabase(state: DatabaseState): void {
  if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
  }
  const tmpPath = path.resolve(DATA_DIR, `twahirah_store.${process.pid}.tmp`);
  fs.writeFileSync(tmpPath, JSON.stringify(state, null, 2), 'utf8');
  fs.renameSync(tmpPath, STORE_PATH);
}

let db: DatabaseState = loadDatabase();

function hashPassword(password: string): string {
  const salt = crypto.randomBytes(16).toString('hex');
  const derived = crypto.scryptSync(password, salt, 64).toString('hex');
  return `${salt}:${derived}`;
}

function verifyPassword(password: string, storedHash: string): boolean {
  const parts = storedHash.split(':');
  if (parts.length !== 2) return false;
  const [salt, keyHex] = parts;
  const derived = crypto.scryptSync(password, salt, 64);
  const keyBuf = Buffer.from(keyHex, 'hex');
  if (derived.length !== keyBuf.length) return false;
  return crypto.timingSafeEqual(derived, keyBuf);
}

function signToken(payload: AuthUserPayload): string {
  const exp = Math.floor(Date.now() / 1000) + 60 * 60 * 24 * 7; // 7 days
  const body = Buffer.from(JSON.stringify({ ...payload, exp })).toString('base64url');
  const sig = crypto.createHmac('sha256', SESSION_SECRET).update(body).digest('base64url');
  return `${body}.${sig}`;
}

function verifyToken(token: string): AuthUserPayload | null {
  const parts = token.split('.');
  if (parts.length !== 2) return null;
  const [body, sig] = parts;
  const expected = crypto.createHmac('sha256', SESSION_SECRET).update(body).digest('base64url');
  const sigBuf = Buffer.from(sig);
  const expBuf = Buffer.from(expected);
  if (sigBuf.length !== expBuf.length || !crypto.timingSafeEqual(sigBuf, expBuf)) {
    return null;
  }
  try {
    const parsed = JSON.parse(Buffer.from(body, 'base64url').toString('utf8')) as AuthUserPayload & { exp?: number };
    if (!parsed.exp || parsed.exp < Math.floor(Date.now() / 1000)) {
      return null;
    }
    return {
      id: parsed.id,
      role: parsed.role,
      full_name: parsed.full_name,
      student_code: parsed.student_code,
    };
  } catch {
    return null;
  }
}

function sanitizeUser(u: UserRecord) {
  return {
    id: u.id,
    full_name: u.full_name,
    phone_number: u.phone_number,
    email: u.email,
    role: u.role,
    student_code: u.student_code,
    created_at: u.created_at,
  };
}

function normalizePhone(phone: string): string {
  return phone.replace(/[\s\-()]/g, '').trim();
}

function generateStudentCode(id: number, role: Role): string {
  const year = new Date().getFullYear();
  const prefix = role === 'admin' ? 'ADM' : role === 'teacher' ? 'TCH' : 'TWH';
  return `${prefix}-${year}-${String(id).padStart(4, '0')}`;
}

function isSafeHttpUrl(raw: unknown): raw is string {
  if (typeof raw !== 'string' || !raw.trim()) return false;
  try {
    const parsed = new URL(raw.trim());
    return parsed.protocol === 'http:' || parsed.protocol === 'https:';
  } catch {
    return false;
  }
}

function hasClaimedAdmin(): boolean {
  return db.users.some((u) => u.role === 'admin');
}

function authenticateToken(req: AuthenticatedRequest, res: Response, next: NextFunction): void {
  const header = req.headers.authorization;
  if (!header || !header.startsWith('Bearer ')) {
    res.status(401).json({ message: 'Authentication required. Please sign in.' });
    return;
  }
  const token = header.slice(7).trim();
  const payload = verifyToken(token);
  if (!payload) {
    res.status(401).json({ message: 'Session expired or invalid. Please sign in again.' });
    return;
  }
  req.user = payload;
  next();
}

function requireRole(...roles: Role[]) {
  return (req: AuthenticatedRequest, res: Response, next: NextFunction): void => {
    if (!req.user || !roles.includes(req.user.role)) {
      res.status(403).json({ message: 'You do not have permission to perform this action.' });
      return;
    }
    next();
  };
}

const app = express();
app.use(express.json({ limit: '1mb' }));

// Health check
app.get('/api/health', (_req, res) => {
  res.json({ status: 'ok' });
});

// Admin setup status (no secret leakage)
app.get('/api/auth/setup-status', (_req, res) => {
  res.json({
    adminSetupRequired: !ENV_ADMIN_PASSCODE && !hasClaimedAdmin(),
    envAdminConfigured: Boolean(ENV_ADMIN_PASSCODE),
    hasAdmin: hasClaimedAdmin() || Boolean(ENV_ADMIN_PASSCODE),
  });
});

// One-time inline admin claim when ADMIN_PASSCODE is unset and no admin exists
app.post('/api/auth/claim-admin', (req, res) => {
  if (ENV_ADMIN_PASSCODE) {
    res.status(403).json({ message: 'Admin passcode is managed via server environment configuration.' });
    return;
  }
  if (hasClaimedAdmin()) {
    res.status(409).json({ message: 'An administrator account has already been set up.' });
    return;
  }

  const fullName = String(req.body?.full_name || '').trim();
  const phone = normalizePhone(String(req.body?.phone_number || ''));
  const emailRaw = req.body?.email ? String(req.body.email).trim().toLowerCase() : null;
  const password = String(req.body?.password || '');

  if (fullName.length < 3) {
    res.status(400).json({ message: 'Enter administrator full name (at least 3 characters).' });
    return;
  }
  if (phone.length < 9) {
    res.status(400).json({ message: 'Enter a valid phone number.' });
    return;
  }
  if (password.length < 8) {
    res.status(400).json({ message: 'Administrator password must be at least 8 characters.' });
    return;
  }

  const conflict = db.users.find(
    (u) => normalizePhone(u.phone_number) === phone || (emailRaw && u.email === emailRaw)
  );
  if (conflict) {
    res.status(409).json({ message: 'That phone number or email is already registered.' });
    return;
  }

  const id = db.nextIds.users++;
  const user: UserRecord = {
    id,
    full_name: fullName,
    phone_number: phone,
    email: emailRaw,
    password_hash: hashPassword(password),
    role: 'admin',
    student_code: generateStudentCode(id, 'admin'),
    created_at: new Date().toISOString(),
  };
  db.users.push(user);
  saveDatabase(db);

  const token = signToken({
    id: user.id,
    role: user.role,
    full_name: user.full_name,
    student_code: user.student_code,
  });

  res.status(201).json({ token, user: sanitizeUser(user) });
});

// Self-registration (students)
app.post('/api/auth/register', (req, res) => {
  const fullName = String(req.body?.full_name || '').trim();
  const phone = normalizePhone(String(req.body?.phone_number || ''));
  const emailRaw = req.body?.email ? String(req.body.email).trim().toLowerCase() : null;
  const password = String(req.body?.password || '');

  if (fullName.length < 3) {
    res.status(400).json({ message: 'Full name must be at least 3 characters.' });
    return;
  }
  if (phone.length < 9) {
    res.status(400).json({ message: 'Enter a valid Mobile Money / phone number.' });
    return;
  }
  if (password.length < 6) {
    res.status(400).json({ message: 'Password must be at least 6 characters.' });
    return;
  }
  if (emailRaw && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailRaw)) {
    res.status(400).json({ message: 'Enter a valid email address.' });
    return;
  }

  const existing = db.users.find(
    (u) => normalizePhone(u.phone_number) === phone || (emailRaw && u.email === emailRaw)
  );
  if (existing) {
    res.status(409).json({ message: 'An account with this phone number or email already exists.' });
    return;
  }

  const id = db.nextIds.users++;
  const user: UserRecord = {
    id,
    full_name: fullName,
    phone_number: phone,
    email: emailRaw,
    password_hash: hashPassword(password),
    role: 'student',
    student_code: generateStudentCode(id, 'student'),
    created_at: new Date().toISOString(),
  };
  db.users.push(user);

  // Automatically enroll new students in the open-access Seerah course so My Learning feels alive immediately
  db.enrollments.push({
    id: db.nextIds.enrollments++,
    user_id: user.id,
    course_id: 4,
    status: 'active',
    enrolled_at: new Date().toISOString(),
    completed_lesson_ids: [],
  });

  saveDatabase(db);

  const token = signToken({
    id: user.id,
    role: user.role,
    full_name: user.full_name,
    student_code: user.student_code,
  });

  res.status(201).json({ token, user: sanitizeUser(user) });
});

// Login
app.post('/api/auth/login', (req, res) => {
  const rawIdentifier = String(req.body?.identifier || '').trim();
  const password = String(req.body?.password || '');

  if (!rawIdentifier || !password) {
    res.status(400).json({ message: 'Enter your phone number or email and password.' });
    return;
  }

  // Optional environment-configured admin override
  if (
    ENV_ADMIN_PASSCODE &&
    (rawIdentifier.toLowerCase() === 'admin' || rawIdentifier.toLowerCase() === 'admin@twahirah.org')
  ) {
    const a = Buffer.from(password);
    const b = Buffer.from(ENV_ADMIN_PASSCODE);
    if (a.length === b.length && crypto.timingSafeEqual(a, b)) {
      const envAdmin: AuthUserPayload = {
        id: 0,
        role: 'admin',
        full_name: 'Center Administrator',
        student_code: 'ADM-SYS',
      };
      const token = signToken(envAdmin);
      res.json({
        token,
        user: {
          ...envAdmin,
          phone_number: 'Admin Passcode',
          email: 'admin@twahirah.org',
          created_at: new Date().toISOString(),
        },
      });
      return;
    }
    res.status(401).json({ message: 'Invalid credentials.' });
    return;
  }

  const lowered = rawIdentifier.toLowerCase();
  const normalizedPhone = normalizePhone(rawIdentifier);
  const user = db.users.find(
    (u) => normalizePhone(u.phone_number) === normalizedPhone || (u.email && u.email.toLowerCase() === lowered)
  );

  if (!user || !verifyPassword(password, user.password_hash)) {
    res.status(401).json({ message: 'Invalid phone/email or password.' });
    return;
  }

  const token = signToken({
    id: user.id,
    role: user.role,
    full_name: user.full_name,
    student_code: user.student_code,
  });

  res.json({ token, user: sanitizeUser(user) });
});

app.get('/api/auth/me', authenticateToken, (req: AuthenticatedRequest, res) => {
  if (req.user?.id === 0 && req.user.role === 'admin') {
    res.json({
      user: {
        ...req.user,
        phone_number: 'Admin Passcode',
        email: 'admin@twahirah.org',
        created_at: new Date().toISOString(),
      },
    });
    return;
  }
  const user = db.users.find((u) => u.id === req.user?.id);
  if (!user) {
    res.status(404).json({ message: 'Account not found.' });
    return;
  }
  res.json({ user: sanitizeUser(user) });
});

// Public course catalog (safe metadata; lesson counts included)
app.get('/api/courses', (_req, res) => {
  const courses = db.courses.map((course) => {
    const lessonCount = db.lessons.filter((l) => l.course_id === course.id).length;
    const enrolledCount = db.enrollments.filter((e) => e.course_id === course.id).length;
    return { ...course, lesson_count: lessonCount, enrolled_count: enrolledCount };
  });
  res.json({ courses });
});

// Student's enrolled courses with computed progress
app.get('/api/courses/my-enrollments', authenticateToken, (req: AuthenticatedRequest, res) => {
  const userId = req.user!.id;
  const enrollments = db.enrollments
    .filter((e) => e.user_id === userId)
    .map((e) => {
      const course = db.courses.find((c) => c.id === e.course_id);
      const courseLessons = db.lessons.filter((l) => l.course_id === e.course_id);
      const total = courseLessons.length;
      const completed = e.completed_lesson_ids.filter((lid) =>
        courseLessons.some((l) => l.id === lid)
      ).length;
      const progress_pct = total > 0 ? Math.round((completed / total) * 100) : 0;
      const nextLesson = courseLessons.find((l) => !e.completed_lesson_ids.includes(l.id)) || courseLessons[0] || null;

      return {
        id: e.id,
        course_id: e.course_id,
        status: e.status,
        enrolled_at: e.enrolled_at,
        title: course?.title || 'Course',
        category: course?.category || '',
        level: course?.level || '',
        instructor_name: course?.instructor_name || '',
        fee_ugx: course?.fee_ugx ?? 0,
        schedule_label: course?.schedule_label || '',
        image_url: course?.image_url || '',
        lesson_count: total,
        completed_count: completed,
        progress_pct,
        next_lesson_title: nextLesson?.title || null,
      };
    });

  res.json({ enrollments });
});

// Enroll in a course
app.post('/api/courses/:courseId/enroll', authenticateToken, (req: AuthenticatedRequest, res) => {
  const courseId = Number(req.params.courseId);
  const course = db.courses.find((c) => c.id === courseId);
  if (!course) {
    res.status(404).json({ message: 'Course not found.' });
    return;
  }

  const userId = req.user!.id;
  const existing = db.enrollments.find((e) => e.user_id === userId && e.course_id === courseId);
  if (existing) {
    res.json({ enrollment: existing, message: 'You are already enrolled in this course.' });
    return;
  }

  const isFree = course.fee_ugx === 0 || req.user!.role !== 'student';
  const enrollment: EnrollmentRecord = {
    id: db.nextIds.enrollments++,
    user_id: userId,
    course_id: courseId,
    status: isFree ? 'active' : 'pending_payment',
    enrolled_at: new Date().toISOString(),
    completed_lesson_ids: [],
  };
  db.enrollments.push(enrollment);
  saveDatabase(db);

  res.status(201).json({
    enrollment,
    message: isFree
      ? 'Enrolled successfully. Your classroom is ready.'
      : 'Enrollment created. Submit a Mobile Money payment to activate full access.',
  });
});

// Curriculum lessons for a course
app.get('/api/courses/:courseId/lessons', authenticateToken, (req: AuthenticatedRequest, res) => {
  const courseId = Number(req.params.courseId);
  const course = db.courses.find((c) => c.id === courseId);
  if (!course) {
    res.status(404).json({ message: 'Course not found.' });
    return;
  }

  const enrollment = db.enrollments.find(
    (e) => e.user_id === req.user!.id && e.course_id === courseId
  );
  const isStaff = req.user!.role === 'admin' || req.user!.role === 'teacher';
  const hasFullAccess = isStaff || course.fee_ugx === 0 || enrollment?.status === 'active';

  const lessons = db.lessons
    .filter((l) => l.course_id === courseId)
    .sort((a, b) => a.module_number - b.module_number || a.id - b.id)
    .map((l, idx) => {
      const unlocked = hasFullAccess || idx === 0; // First lesson preview always available
      const completed = enrollment ? enrollment.completed_lesson_ids.includes(l.id) : false;
      return {
        ...l,
        unlocked,
        completed,
        summary: unlocked ? l.summary : 'Complete Mobile Money tuition verification to unlock this lesson.',
        arabic_excerpt: unlocked ? l.arabic_excerpt : null,
        transliteration: unlocked ? l.transliteration : null,
        english_translation: unlocked ? l.english_translation : null,
        key_points: unlocked ? l.key_points : [],
        media_url: unlocked ? l.media_url : null,
      };
    });

  res.json({
    course,
    enrollment: enrollment ? { id: enrollment.id, status: enrollment.status } : null,
    has_full_access: hasFullAccess,
    lessons,
  });
});

// Teacher/Admin: Add lesson
app.post(
  '/api/courses/:courseId/lessons',
  authenticateToken,
  requireRole('teacher', 'admin'),
  (req: AuthenticatedRequest, res) => {
    const courseId = Number(req.params.courseId);
    const course = db.courses.find((c) => c.id === courseId);
    if (!course) {
      res.status(404).json({ message: 'Course not found.' });
      return;
    }

    const title = String(req.body?.title || '').trim();
    const summary = String(req.body?.summary || '').trim();
    const lessonType = (['reading', 'audio', 'video'].includes(req.body?.lesson_type)
      ? req.body.lesson_type
      : 'reading') as LessonType;
    const durationMinutes = Math.max(1, Math.min(240, Number(req.body?.duration_minutes) || 20));
    const existingCount = db.lessons.filter((l) => l.course_id === courseId).length;
    const moduleNumber = Math.max(1, Number(req.body?.module_number) || existingCount + 1);

    let mediaUrl: string | null = null;
    if (req.body?.media_url && String(req.body.media_url).trim()) {
      if (!isSafeHttpUrl(req.body.media_url)) {
        res.status(400).json({ message: 'Media URL must start with http:// or https://.' });
        return;
      }
      mediaUrl = String(req.body.media_url).trim();
    }

    if (title.length < 3 || summary.length < 10) {
      res.status(400).json({ message: 'Provide a lesson title and concise study summary.' });
      return;
    }

    const keyPointsRaw = req.body?.key_points;
    const keyPoints = Array.isArray(keyPointsRaw)
      ? keyPointsRaw.map((p) => String(p).trim()).filter(Boolean).slice(0, 8)
      : String(keyPointsRaw || '')
          .split('\n')
          .map((p) => p.trim())
          .filter(Boolean)
          .slice(0, 8);

    const lesson: LessonRecord = {
      id: db.nextIds.lessons++,
      course_id: courseId,
      module_number: moduleNumber,
      title,
      lesson_type: lessonType,
      duration_minutes: durationMinutes,
      media_url: mediaUrl,
      arabic_excerpt: req.body?.arabic_excerpt ? String(req.body.arabic_excerpt).trim() : null,
      transliteration: req.body?.transliteration ? String(req.body.transliteration).trim() : null,
      english_translation: req.body?.english_translation
        ? String(req.body.english_translation).trim()
        : null,
      summary,
      key_points: keyPoints,
      created_by_name: req.user!.full_name,
      created_at: new Date().toISOString(),
    };

    db.lessons.push(lesson);
    saveDatabase(db);
    res.status(201).json({ lesson });
  }
);

// Toggle lesson completion
app.post('/api/lessons/:lessonId/complete', authenticateToken, (req: AuthenticatedRequest, res) => {
  const lessonId = Number(req.params.lessonId);
  const lesson = db.lessons.find((l) => l.id === lessonId);
  if (!lesson) {
    res.status(404).json({ message: 'Lesson not found.' });
    return;
  }

  let enrollment = db.enrollments.find(
    (e) => e.user_id === req.user!.id && e.course_id === lesson.course_id
  );
  if (!enrollment) {
    const course = db.courses.find((c) => c.id === lesson.course_id);
    enrollment = {
      id: db.nextIds.enrollments++,
      user_id: req.user!.id,
      course_id: lesson.course_id,
      status: course?.fee_ugx === 0 || req.user!.role !== 'student' ? 'active' : 'pending_payment',
      enrolled_at: new Date().toISOString(),
      completed_lesson_ids: [],
    };
    db.enrollments.push(enrollment);
  }

  const desiredCompleted =
    typeof req.body?.completed === 'boolean'
      ? req.body.completed
      : !enrollment.completed_lesson_ids.includes(lessonId);

  if (desiredCompleted && !enrollment.completed_lesson_ids.includes(lessonId)) {
    enrollment.completed_lesson_ids.push(lessonId);
  } else if (!desiredCompleted) {
    enrollment.completed_lesson_ids = enrollment.completed_lesson_ids.filter((id) => id !== lessonId);
  }
  saveDatabase(db);

  res.json({
    lesson_id: lessonId,
    completed: desiredCompleted,
    completed_lesson_ids: enrollment.completed_lesson_ids,
  });
});

// Attendance: student view
app.get('/api/attendance/my', authenticateToken, (req: AuthenticatedRequest, res) => {
  const userId = req.user!.id;
  const userEnrollments = db.enrollments.filter((e) => e.user_id === userId);
  const enrollmentMap = new Map(userEnrollments.map((e) => [e.id, e]));

  const records = db.attendance
    .filter((a) => enrollmentMap.has(a.enrollment_id))
    .map((a) => {
      const enr = enrollmentMap.get(a.enrollment_id)!;
      const course = db.courses.find((c) => c.id === enr.course_id);
      return {
        ...a,
        course_id: enr.course_id,
        course_title: course?.title || 'Course',
      };
    })
    .sort((a, b) => b.session_date.localeCompare(a.session_date));

  const summary = {
    present: records.filter((r) => r.status === 'present').length,
    late: records.filter((r) => r.status === 'late').length,
    excused: records.filter((r) => r.status === 'excused').length,
    absent: records.filter((r) => r.status === 'absent').length,
    total: records.length,
  };

  res.json({ records, summary });
});

// Attendance roster for teachers/admins
app.get(
  '/api/attendance/roster',
  authenticateToken,
  requireRole('teacher', 'admin'),
  (_req, res) => {
    const roster = db.enrollments
      .map((e) => {
        const student = db.users.find((u) => u.id === e.user_id);
        const course = db.courses.find((c) => c.id === e.course_id);
        if (!student || !course) return null;
        return {
          enrollment_id: e.id,
          student_id: student.id,
          student_name: student.full_name,
          student_code: student.student_code,
          course_id: course.id,
          course_title: course.title,
          enrollment_status: e.status,
        };
      })
      .filter((item): item is NonNullable<typeof item> => item !== null);

    const recent = db.attendance
      .slice()
      .sort((a, b) => b.session_date.localeCompare(a.session_date) || b.id - a.id)
      .slice(0, 40)
      .map((a) => {
        const enr = db.enrollments.find((e) => e.id === a.enrollment_id);
        const student = enr ? db.users.find((u) => u.id === enr.user_id) : undefined;
        const course = enr ? db.courses.find((c) => c.id === enr.course_id) : undefined;
        return {
          ...a,
          student_name: student?.full_name || 'Student',
          student_code: student?.student_code || '-',
          course_title: course?.title || 'Course',
        };
      });

    res.json({ roster, recent });
  }
);

// Mark attendance (exact route from user's backend continuation!)
app.post(
  '/api/attendance/mark',
  authenticateToken,
  requireRole('teacher', 'admin'),
  (req: AuthenticatedRequest, res) => {
    try {
      const enrollmentId = Number(req.body?.enrollment_id);
      const sessionDate = String(req.body?.session_date || '').trim();
      const status = req.body?.status as AttendanceStatus;
      const remarks = req.body?.remarks ? String(req.body.remarks).trim() : null;

      if (!Number.isInteger(enrollmentId) || !db.enrollments.some((e) => e.id === enrollmentId)) {
        res.status(400).json({ message: 'Valid enrollment is required.' });
        return;
      }
      if (!/^\d{4}-\d{2}-\d{2}$/.test(sessionDate)) {
        res.status(400).json({ message: 'Use YYYY-MM-DD format for session date.' });
        return;
      }
      if (!['present', 'absent', 'late', 'excused'].includes(status)) {
        res.status(400).json({ message: 'Status must be present, late, excused, or absent.' });
        return;
      }

      const existing = db.attendance.find(
        (a) => a.enrollment_id === enrollmentId && a.session_date === sessionDate
      );

      let record: AttendanceRecord;
      if (existing) {
        existing.status = status;
        existing.remarks = remarks;
        existing.marked_by = req.user!.id;
        existing.updated_at = new Date().toISOString();
        record = existing;
      } else {
        record = {
          id: db.nextIds.attendance++,
          enrollment_id: enrollmentId,
          session_date: sessionDate,
          status,
          remarks,
          marked_by: req.user!.id,
          updated_at: new Date().toISOString(),
        };
        db.attendance.push(record);
      }

      saveDatabase(db);
      res.status(201).json({ attendance: record });
    } catch {
      res.status(500).json({ message: 'Error marking attendance.' });
    }
  }
);

// Payments: student history
app.get('/api/payments/my', authenticateToken, (req: AuthenticatedRequest, res) => {
  const userId = req.user!.id;
  const user = db.users.find((u) => u.id === userId);
  const payments = db.payments
    .filter((p) => p.user_id === userId)
    .map((p) => {
      const course = db.courses.find((c) => c.id === p.course_id);
      return {
        ...p,
        course_title: course?.title || 'Course',
        student_name: user?.full_name || req.user!.full_name,
        student_code: user?.student_code || req.user!.student_code,
      };
    })
    .sort((a, b) => b.created_at.localeCompare(a.created_at));

  res.json({ payments });
});

// Payments: submit Mobile Money reference
app.post('/api/payments/submit', authenticateToken, (req: AuthenticatedRequest, res) => {
  const courseId = Number(req.body?.course_id);
  const course = db.courses.find((c) => c.id === courseId);
  if (!course) {
    res.status(404).json({ message: 'Select a valid course.' });
    return;
  }

  const provider = req.body?.provider === 'Airtel Money' ? 'Airtel Money' : 'MTN MoMo';
  const senderPhone = normalizePhone(String(req.body?.sender_phone || ''));
  const amountUgx = Math.round(Number(req.body?.amount_ugx) || 0);
  const transactionRef = String(req.body?.transaction_ref || '').trim().toUpperCase();
  const paymentDate = String(req.body?.payment_date || new Date().toISOString().slice(0, 10)).trim();
  const note = req.body?.note ? String(req.body.note).trim() : null;

  if (senderPhone.length < 9) {
    res.status(400).json({ message: 'Enter the Mobile Money phone number used.' });
    return;
  }
  if (amountUgx < 1000) {
    res.status(400).json({ message: 'Enter a valid UGX payment amount.' });
    return;
  }
  if (transactionRef.length < 5) {
    res.status(400).json({ message: 'Enter the Mobile Money transaction ID / reference.' });
    return;
  }

  const duplicate = db.payments.find(
    (p) => p.transaction_ref.toUpperCase() === transactionRef && p.status !== 'rejected'
  );
  if (duplicate) {
    res.status(409).json({ message: 'This transaction reference has already been submitted.' });
    return;
  }

  const payment: PaymentRecord = {
    id: db.nextIds.payments++,
    user_id: req.user!.id,
    course_id: courseId,
    provider,
    sender_phone: senderPhone,
    amount_ugx: amountUgx,
    transaction_ref: transactionRef,
    payment_date: /^\d{4}-\d{2}-\d{2}$/.test(paymentDate)
      ? paymentDate
      : new Date().toISOString().slice(0, 10),
    note,
    status: 'pending',
    receipt_number: null,
    verified_by: null,
    verified_at: null,
    admin_note: null,
    created_at: new Date().toISOString(),
  };

  // Ensure enrollment exists in pending_payment if not already active
  const existingEnrollment = db.enrollments.find(
    (e) => e.user_id === req.user!.id && e.course_id === courseId
  );
  if (!existingEnrollment) {
    db.enrollments.push({
      id: db.nextIds.enrollments++,
      user_id: req.user!.id,
      course_id: courseId,
      status: course.fee_ugx === 0 ? 'active' : 'pending_payment',
      enrolled_at: new Date().toISOString(),
      completed_lesson_ids: [],
    });
  }

  db.payments.push(payment);
  saveDatabase(db);

  res.status(201).json({ payment: { ...payment, course_title: course.title } });
});

// Admin: list all payments
app.get('/api/admin/payments', authenticateToken, requireRole('admin'), (_req, res) => {
  const payments = db.payments
    .map((p) => {
      const user = db.users.find((u) => u.id === p.user_id);
      const course = db.courses.find((c) => c.id === p.course_id);
      return {
        ...p,
        student_name: user?.full_name || 'Student',
        student_code: user?.student_code || '-',
        course_title: course?.title || 'Course',
      };
    })
    .sort((a, b) => b.created_at.localeCompare(a.created_at));

  res.json({ payments });
});

// Admin: verify or reject MoMo payment
app.post(
  '/api/admin/payments/:id/verify',
  authenticateToken,
  requireRole('admin'),
  (req: AuthenticatedRequest, res) => {
    const paymentId = Number(req.params.id);
    const payment = db.payments.find((p) => p.id === paymentId);
    if (!payment) {
      res.status(404).json({ message: 'Payment record not found.' });
      return;
    }

    const decision = req.body?.status === 'rejected' ? 'rejected' : 'verified';
    const adminNote = req.body?.admin_note ? String(req.body.admin_note).trim() : null;

    payment.status = decision;
    payment.verified_by = req.user!.id;
    payment.verified_at = new Date().toISOString();
    payment.admin_note = adminNote;

    if (decision === 'verified') {
      const year = new Date().getFullYear();
      payment.receipt_number = payment.receipt_number || `RCP-${year}-${String(payment.id).padStart(4, '0')}`;

      const enrollment = db.enrollments.find(
        (e) => e.user_id === payment.user_id && e.course_id === payment.course_id
      );
      if (enrollment) {
        enrollment.status = 'active';
      } else {
        db.enrollments.push({
          id: db.nextIds.enrollments++,
          user_id: payment.user_id,
          course_id: payment.course_id,
          status: 'active',
          enrolled_at: new Date().toISOString(),
          completed_lesson_ids: [],
        });
      }
    }

    saveDatabase(db);
    res.json({ payment });
  }
);

// Admin: manage users
app.get('/api/admin/users', authenticateToken, requireRole('admin'), (_req, res) => {
  res.json({
    users: db.users.map((u) => ({
      ...sanitizeUser(u),
      enrollment_count: db.enrollments.filter((e) => e.user_id === u.id).length,
    })),
  });
});

app.post('/api/admin/users', authenticateToken, requireRole('admin'), (req, res) => {
  const fullName = String(req.body?.full_name || '').trim();
  const phone = normalizePhone(String(req.body?.phone_number || ''));
  const emailRaw = req.body?.email ? String(req.body.email).trim().toLowerCase() : null;
  const password = String(req.body?.password || '');
  const role: Role =
    req.body?.role === 'admin' ? 'admin' : req.body?.role === 'teacher' ? 'teacher' : 'student';

  if (fullName.length < 3 || phone.length < 9 || password.length < 6) {
    res.status(400).json({ message: 'Provide valid full name, phone number, and password (min 6 chars).' });
    return;
  }

  const existing = db.users.find(
    (u) => normalizePhone(u.phone_number) === phone || (emailRaw && u.email === emailRaw)
  );
  if (existing) {
    res.status(409).json({ message: 'Phone number or email is already registered.' });
    return;
  }

  const id = db.nextIds.users++;
  const user: UserRecord = {
    id,
    full_name: fullName,
    phone_number: phone,
    email: emailRaw,
    password_hash: hashPassword(password),
    role,
    student_code: generateStudentCode(id, role),
    created_at: new Date().toISOString(),
  };
  db.users.push(user);
  saveDatabase(db);
  res.status(201).json({ user: sanitizeUser(user) });
});

// Community: Announcements
app.get('/api/community/announcements', authenticateToken, (_req, res) => {
  const announcements = db.announcements
    .slice()
    .sort((a, b) => b.created_at.localeCompare(a.created_at));
  res.json({ announcements });
});

// Exact route from user's backend snippet
app.post(
  '/api/community/announcements',
  authenticateToken,
  requireRole('admin', 'teacher'),
  (req: AuthenticatedRequest, res) => {
    try {
      const title = String(req.body?.title || '').trim();
      const body = String(req.body?.body || '').trim();
      const category = String(req.body?.category || 'General').trim();
      if (title.length < 3 || body.length < 5) {
        res.status(400).json({ message: 'Announcement title and body are required.' });
        return;
      }

      const announcement: AnnouncementRecord = {
        id: db.nextIds.announcements++,
        title,
        body,
        category: category || 'General',
        created_by: req.user!.id,
        author_name: req.user!.full_name,
        created_at: new Date().toISOString(),
      };
      db.announcements.push(announcement);
      saveDatabase(db);
      res.status(201).json({ announcement });
    } catch {
      res.status(500).json({ message: 'Error creating announcement.' });
    }
  }
);

// Community: Feedback
app.get('/api/community/feedback', authenticateToken, (req: AuthenticatedRequest, res) => {
  const isStaff = req.user!.role === 'admin' || req.user!.role === 'teacher';
  const items = db.feedback
    .filter((f) => isStaff || f.user_id === req.user!.id)
    .map((f) => {
      const user = db.users.find((u) => u.id === f.user_id);
      const course = f.course_id ? db.courses.find((c) => c.id === f.course_id) : undefined;
      return {
        ...f,
        student_name: user?.full_name || 'Student',
        student_code: user?.student_code || '-',
        course_title: course?.title || 'General Portal Inquiry',
      };
    })
    .sort((a, b) => b.created_at.localeCompare(a.created_at));

  res.json({ feedback: items });
});

app.post('/api/community/feedback', authenticateToken, (req: AuthenticatedRequest, res) => {
  try {
    const courseId = req.body?.course_id ? Number(req.body.course_id) : null;
    const subject = String(req.body?.subject || '').trim();
    const message = String(req.body?.message || '').trim();

    if (subject.length < 3 || message.length < 5) {
      res.status(400).json({ message: 'Enter a subject and your question or feedback.' });
      return;
    }

    const record: FeedbackRecord = {
      id: db.nextIds.feedback++,
      user_id: req.user!.id,
      course_id: courseId && db.courses.some((c) => c.id === courseId) ? courseId : null,
      subject,
      message,
      reply: null,
      replied_by_name: null,
      replied_at: null,
      created_at: new Date().toISOString(),
    };
    db.feedback.push(record);
    saveDatabase(db);
    res.status(201).json({ feedback: record });
  } catch {
    res.status(500).json({ message: 'Error submitting feedback.' });
  }
});

app.post(
  '/api/community/feedback/:id/reply',
  authenticateToken,
  requireRole('teacher', 'admin'),
  (req: AuthenticatedRequest, res) => {
    const feedbackId = Number(req.params.id);
    const record = db.feedback.find((f) => f.id === feedbackId);
    if (!record) {
      res.status(404).json({ message: 'Feedback entry not found.' });
      return;
    }
    const reply = String(req.body?.reply || '').trim();
    if (reply.length < 2) {
      res.status(400).json({ message: 'Enter a reply message.' });
      return;
    }

    record.reply = reply;
    record.replied_by_name = req.user!.full_name;
    record.replied_at = new Date().toISOString();
    saveDatabase(db);
    res.json({ feedback: record });
  }
);

async function startServer() {
  const isProd = process.env.NODE_ENV === 'production';

  if (!isProd) {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distPath = path.resolve(__dirname, 'dist');
    app.use(express.static(distPath));
    app.get('*', (_req, res) => {
      res.sendFile(path.resolve(distPath, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Twahirah Islamic Center server running on http://localhost:${PORT}`);
  });
}

startServer();
