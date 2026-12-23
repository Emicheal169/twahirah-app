package com.twahirah.center.data

import com.twahirah.center.model.AnnouncementRecord
import com.twahirah.center.model.CourseRecord
import com.twahirah.center.model.LessonRecord
import com.twahirah.center.model.LessonType
import com.twahirah.center.util.Formatters

object SeedData {
    fun courses(): List<CourseRecord> = listOf(
        CourseRecord(
            id = 1,
            title = "Foundations of Tajweed & Quran Recitation",
            category = "Quran & Tajweed",
            level = "Beginner – Intermediate",
            instructorName = "Ustadh Yusuf Ssekandi",
            feeUgx = 85000,
            durationWeeks = 10,
            scheduleLabel = "Sat & Sun · 08:30 EAT",
            description = "Master accurate letter articulation (Makharij), essential characteristics (Sifaat), Noon Sakinah and Meem Sakinah rules, and measured recitation rhythm with guided practice on Juz Amma.",
            imageKey = "quran",
            featured = true
        ),
        CourseRecord(
            id = 2,
            title = "Classical Arabic for Reading & Comprehension",
            category = "Arabic Language",
            level = "Foundation",
            instructorName = "Ustadha Amina Nakato",
            feeUgx = 110000,
            durationWeeks = 12,
            scheduleLabel = "Tue & Thu · 18:00 EAT",
            description = "Build functional Arabic literacy from core grammar (Nahw) and word patterns (Sarf) directly through Quranic vocabulary, everyday expressions, and structured reading passages.",
            imageKey = "arabic",
            featured = true
        ),
        CourseRecord(
            id = 3,
            title = "Fiqh of Worship & Daily Practice",
            category = "Fiqh & Aqeedah",
            level = "All Levels",
            instructorName = "Sheikh Ibrahim Mukasa",
            feeUgx = 75000,
            durationWeeks = 8,
            scheduleLabel = "Wed · 19:00 EAT",
            description = "Clear, practical instruction on purification (Taharah), prayer (Salah), fasting (Sawm), Zakah obligations, and common contemporary questions drawn from classical jurisprudence.",
            imageKey = "fiqh",
            featured = false
        ),
        CourseRecord(
            id = 4,
            title = "Prophetic Biography (Seerah) & Character",
            category = "Seerah & History",
            level = "Open Access",
            instructorName = "Ustadh Bilal Kizza",
            feeUgx = 0,
            durationWeeks = 6,
            scheduleLabel = "Fri · After Maghrib",
            description = "Walk through the Makkan and Madinan chapters of the Prophet’s life with reflections on mercy, resilience, community building, and ethical leadership in modern daily life.",
            imageKey = "seerah",
            featured = true
        )
    )

