package com.twahirah.center.data

import com.twahirah.center.model.AnnouncementRecord
import com.twahirah.center.model.CourseRecord
import com.twahirah.center.model.LessonRecord
import com.twahirah.center.model.LessonType
import com.twahirah.center.model.LivePlatform
import com.twahirah.center.model.LiveSessionRecord
import com.twahirah.center.model.Role
import com.twahirah.center.model.StudyMessageRecord
import com.twahirah.center.util.Formatters

object SeedData {
    const val CATALOG_VERSION = 2

    fun courses(): List<CourseRecord> = listOf(
        // ---- Zoom Programmes (UGX 70,000 / month) ----
        CourseRecord(
            id = 1,
            title = "Tilaawah Al-Quran (Qur'an Recitation)",
            category = "Zoom Programme",
            level = "All Levels",
            instructorName = "Twahirah Quran Faculty",
            feeUgx = 70000,
            durationWeeks = 12,
            scheduleLabel = "Live on Zoom · Monthly Plan",
            description = "Guided live Qur'an recitation focused on fluent reading, proper pauses, rhythm, and steady correction with experienced teachers. Certificate awarded upon completion.",
            imageKey = "quran",
            featured = true
        ),
        CourseRecord(
            id = 2,
            title = "Yassarnah Al-Quran (Arabic Reading & Writing)",
            category = "Zoom Programme",
            level = "Beginner",
            instructorName = "Twahirah Arabic Faculty",
            feeUgx = 70000,
            durationWeeks = 10,
            scheduleLabel = "Live on Zoom · Monthly Plan",
            description = "Step-by-step Arabic alphabet recognition, joining letters, vowel signs, and writing fundamentals designed to prepare learners for reading the Mushaf confidently.",
            imageKey = "arabic",
            featured = true
        ),
        CourseRecord(
            id = 3,
            title = "Tajweed",
            category = "Zoom Programme",
            level = "Beginner – Intermediate",
            instructorName = "Ustadh Yusuf Ssekandi",
            feeUgx = 70000,
            durationWeeks = 12,
            scheduleLabel = "Live on Zoom · Discounts Available",
            description = "Master accurate articulation points (Makharij), letter qualities (Sifaat), Noon and Meem Sakinah rules, and Madd. Selected multi-month payment plans available.",
            imageKey = "quran",
            featured = true
        ),
        CourseRecord(
            id = 4,
            title = "Hadith (Zoom Programme)",
            category = "Zoom Programme",
            level = "All Levels",
            instructorName = "Ustadh Bilal Kizza",
            feeUgx = 70000,
            durationWeeks = 12,
            scheduleLabel = "Live on Zoom · Monthly Plan",
            description = "Study authentic prophetic narrations covering faith, worship, ethics, and family life with clear explanation and practical application for everyday living.",
            imageKey = "hadith",
            featured = true
        ),
        CourseRecord(
            id = 5,
            title = "English Language (Zoom Programme)",
            category = "Zoom Programme",
            level = "Foundation – Intermediate",
            instructorName = "Twahirah Language Faculty",
            feeUgx = 70000,
            durationWeeks = 12,
            scheduleLabel = "Live on Zoom · Monthly Plan",
            description = "Structured reading, writing, grammar, listening, and spoken communication sessions on Zoom for students building confident everyday and academic English.",
            imageKey = "english",
            featured = false
        ),
        CourseRecord(
            id = 6,
            title = "Quran Memorisation (Zoom Programme)",
            category = "Zoom Programme",
            level = "All Levels",
            instructorName = "Twahirah Hifdh Faculty",
            feeUgx = 70000,
            durationWeeks = 24,
            scheduleLabel = "Live on Zoom · Discounts Available",
            description = "Structured Hifdh plan combining new memorisation (Sabaq), recent review (Sabqi), and long-term revision (Manzil) with live teacher hearing and progress tracking.",
            imageKey = "quran",
            featured = true
        ),
        CourseRecord(
            id = 7,
            title = "Arabic Language",
            category = "Zoom Programme",
            level = "Foundation – Intermediate",
            instructorName = "Ustadha Amina Nakato",
            feeUgx = 70000,
            durationWeeks = 12,
            scheduleLabel = "Live on Zoom · Monthly Plan",
            description = "Build functional Arabic literacy across core grammar (Nahw), word patterns (Sarf), Quranic vocabulary, and guided conversation passages.",
            imageKey = "arabic",
            featured = true
        ),
        CourseRecord(
            id = 8,
            title = "Swalah (Prayer)",
            category = "Zoom Programme",
            level = "All Levels",
            instructorName = "Sheikh Ibrahim Mukasa",
            feeUgx = 70000,
            durationWeeks = 8,
            scheduleLabel = "2d: 70k · 3d: 100k · 5d: 150k / mo",
            description = "Practical instruction on purification (Taharah), Wudu, pillars and Sunnahs of Salah, recitation inside prayer, and Sujud as-Sahw. Choose 2, 3, or 5 days weekly.",
            imageKey = "swalah",
            featured = true
        ),

        // ---- WhatsApp Programmes (UGX 40,000 / month) ----
        CourseRecord(
            id = 9,
            title = "Islamic Supplications (Duaa)",
            category = "WhatsApp Programme",
            level = "All Levels",
            instructorName = "Twahirah Islamic Faculty",
            feeUgx = 40000,
            durationWeeks = 8,
            scheduleLabel = "WhatsApp · Monthly Plan",
            description = "Daily authentic supplications from the Qur'an and Sunnah for morning, evening, prayer, travel, and family life with audio pronunciation and English meanings.",
            imageKey = "duaa",
            featured = true
        ),
        CourseRecord(
            id = 10,
            title = "Tafseer",
            category = "WhatsApp Programme",
            level = "All Levels",
            instructorName = "Sheikh Ibrahim Mukasa",
            feeUgx = 40000,
            durationWeeks = 12,
            scheduleLabel = "WhatsApp · Monthly Plan",
            description = "Accessible chapter-by-chapter explanation of Qur'anic meanings, historical context, and timeless lessons delivered conveniently via structured WhatsApp study groups.",
            imageKey = "fiqh",
            featured = false
        ),
        CourseRecord(
            id = 11,
            title = "Hadith (WhatsApp Programme)",
            category = "WhatsApp Programme",
            level = "All Levels",
            instructorName = "Ustadh Bilal Kizza",
            feeUgx = 40000,
            durationWeeks = 12,
            scheduleLabel = "WhatsApp · Monthly Plan",
            description = "Concise daily Hadith lessons on character, sincerity, kindness, and Islamic etiquette with voice notes, Arabic text, and guided reflection.",
            imageKey = "hadith",
            featured = false
        ),
        CourseRecord(
            id = 12,
            title = "English Language (WhatsApp Programme)",
            category = "WhatsApp Programme",
            level = "Foundation",
            instructorName = "Twahirah Language Faculty",
            feeUgx = 40000,
            durationWeeks = 12,
            scheduleLabel = "WhatsApp · Monthly Plan",
            description = "Flexible daily vocabulary, grammar drills, pronunciation voice notes, and practical sentence building delivered right on WhatsApp.",
            imageKey = "english",
            featured = false
        ),
        CourseRecord(
            id = 13,
            title = "Hifdh Al-Quran (WhatsApp Memorisation)",
            category = "WhatsApp Programme",
            level = "All Levels",
            instructorName = "Twahirah Hifdh Faculty",
            feeUgx = 40000,
            durationWeeks = 24,
            scheduleLabel = "WhatsApp · Discounts Available",
            description = "Flexible voice-note memorisation track allowing learners to submit daily verses and receive teacher feedback. Multi-month discounts apply on eligible plans.",
            imageKey = "quran",
            featured = true
        ),
        CourseRecord(
            id = 14,
            title = "Yassarnah Al-Quran (WhatsApp Programme)",
            category = "WhatsApp Programme",
            level = "Beginner",
            instructorName = "Twahirah Arabic Faculty",
            feeUgx = 40000,
            durationWeeks = 10,
            scheduleLabel = "WhatsApp · Monthly Plan",
            description = "Learn Arabic letters, harakaat, and early reading exercises step-by-step through clear voice recordings and guided WhatsApp practice checks.",
            imageKey = "arabic",
            featured = false
        )
    )