    fun lessons(now: String = Formatters.nowIso()): List<LessonRecord> = listOf(
        LessonRecord(
            id = 1,
            courseId = 1,
            moduleNumber = 1,
            title = "Introduction to Tajweed & Sincere Intention",
            lessonType = LessonType.READING,
            durationMinutes = 18,
            mediaUrl = null,
            arabicExcerpt = "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
            transliteration = "Wa rattilil-Qur’ana tarteela",
            englishTranslation = "And recite the Quran with measured recitation. (Surah Al-Muzzammil 73:4)",
            summary = "An orientation to the purpose of Tajweed, distinguishing clear mistakes (Lahn Jali) from subtle mistakes (Lahn Khafi), and establishing a calm daily recitation routine.",
            keyPoints = listOf(
                "Tajweed safeguards both pronunciation and meaning of every verse.",
                "Recite slowly with presence of heart rather than chasing speed.",
                "Practice aloud for 15 minutes daily and record one passage weekly."
            ),
            createdByName = "Ustadh Yusuf Ssekandi",
            createdAt = now
        ),
        LessonRecord(
            id = 2,
            courseId = 1,
            moduleNumber = 2,
            title = "Makharij al-Huruf: Throat & Tongue Articulation",
            lessonType = LessonType.AUDIO,
            durationMinutes = 24,
            mediaUrl = null,
            arabicExcerpt = "ء هـ · ع ح · غ خ",
            transliteration = "Hamzah & Ha · Ayn & Ha · Ghayn & Kha",
            englishTranslation = "The six throat letters arranged from deepest throat to upper throat.",
            summary = "Guided listening drills isolating the three articulation zones of the throat so each letter carries its distinct tone without strain or tension.",
            keyPoints = listOf(
                "Lower throat: Hamzah (ء) and Ha (هـ).",
                "Middle throat: Ayn (ع) and smooth Ha (ح).",
                "Upper throat: Ghayn (غ) and Kha (خ)."
            ),
            createdByName = "Ustadh Yusuf Ssekandi",
            createdAt = now
        ),
        LessonRecord(
            id = 3,
            courseId = 1,
            moduleNumber = 3,
            title = "Rules of Noon Sakinah & Tanween (Izhar & Idgham)",
            lessonType = LessonType.VIDEO,
            durationMinutes = 32,
            mediaUrl = null,
            arabicExcerpt = "مِنْ خَوْفٍ · مِن رَّبِّهِمْ",
            transliteration = "Min khawf · Mir-rabbihim",
            englishTranslation = "Clear pronunciation before throat letters; merging into letters of YARMALOON.",
            summary = "Step-by-step demonstration showing when to pronounce the Noon clearly (Izhar) versus blending smoothly with or without nasalization (Idgham with Ghunnah / without Ghunnah).",
            keyPoints = listOf(
                "Izhar occurs before the six throat letters with no extra hold.",
                "Idgham with Ghunnah holds a 2-count nasal resonance on ي ن م و.",
                "Idgham without Ghunnah merges completely into ل and ر."
            ),
            createdByName = "Ustadh Yusuf Ssekandi",
            createdAt = now
        ),
        LessonRecord(
            id = 4,
            courseId = 1,
            moduleNumber = 4,
            title = "Applied Recitation Clinic: Surah Al-Fatihah",
            lessonType = LessonType.AUDIO,
            durationMinutes = 21,
            mediaUrl = null,
            arabicExcerpt = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            transliteration = "Ihdinas-siratal-mustaqeem",
            englishTranslation = "Guide us to the straight path. (Surah Al-Fatihah 1:6)",
            summary = "Verse-by-verse check of heavy letters, balanced elongation on Al-Madd al-Lazim in verse 7, and clean stopping points.",
            keyPoints = listOf(
                "Maintain crisp heavy quality on ص in الصِّرَاطَ without rounding the lips.",
                "Hold the mandatory 6-count stretch on الضَّالِّينَ evenly.",
                "Avoid rushing the ending letter Nun during stops."
            ),
            createdByName = "Ustadh Yusuf Ssekandi",
            createdAt = now
        ),
        LessonRecord(
            id = 5,
            courseId = 2,
            moduleNumber = 1,
            title = "The Three Parts of Speech: Ism, Fi’l, and Harf",
            lessonType = LessonType.READING,
            durationMinutes = 20,
            mediaUrl = null,
            arabicExcerpt = "الْكَلِمَةُ: اسْمٌ وَفِعْلٌ وَحَرْفٌ",
            transliteration = "Al-kalimatu: ismun wa fi’lun wa harf",
            englishTranslation = "Every Arabic word is a noun, a verb, or a particle.",
            summary = "Learn how recognizing the three classical word categories immediately unlocks sentence structure across Quranic verses and everyday texts.",
            keyPoints = listOf(
                "Nouns (Ism) accept Al- (ال), tanween, or follow prepositions.",
                "Verbs (Fi’l) express actions anchored in past, present, or command tense.",
                "Particles (Harf) link meanings together, such as فِي (in) and إِلَى (to)."
            ),
            createdByName = "Ustadha Amina Nakato",
            createdAt = now
        ),
        LessonRecord(
            id = 6,
            courseId = 2,
            moduleNumber = 2,
            title = "Definite & Indefinite Nouns with Core Vocabulary",
            lessonType = LessonType.AUDIO,
            durationMinutes = 22,
            mediaUrl = null,
            arabicExcerpt = "كِتَابٌ · الْكِتَابُ · مَسْجِدٌ · الْمَسْجِدُ",
            transliteration = "Kitabun · Al-kitabu · Masjidun · Al-masjidu",
            englishTranslation = "A book · The book · A mosque · The mosque.",
            summary = "Audio pronunciation guide contrasting sun letters (Huruf Shamsiyyah) and moon letters (Huruf Qamariyyah) across 30 high-frequency words.",
            keyPoints = listOf(
                "Adding ال removes tanween automatically.",
                "Moon letters articulate the lam clearly (Al-Qamar).",
                "Sun letters double the following consonant (Ash-Shams)."
            ),
            createdByName = "Ustadha Amina Nakato",
            createdAt = now
        ),
        LessonRecord(
            id = 7,
            courseId = 2,
            moduleNumber = 3,
            title = "Constructing Nominal Sentences (Jumla Ismiyyah)",
            lessonType = LessonType.VIDEO,
            durationMinutes = 28,
            mediaUrl = null,
            arabicExcerpt = "الْعِلْمُ نُورٌ",
            transliteration = "Al-‘ilmu noorun",
            englishTranslation = "Knowledge is light.",
            summary = "Discover how Arabic expresses \"is / are\" effortlessly by pairing a definite subject (Mubtada) with an indefinite predicate (Khabar).",
            keyPoints = listOf(
                "Both Mubtada and Khabar carry the nominative case (Raf’).",
                "Matching gender and number keeps every nominal sentence natural.",
                "Practice reading 10 short Quranic nominal clauses aloud."
            ),
            createdByName = "Ustadha Amina Nakato",
            createdAt = now
        ),
        LessonRecord(
            id = 8,
            courseId = 2,
            moduleNumber = 4,
            title = "Three-Letter Roots & Meaning Families",
            lessonType = LessonType.READING,
            durationMinutes = 26,
            mediaUrl = null,
            arabicExcerpt = "ع - ل - م : عِلْم · عَالِم · تَعْلِيم · مُعَلِّم",
            transliteration = "‘A-L-M: ‘Ilm · ‘Alim · Ta’leem · Mu’allim",
            englishTranslation = "Knowledge · Scholar · Education · Teacher.",
            summary = "See how one three-letter root generates dozens of related nouns and verbs so your reading comprehension expands exponentially.",
            keyPoints = listOf(
                "Spot root letters by peeling away common prefixes and suffixes.",
                "Keep a two-column vocabulary notebook sorted by root.",
                "Trace five roots appearing across Surah Al-‘Alaq."
            ),
            createdByName = "Ustadha Amina Nakato",
            createdAt = now
        ),
        LessonRecord(
            id = 9,
            courseId = 3,
            moduleNumber = 1,
            title = "Principles of Taharah & Performing Wudu Correctly",
            lessonType = LessonType.READING,
            durationMinutes = 19,
            mediaUrl = null,
            arabicExcerpt = "الطُّهُورُ شَطْرُ الْإِيمَانِ",
            transliteration = "At-tuhooru shatrul-iman",
            englishTranslation = "Purity is half of faith. (Sahih Muslim)",
            summary = "A clear breakdown of obligatory pillars versus Sunnah acts in ablution, water types, and practical rulings on wiping over socks.",
            keyPoints = listOf(
                "Distinguish between the 4 core Quranic pillars and prophetic enhancements.",
                "Conserve water during ablution as taught by the Sunnah.",
                "Understand what invalidates Wudu and what requires only renewal."
            ),
            createdByName = "Sheikh Ibrahim Mukasa",
            createdAt = now
        ),
        LessonRecord(
            id = 10,
            courseId = 3,
            moduleNumber = 2,
            title = "Pillars, Conditions & Tranquility in Salah",
            lessonType = LessonType.VIDEO,
            durationMinutes = 34,
            mediaUrl = null,
            arabicExcerpt = "أَقِيمُوا الصَّلَاةَ",
            transliteration = "Aqeemus-salah",
            englishTranslation = "Establish the prayer. (Surah Al-Baqarah 2:43)",
            summary = "Detailed walkthrough of prayer times, proper covering, composure (Tuma’ninah) in bowing and prostration, and rectifying forgetfulness (Sujud as-Sahw).",
            keyPoints = listOf(
                "Pause steadily in every posture until bones settle comfortably.",
                "Learn the conditions required before beginning the opening Takbir.",
                "Apply the simple Sujud as-Sahw rules with calm certainty."
            ),
            createdByName = "Sheikh Ibrahim Mukasa",
            createdAt = now
        ),
        LessonRecord(
            id = 11,
            courseId = 3,
            moduleNumber = 3,
            title = "Understanding Zakah Calculation & Eligible Recipients",
            lessonType = LessonType.READING,
            durationMinutes = 25,
            mediaUrl = null,
            arabicExcerpt = "وَآتُوا الزَّكَاةَ",
            transliteration = "Wa atuz-zakah",
            englishTranslation = "And give Zakah. (Surah Al-Baqarah 2:43)",
            summary = "Step-by-step guidance on Nisab thresholds, the lunar year (Hawl), zakatable assets including savings and business stock, and local charitable distribution.",
            keyPoints = listOf(
                "Standard Zakah rate is 2.5% of qualifying wealth held for one lunar year.",
                "Track cash, gold, silver, and inventory separately from personal essentials.",
                "Eight categories of recipients are clearly defined in Surah At-Tawbah 9:60."
            ),
            createdByName = "Sheikh Ibrahim Mukasa",
            createdAt = now
        ),
        LessonRecord(
            id = 12,
            courseId = 3,
            moduleNumber = 4,
            title = "Fasting in Ramadan: Etiquette, Exemptions & Fidyah",
            lessonType = LessonType.AUDIO,
            durationMinutes = 22,
            mediaUrl = null,
            arabicExcerpt = "يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ",
            transliteration = "Ya ayyuhalladhina amanu kutiba ‘alaykumus-siyam",
            englishTranslation = "O you who believe, fasting has been prescribed for you. (Surah Al-Baqarah 2:183)",
            summary = "Practical rulings on intention, Suhoor, travelers, elders, nursing mothers, and turning Ramadan into a lasting renewal of character.",
            keyPoints = listOf(
                "Establish intention before dawn each day (or at the start of the month).",
                "Recognize mercy-based exemptions for illness and travel.",
                "Pair physical restraint with guarding speech and generous charity."
            ),
            createdByName = "Sheikh Ibrahim Mukasa",
            createdAt = now
        ),
        LessonRecord(
            id = 13,
            courseId = 4,
            moduleNumber = 1,
            title = "Early Life in Makkah & Trustworthiness (Al-Amin)",
            lessonType = LessonType.READING,
            durationMinutes = 17,
            mediaUrl = null,
            arabicExcerpt = "وَإِنَّكَ لَعَلَىٰ خُلُقٍ عَظِيمٍ",
            transliteration = "Wa innaka la‘ala khuluqin ‘azeem",
            englishTranslation = "And indeed, you are of a great moral character. (Surah Al-Qalam 68:4)",
            summary = "Exploring the forty years prior to revelation: uprightness in trade, compassion toward the vulnerable, and earning universal trust as Al-Amin.",
            keyPoints = listOf(
                "Character and honesty formed the foundation before public calling began.",
                "Participation in Hilf al-Fudul models standing for justice in community life.",
                "Reflect on reliability as an act of everyday worship."
            ),
            createdByName = "Ustadh Bilal Kizza",
            createdAt = now
        ),
        LessonRecord(
            id = 14,
            courseId = 4,
            moduleNumber = 2,
            title = "First Revelation in Cave Hira & Family Support",
            lessonType = LessonType.AUDIO,
            durationMinutes = 21,
            mediaUrl = null,
            arabicExcerpt = "اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ",
            transliteration = "Iqra’ bismi rabbikalladhi khalaq",
            englishTranslation = "Read in the name of your Lord who created. (Surah Al-‘Alaq 96:1)",
            summary = "Reflections on the moment of revelation, Khadijah’s (may Allah be pleased with her) steadfast encouragement, and the central dignity of learning.",
            keyPoints = listOf(
                "The first command in the Quran honored reading and seeking knowledge.",
                "Supportive family relationships anchor people through weighty responsibilities.",
                "Quiet humility always preceded public leadership."
            ),
            createdByName = "Ustadh Bilal Kizza",
            createdAt = now
        ),
        LessonRecord(
            id = 15,
            courseId = 4,
            moduleNumber = 3,
            title = "The Hijrah & Building Community in Madinah",
            lessonType = LessonType.VIDEO,
            durationMinutes = 30,
            mediaUrl = null,
            arabicExcerpt = "إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ",
            transliteration = "Innamal-mu’minoona ikhwah",
            englishTranslation = "The believers are but brothers. (Surah Al-Hujurat 49:10)",
            summary = "How establishing the mosque, pairing the Muhajirun and Ansar in brotherhood, and drafting the Charter of Madinah fostered lasting cohesion.",
            keyPoints = listOf(
                "Faithful planning and trust in Allah work hand in hand.",
                "The prophetic mosque served simultaneously as sanctuary, school, and aid center.",
                "Brotherhood was practiced concretely through hospitality and mutual support."
            ),
            createdByName = "Ustadh Bilal Kizza",
            createdAt = now
        ),
        LessonRecord(
            id = 16,
            courseId = 4,
            moduleNumber = 4,
            title = "Mercy in Victory & Lessons for Contemporary Life",
            lessonType = LessonType.READING,
            durationMinutes = 20,
            mediaUrl = null,
            arabicExcerpt = "وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً لِّلْعَالَمِينَ",
            transliteration = "Wa ma arsalnaka illa rahmatan lil-‘alameen",
            englishTranslation = "And We have not sent you except as a mercy to the worlds. (Surah Al-Anbiya 21:107)",
            summary = "From the amnesty at Makkah to the Farewell Sermon, distilling enduring ethical principles of dignity, forgiveness, and stewardship.",
            keyPoints = listOf(
                "True strength chooses forgiveness when retaliation is within reach.",
                "The Farewell Sermon affirmed universal human equality and dignity.",
                "Carry one concrete prophetic habit into your home or workplace this week."
            ),
            createdByName = "Ustadh Bilal Kizza",
            createdAt = now
        )
    )

    fun announcements(): List<AnnouncementRecord> = listOf(
        AnnouncementRecord(
            id = 1,
            title = "New Term Registration & Orientation",
            body = "Assalamu Alaikum. Term enrollment is now open across Quran & Tajweed, Classical Arabic, Fiqh of Worship, and Seerah. Free access is active immediately for the Prophetic Biography course.",
            category = "Academic Calendar",
            createdBy = 0,
            authorName = "Twahirah Academic Office",
            createdAt = Formatters.hoursAgoIso(36)
        ),
        AnnouncementRecord(
            id = 2,
            title = "Mobile Money Tuition Verification Window",
            body = "After sending tuition via MTN MoMo or Airtel Money, submit your transaction reference under Mobile Money & Receipts. Accounts are verified every evening between 18:00 and 21:00 EAT with downloadable receipts.",
            category = "Payments",
            createdBy = 0,
            authorName = "Center Bursar",
            createdAt = Formatters.hoursAgoIso(14)
        ),
        AnnouncementRecord(
            id = 3,
            title = "Friday Evening Seerah Halaqah",
            body = "Our weekly open Seerah session convenes every Friday after Maghrib in the main study courtyard. Students enrolled online can review the lesson notes and audio summaries immediately afterward.",
            category = "Community",
            createdBy = 0,
            authorName = "Ustadh Bilal Kizza",
            createdAt = Formatters.hoursAgoIso(4)
        )
    )
}