    fun lessons(now: String = Formatters.nowIso()): List<LessonRecord> = listOf(
        // Course 1: Tilaawah Al-Quran
        LessonRecord(
            id = 1, courseId = 1, moduleNumber = 1,
            title = "Orientation to Measured Recitation (Tilaawah)",
            lessonType = LessonType.READING, durationMinutes = 18, mediaUrl = null,
            arabicExcerpt = "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
            transliteration = "Wa rattilil-Qur’ana tarteela",
            englishTranslation = "And recite the Qur'an with measured recitation. (Surah Al-Muzzammil 73:4)",
            summary = "Build a steady daily recitation habit with calm pacing, clear pronunciation, and consistent weekly teacher review.",
            keyPoints = listOf(
                "Recite with presence of heart rather than rushing through verses.",
                "Establish a fixed 15–20 minute daily reading window.",
                "Listen to a reliable reciter before reading aloud."
            ),
            createdByName = "Twahirah Quran Faculty", createdAt = now
        ),
        LessonRecord(
            id = 2, courseId = 1, moduleNumber = 2,
            title = "Recitation Clinic: Surah Al-Fatihah",
            lessonType = LessonType.AUDIO, durationMinutes = 22, mediaUrl = null,
            arabicExcerpt = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            transliteration = "Ihdinas-siratal-mustaqeem",
            englishTranslation = "Guide us to the straight path. (Surah Al-Fatihah 1:6)",
            summary = "Verse-by-verse check of vowel lengths, heavy letters, and smooth stopping points in Surah Al-Fatihah.",
            keyPoints = listOf(
                "Articulate each letter distinctly from beginning to end.",
                "Keep the 6-count stretch on الضَّالِّينَ balanced.",
                "Submit your recitation note during live Zoom sessions."
            ),
            createdByName = "Twahirah Quran Faculty", createdAt = now
        ),
        // Course 2: Yassarnah Al-Quran (Zoom)
        LessonRecord(
            id = 3, courseId = 2, moduleNumber = 1,
            title = "The Arabic Alphabet & Distinct Letter Sounds",
            lessonType = LessonType.READING, durationMinutes = 20, mediaUrl = null,
            arabicExcerpt = "أ ب ت ث ج ح خ",
            transliteration = "Alif · Ba · Ta · Tha · Jeem · Ha · Kha",
            englishTranslation = "The opening seven letters of the Arabic alphabet.",
            summary = "Learn letter recognition, dot placement, and clear sound differentiation for the first group of Arabic letters.",
            keyPoints = listOf(
                "Pay close attention to dots distinguishing similar shapes.",
                "Practice writing each letter right-to-left on lined paper.",
                "Say each letter aloud three times to lock in the sound."
            ),
            createdByName = "Twahirah Arabic Faculty", createdAt = now
        ),
        LessonRecord(
            id = 4, courseId = 2, moduleNumber = 2,
            title = "Short Vowels: Fathah, Kasrah & Dammah",
            lessonType = LessonType.AUDIO, durationMinutes = 22, mediaUrl = null,
            arabicExcerpt = "بَ · بِ · بُ",
            transliteration = "Ba · Bi · Bu",
            englishTranslation = "Basic short vowel markings on the letter Ba.",
            summary = "Guided listening drills on crisp single-count short vowels without stretching them into long letters.",
            keyPoints = listOf(
                "Fathah sits above the letter for a light 'a' sound.",
                "Kasrah sits below the letter for a crisp 'i' sound.",
                "Dammah curls above the letter with rounded lips for 'u'."
            ),
            createdByName = "Twahirah Arabic Faculty", createdAt = now
        ),
        // Course 3: Tajweed
        LessonRecord(
            id = 5, courseId = 3, moduleNumber = 1,
            title = "Introduction to Tajweed & Sincere Intention",
            lessonType = LessonType.READING, durationMinutes = 18, mediaUrl = null,
            arabicExcerpt = "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
            transliteration = "Wa rattilil-Qur’ana tarteela",
            englishTranslation = "And recite the Qur'an with measured recitation. (Surah Al-Muzzammil 73:4)",
            summary = "Distinguishing clear mistakes (Lahn Jali) from subtle mistakes (Lahn Khafi) and safeguarding every letter's right.",
            keyPoints = listOf(
                "Tajweed protects both pronunciation and meaning.",
                "Master Makharij before focusing on speed.",
                "Confirm multi-month discount eligibility before paying."
            ),
            createdByName = "Ustadh Yusuf Ssekandi", createdAt = now
        ),
        LessonRecord(
            id = 6, courseId = 3, moduleNumber = 2,
            title = "Makharij al-Huruf: Throat Articulation Points",
            lessonType = LessonType.AUDIO, durationMinutes = 24, mediaUrl = null,
            arabicExcerpt = "ء هـ · ع ح · غ خ",
            transliteration = "Hamzah & Ha · Ayn & Ha · Ghayn & Kha",
            englishTranslation = "The six throat letters arranged from deepest throat to upper throat.",
            summary = "Isolate the three throat zones so every letter carries its exact tone without strain or tension.",
            keyPoints = listOf(
                "Lower throat: Hamzah (ء) and Ha (هـ).",
                "Middle throat: Ayn (ع) and smooth Ha (ح).",
                "Upper throat: Ghayn (غ) and Kha (خ)."
            ),
            createdByName = "Ustadh Yusuf Ssekandi", createdAt = now
        ),
        LessonRecord(
            id = 7, courseId = 3, moduleNumber = 3,
            title = "Rules of Noon Sakinah & Tanween (Izhar & Idgham)",
            lessonType = LessonType.VIDEO, durationMinutes = 32, mediaUrl = null,
            arabicExcerpt = "مِنْ خَوْفٍ · مِن رَّبِّهِمْ",
            transliteration = "Min khawf · Mir-rabbihim",
            englishTranslation = "Clear pronunciation before throat letters; merging into letters of YARMALOON.",
            summary = "Step-by-step demonstration of when to pronounce Noon clearly (Izhar) versus blending smoothly (Idgham).",
            keyPoints = listOf(
                "Izhar occurs before the six throat letters with no extra hold.",
                "Idgham with Ghunnah holds a 2-count nasal sound on ي ن م و.",
                "Idgham without Ghunnah merges fully into ل and ر."
            ),
            createdByName = "Ustadh Yusuf Ssekandi", createdAt = now
        ),
        // Course 4: Hadith (Zoom)
        LessonRecord(
            id = 8, courseId = 4, moduleNumber = 1,
            title = "Actions Are Judged by Intentions",
            lessonType = LessonType.READING, durationMinutes = 20, mediaUrl = null,
            arabicExcerpt = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            transliteration = "Innamal-a’malu bin-niyyat",
            englishTranslation = "Indeed, actions are only by intentions. (Sahih al-Bukhari & Muslim)",
            summary = "Understand the foundational narration on sincerity (Ikhlas) and how renewing intention transforms daily work into worship.",
            keyPoints = listOf(
                "Sincerity is the pillar of every accepted deed.",
                "Review your purpose before starting study or community work.",
                "Memorize both the Arabic text and practical meaning."
            ),
            createdByName = "Ustadh Bilal Kizza", createdAt = now
        ),
        // Course 5: English Language (Zoom)
        LessonRecord(
            id = 9, courseId = 5, moduleNumber = 1,
            title = "Sentence Structure & Everyday Communication",
            lessonType = LessonType.READING, durationMinutes = 25, mediaUrl = null,
            arabicExcerpt = null, transliteration = null, englishTranslation = null,
            summary = "Build clear, grammatically accurate English sentences for introductions, classroom participation, and daily conversation.",
            keyPoints = listOf(
                "Anchor every sentence around a clear subject and verb.",
                "Practice speaking aloud for 10 minutes with a study partner.",
                "Keep a pocket list of 5 new words learned each class."
            ),
            createdByName = "Twahirah Language Faculty", createdAt = now
        ),
        // Course 6: Quran Memorisation (Zoom)
        LessonRecord(
            id = 10, courseId = 6, moduleNumber = 1,
            title = "Building a Lasting Hifdh Routine (Sabaq, Sabqi, Manzil)",
            lessonType = LessonType.READING, durationMinutes = 20, mediaUrl = null,
            arabicExcerpt = "وَلَقَدْ يَسَّرْنَا الْقُرْآنَ لِلذِّكْرِ",
            transliteration = "Wa laqad yassarnal-Qur’ana lidh-dhikr",
            englishTranslation = "And We have certainly made the Qur'an easy for remembrance. (Surah Al-Qamar 54:17)",
            summary = "Balance daily new memorisation with consistent short-term and long-term revision so memorized surahs stay firm.",
            keyPoints = listOf(
                "Never skip revision (Manzil) just to add new lines.",
                "Recite from the same Mushaf layout every session.",
                "Memorize best immediately after Fajr prayer."
            ),
            createdByName = "Twahirah Hifdh Faculty", createdAt = now
        ),
        // Course 7: Arabic Language
        LessonRecord(
            id = 11, courseId = 7, moduleNumber = 1,
            title = "The Three Parts of Speech: Ism, Fi’l, and Harf",
            lessonType = LessonType.READING, durationMinutes = 20, mediaUrl = null,
            arabicExcerpt = "الْكَلِمَةُ: اسْمٌ وَفِعْلٌ وَحَرْفٌ",
            transliteration = "Al-kalimatu: ismun wa fi’lun wa harf",
            englishTranslation = "Every Arabic word is a noun, a verb, or a particle.",
            summary = "Learn how identifying the three classical word categories immediately unlocks sentence meaning across Quranic verses.",
            keyPoints = listOf(
                "Nouns (Ism) accept Al- (ال), tanween, or prepositions.",
                "Verbs (Fi’l) express actions anchored in time.",
                "Particles (Harf) link meanings together in a clause."
            ),
            createdByName = "Ustadha Amina Nakato", createdAt = now
        ),
        // Course 8: Swalah (Prayer)
        LessonRecord(
            id = 12, courseId = 8, moduleNumber = 1,
            title = "Principles of Taharah & Performing Wudu Correctly",
            lessonType = LessonType.READING, durationMinutes = 19, mediaUrl = null,
            arabicExcerpt = "الطُّهُورُ شَطْرُ الْإِيمَانِ",
            transliteration = "At-tuhooru shatrul-iman",
            englishTranslation = "Purity is half of faith. (Sahih Muslim)",
            summary = "Obligatory pillars versus Sunnah acts of Wudu, water rulings, and practical preparation for the five daily prayers.",
            keyPoints = listOf(
                "Choose between 2 days/wk (70k), 3 days/wk (100k), or 5 days/wk (150k).",
                "Conserve water during ablution as taught in the Sunnah.",
                "Practice each pillar steadily with composure."
            ),
            createdByName = "Sheikh Ibrahim Mukasa", createdAt = now
        ),
        LessonRecord(
            id = 13, courseId = 8, moduleNumber = 2,
            title = "Pillars, Conditions & Tranquility in Salah",
            lessonType = LessonType.VIDEO, durationMinutes = 30, mediaUrl = null,
            arabicExcerpt = "أَقِيمُوا الصَّلَاةَ",
            transliteration = "Aqeemus-salah",
            englishTranslation = "Establish the prayer. (Surah Al-Baqarah 2:43)",
            summary = "Step-by-step walkthrough of prayer times, proper posture, Tuma'ninah in bowing and prostration, and Sujud as-Sahw.",
            keyPoints = listOf(
                "Pause steadily in every posture until bones settle comfortably.",
                "Verify all preconditions before the opening Takbir.",
                "Learn the calm rectification steps for forgetfulness."
            ),
            createdByName = "Sheikh Ibrahim Mukasa", createdAt = now
        ),
        // Course 9: Islamic Supplications (Duaa)
        LessonRecord(
            id = 14, courseId = 9, moduleNumber = 1,
            title = "Morning & Evening Adhkar for Daily Protection",
            lessonType = LessonType.AUDIO, durationMinutes = 15, mediaUrl = null,
            arabicExcerpt = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا",
            transliteration = "Allahumma inni as’aluka ‘ilman nafi’a",
            englishTranslation = "O Allah, I ask You for beneficial knowledge.",
            summary = "Essential authentic daily supplications memorized gradually with clear pronunciation notes and meanings.",
            keyPoints = listOf(
                "Recite morning adhkar calmly after Fajr.",
                "Understand the English meaning so your heart connects.",
                "Practice pronunciation using daily WhatsApp voice notes."
            ),
            createdByName = "Twahirah Islamic Faculty", createdAt = now
        ),
        // Course 10: Tafseer
        LessonRecord(
            id = 15, courseId = 10, moduleNumber = 1,
            title = "Reflections on Surah Al-Fatihah: Opening of the Book",
            lessonType = LessonType.READING, durationMinutes = 22, mediaUrl = null,
            arabicExcerpt = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            transliteration = "Al-hamdu lillahi rabbil-‘alameen",
            englishTranslation = "All praise is due to Allah, Lord of the worlds. (Surah Al-Fatihah 1:2)",
            summary = "Explore the central themes of praise, mercy, accountability, and guidance woven through every verse of Surah Al-Fatihah.",
            keyPoints = listOf(
                "Surah Al-Fatihah is repeated in every unit of daily prayer.",
                "Balance hope in Allah's mercy with reverence for the Day of Judgment.",
                "Reflect on one practical takeaway per verse this week."
            ),
            createdByName = "Sheikh Ibrahim Mukasa", createdAt = now
        ),
        // Course 11: Hadith (WhatsApp)
        LessonRecord(
            id = 16, courseId = 11, moduleNumber = 1,
            title = "Mercy, Gentleness & Good Character",
            lessonType = LessonType.AUDIO, durationMinutes = 14, mediaUrl = null,
            arabicExcerpt = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَٰنُ",
            transliteration = "Ar-rahimoona yarhamuhumur-Rahman",
            englishTranslation = "The merciful will be shown mercy by the Most Merciful.",
            summary = "Daily bite-sized Hadith reflections focusing on compassion at home, honesty in trade, and patience with neighbors.",
            keyPoints = listOf(
                "Kindness begins with those closest to you.",
                "Review the daily voice note before evening.",
                "Apply one Sunnah character trait each day."
            ),
            createdByName = "Ustadh Bilal Kizza", createdAt = now
        ),
        // Course 12: English Language (WhatsApp)
        LessonRecord(
            id = 17, courseId = 12, moduleNumber = 1,
            title = "Core Vocabulary & Polite Expressions",
            lessonType = LessonType.AUDIO, durationMinutes = 15, mediaUrl = null,
            arabicExcerpt = null, transliteration = null, englishTranslation = null,
            summary = "Daily voice-guided phrases for greetings, asking questions politely, and expressing ideas clearly.",
            keyPoints = listOf(
                "Listen and repeat each sentence twice out loud.",
                "Reply with one short voice note for teacher feedback.",
                "Review weekly word lists every Friday."
            ),
            createdByName = "Twahirah Language Faculty", createdAt = now
        ),
        // Course 13: Hifdh Al-Quran (WhatsApp)
        LessonRecord(
            id = 18, courseId = 13, moduleNumber = 1,
            title = "Juz Amma Track: Starting from Surah An-Nas to Al-Ikhlas",
            lessonType = LessonType.AUDIO, durationMinutes = 16, mediaUrl = null,
            arabicExcerpt = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            transliteration = "Qul huwa Allahu ahad",
            englishTranslation = "Say, He is Allah, the One. (Surah Al-Ikhlas 112:1)",
            summary = "Flexible voice-note memorisation plan ideal for working adults, parents, and students memorizing at their own pace.",
            keyPoints = listOf(
                "Listen to the model recording 10 times before memorizing.",
                "Submit a clear voice note once verses are fluent.",
                "Multi-month payment discounts available on selected plans."
            ),
            createdByName = "Twahirah Hifdh Faculty", createdAt = now
        ),
        // Course 14: Yassarnah Al-Quran (WhatsApp)
        LessonRecord(
            id = 19, courseId = 14, moduleNumber = 1,
            title = "Arabic Letter Shapes & Connecting Practice",
            lessonType = LessonType.READING, durationMinutes = 15, mediaUrl = null,
            arabicExcerpt = "كـ ـكـ ـك · مـ ـمـ ـم",
            transliteration = "Kaf & Meem in initial, medial, and final forms",
            englishTranslation = "How Arabic letters connect smoothly inside a word.",
            summary = "Step-by-step WhatsApp worksheets and audio guides introducing joining forms so beginners transition quickly to Quranic words.",
            keyPoints = listOf(
                "Trace each shape slowly from right to left.",
                "Notice which letters never connect to the following letter.",
                "Share a photo of your written practice sheet for correction."
            ),
            createdByName = "Twahirah Arabic Faculty", createdAt = now
        )
    )

    fun announcements(): List<AnnouncementRecord> = listOf(
        AnnouncementRecord(
            id = 1,
            title = "Official Zoom & WhatsApp Programme Fees",
            body = "Enrollment is open for all Zoom programmes (UGX 70,000/month) and WhatsApp programmes (UGX 40,000/month). Multi-month discounted plans (3–5 mo: UGX 37,000, 6–7 mo: UGX 35,000, 9+ mo: UGX 32,000) apply on selected courses—confirm eligibility before payment.",
            category = "Payments",
            createdBy = 0,
            authorName = "Twahirah Administration",
            createdAt = Formatters.hoursAgoIso(24)
        ),
        AnnouncementRecord(
            id = 2,
            title = "Registration & Certificate Information",
            body = "A one-time compulsory registration fee is paid upon enrolment (please confirm the exact amount with administration). Students may enrol in multiple courses and receive a certificate upon successful completion.",
            category = "Academic Calendar",
            createdBy = 0,
            authorName = "Twahirah Academic Office",
            createdAt = Formatters.hoursAgoIso(12)
        ),
        AnnouncementRecord(
            id = 3,
            title = "Official Center Contacts",
            body = "Reach us on WhatsApp at +256 773 194482, Telephone +256 708 384604, website twahirahislamiccenter.com, or visit Plot 716, Gayaza–Kijabijjo, Wakiso District.",
            category = "Community",
            createdBy = 0,
            authorName = "Twahirah Islamic Center",
            createdAt = Formatters.hoursAgoIso(3)
        )
    )

    fun liveSessions(): List<LiveSessionRecord> = listOf(
        LiveSessionRecord(
            id = 1,
            courseId = 3,
            title = "Tajweed In-App Live Classroom",
            platform = LivePlatform.IN_APP_LIVE,
            teacherName = "Ustadh Yusuf Ssekandi",
            scheduleLabel = "Stream live inside this app · Camera & Mic",
            meetingUrl = "https://meet.jit.si/TwahirahIslamicCenterTajweed",
            notes = "Join live audio/video directly inside the app and chat with your teacher below—no Zoom or WhatsApp app required.",
            createdBy = 0,
            createdAt = Formatters.hoursAgoIso(6)
        ),
        LiveSessionRecord(
            id = 2,
            courseId = 9,
            title = "Duaa & Tafseer In-App Study Group",
            platform = LivePlatform.WHATSAPP,
            teacherName = "Twahirah Islamic Faculty",
            scheduleLabel = "Daily lessons, notes & Q&A right inside the app",
            meetingUrl = "",
            notes = "A built-in group study room for students who prefer WhatsApp-style daily learning directly inside Twahirah.",
            createdBy = 0,
            createdAt = Formatters.hoursAgoIso(3)
        ),
        LiveSessionRecord(
            id = 3,
            courseId = 1,
            title = "Zoom Programme Link Desk",
            platform = LivePlatform.ZOOM,
            teacherName = "Twahirah Quran Faculty",
            scheduleLabel = "Live on Zoom · Post your meeting URL here",
            meetingUrl = "https://twahirahislamiccenter.com",
            notes = "Teachers and admins can post your active Zoom link (https://zoom.us/j/...) for Zoom Programme students.",
            createdBy = 0,
            createdAt = Formatters.hoursAgoIso(1)
        )
    )

    fun studyMessages(): List<StudyMessageRecord> = listOf(
        StudyMessageRecord(
            id = 1,
            sessionId = 1,
            courseId = 3,
            senderId = 0,
            senderName = "Twahirah Administration",
            senderRole = Role.ADMIN,
            body = "Assalamu Alaikum! Tap Start Live Video above to stream together directly inside the app, or post questions right here.",
            mediaUrl = null,
            createdAt = Formatters.hoursAgoIso(5)
        ),
        StudyMessageRecord(
            id = 2,
            sessionId = 2,
            courseId = 9,
            senderId = 0,
            senderName = "Twahirah Islamic Faculty",
            senderRole = Role.TEACHER,
            body = "Welcome to the In-App Study Group! Daily supplications, reminders, audio links, and student Q&A happen right here inside the app.",
            mediaUrl = null,
            createdAt = Formatters.hoursAgoIso(2)
        )
    )
}
