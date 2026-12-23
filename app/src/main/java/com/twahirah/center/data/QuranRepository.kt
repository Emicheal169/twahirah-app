package com.twahirah.center.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaning: String,
    val ayahs: Int,
    val revelationType: String
)

data class QuranAyah(
    val numberInSurah: Int,
    val arabic: String,
    val translation: String
)

data class SurahContent(
    val info: SurahInfo,
    val ayahs: List<QuranAyah>
)

object QuranRepository {
    private const val PREFS_NAME = "twahirah_quran_prefs"
    private const val KEY_LAST_SURAH = "last_surah_number"

    fun getLastReadSurah(context: Context): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_LAST_SURAH, 1)
            .coerceIn(1, 114)
    }

    fun setLastReadSurah(context: Context, number: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_LAST_SURAH, number.coerceIn(1, 114))
            .apply()
    }

    fun isSurahCached(context: Context, number: Int): Boolean {
        val file = File(File(context.filesDir, "quran_cache"), "surah_$number.json")
        return file.exists() && file.length() > 32L
    }

    suspend fun loadSurah(context: Context, number: Int): Result<SurahContent> =
        withContext(Dispatchers.IO) {
            val info = allSurahs.firstOrNull { it.number == number }
                ?: return@withContext Result.failure(IllegalArgumentException("Surah not found."))
            val cacheDir = File(context.filesDir, "quran_cache").apply { mkdirs() }
            val cacheFile = File(cacheDir, "surah_$number.json")

            // Return cached version immediately for offline reading
            if (cacheFile.exists() && cacheFile.length() > 32L) {
                try {
                    val parsed = parseCachedSurah(info, cacheFile.readText(Charsets.UTF_8))
                    if (parsed.ayahs.isNotEmpty()) {
                        return@withContext Result.success(parsed)
                    }
                } catch (_: Exception) {
                    // Fall through to refresh from API
                }
            }

            try {
                val url = URL("https://api.alquran.cloud/v1/surah/$number/editions/quran-uthmani,en.asad")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12000
                    readTimeout = 15000
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    return@withContext Result.failure(
                        IllegalStateException("Unable to load Surah right now (HTTP $code). Check your internet connection.")
                    )
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                conn.disconnect()
                val parsed = parseApiResponse(info, body)
                if (parsed.ayahs.isEmpty()) {
                    return@withContext Result.failure(IllegalStateException("Received empty Surah content."))
                }
                cacheFile.writeText(body, Charsets.UTF_8)
                Result.success(parsed)
            } catch (_: Exception) {
                Result.failure(
                    IllegalStateException("Could not reach Quran server. Connect to the internet once to save this Surah for offline reading.")
                )
            }
        }

    private fun parseCachedSurah(info: SurahInfo, raw: String): SurahContent =
        parseApiResponse(info, raw)

    private fun parseApiResponse(info: SurahInfo, raw: String): SurahContent {
        val root = JSONObject(raw)
        val data = root.getJSONArray("data")
        val arabicArr = data.getJSONObject(0).getJSONArray("ayahs")
        val englishArr = if (data.length() > 1) data.getJSONObject(1).getJSONArray("ayahs") else null
        val list = ArrayList<QuranAyah>(arabicArr.length())
        for (i in 0 until arabicArr.length()) {
            val aObj = arabicArr.getJSONObject(i)
            val num = aObj.getInt("numberInSurah")
            val ar = aObj.getString("text")
            val en = englishArr?.optJSONObject(i)?.optString("text") ?: ""
            list.add(QuranAyah(numberInSurah = num, arabic = ar, translation = en))
        }
        return SurahContent(info = info, ayahs = list)
    }

    val allSurahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatihah", "The Opening", 7, "Meccan"),
        SurahInfo(2, "البقرة", "Al-Baqarah", "The Cow", 286, "Medinan"),
        SurahInfo(3, "آل عمران", "Ali 'Imran", "Family of Imran", 200, "Medinan"),
        SurahInfo(4, "النساء", "An-Nisa", "The Women", 176, "Medinan"),
        SurahInfo(5, "المائدة", "Al-Ma'idah", "The Table Spread", 120, "Medinan"),
        SurahInfo(6, "الأنعام", "Al-An'am", "The Cattle", 165, "Meccan"),
        SurahInfo(7, "الأعراف", "Al-A'raf", "The Heights", 206, "Meccan"),
        SurahInfo(8, "الأنفال", "Al-Anfal", "The Spoils of War", 75, "Medinan"),
        SurahInfo(9, "التوبة", "At-Tawbah", "The Repentance", 129, "Medinan"),
        SurahInfo(10, "يونس", "Yunus", "Jonah", 109, "Meccan"),
        SurahInfo(11, "هود", "Hud", "Hud", 123, "Meccan"),
        SurahInfo(12, "يوسف", "Yusuf", "Joseph", 111, "Meccan"),
        SurahInfo(13, "الرعد", "Ar-Ra'd", "The Thunder", 43, "Medinan"),
        SurahInfo(14, "إبراهيم", "Ibrahim", "Abraham", 52, "Meccan"),
        SurahInfo(15, "الحجر", "Al-Hijr", "The Rocky Tract", 99, "Meccan"),
        SurahInfo(16, "النحل", "An-Nahl", "The Bee", 128, "Meccan"),
        SurahInfo(17, "الإسراء", "Al-Isra", "The Night Journey", 111, "Meccan"),
        SurahInfo(18, "الكهف", "Al-Kahf", "The Cave", 110, "Meccan"),
        SurahInfo(19, "مريم", "Maryam", "Mary", 98, "Meccan"),
        SurahInfo(20, "طه", "Taha", "Ta-Ha", 135, "Meccan"),
        SurahInfo(21, "الأنبياء", "Al-Anbiya", "The Prophets", 112, "Meccan"),
        SurahInfo(22, "الحج", "Al-Hajj", "The Pilgrimage", 78, "Medinan"),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", "The Believers", 118, "Meccan"),
        SurahInfo(24, "النور", "An-Nur", "The Light", 64, "Medinan"),
        SurahInfo(25, "الفرقان", "Al-Furqan", "The Criterion", 77, "Meccan"),
        SurahInfo(26, "الشعراء", "Ash-Shu'ara", "The Poets", 227, "Meccan"),
        SurahInfo(27, "النمل", "An-Naml", "The Ant", 93, "Meccan"),
        SurahInfo(28, "القصص", "Al-Qasas", "The Stories", 88, "Meccan"),
        SurahInfo(29, "العنكبوت", "Al-'Ankabut", "The Spider", 69, "Meccan"),
        SurahInfo(30, "الروم", "Ar-Rum", "The Romans", 60, "Meccan"),
        SurahInfo(31, "لقمان", "Luqman", "Luqman", 34, "Meccan"),
        SurahInfo(32, "السجدة", "As-Sajdah", "The Prostration", 30, "Meccan"),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", 73, "Medinan"),
        SurahInfo(34, "سبأ", "Saba", "Sheba", 54, "Meccan"),
        SurahInfo(35, "فاطر", "Fatir", "Originator", 45, "Meccan"),
        SurahInfo(36, "يس", "Ya-Sin", "Ya Sin", 83, "Meccan"),
        SurahInfo(37, "الصافات", "As-Saffat", "Those Ranged in Ranks", 182, "Meccan"),
        SurahInfo(38, "ص", "Sad", "The Letter Sad", 88, "Meccan"),
        SurahInfo(39, "الزمر", "Az-Zumar", "The Troops", 75, "Meccan"),
        SurahInfo(40, "غافر", "Ghafir", "The Forgiver", 85, "Meccan"),
        SurahInfo(41, "فصلت", "Fussilat", "Explained in Detail", 54, "Meccan"),
        SurahInfo(42, "الشورى", "Ash-Shuraa", "The Consultation", 53, "Meccan"),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", "The Ornaments of Gold", 89, "Meccan"),
        SurahInfo(44, "الدخان", "Ad-Dukhan", "The Smoke", 59, "Meccan"),
        SurahInfo(45, "الجاثية", "Al-Jathiyah", "The Crouching", 37, "Meccan"),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", "The Wind-Curved Sandhills", 35, "Meccan"),
        SurahInfo(47, "محمد", "Muhammad", "Muhammad", 38, "Medinan"),
        SurahInfo(48, "الفتح", "Al-Fath", "The Victory", 29, "Medinan"),
        SurahInfo(49, "الحجرات", "Al-Hujurat", "The Rooms", 18, "Medinan"),
        SurahInfo(50, "ق", "Qaf", "The Letter Qaf", 45, "Meccan"),
        SurahInfo(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", 60, "Meccan"),
        SurahInfo(52, "الطور", "At-Tur", "The Mount", 49, "Meccan"),
        SurahInfo(53, "النجم", "An-Najm", "The Star", 62, "Meccan"),
        SurahInfo(54, "القمر", "Al-Qamar", "The Moon", 55, "Meccan"),
        SurahInfo(55, "الرحمن", "Ar-Rahman", "The Beneficent", 78, "Medinan"),
        SurahInfo(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", 96, "Meccan"),
        SurahInfo(57, "الحديد", "Al-Hadid", "The Iron", 29, "Medinan"),
        SurahInfo(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", 22, "Medinan"),
        SurahInfo(59, "الحشر", "Al-Hashr", "The Exile", 24, "Medinan"),
        SurahInfo(60, "الممتحنة", "Al-Mumtahanah", "She That Is Examined", 13, "Medinan"),
        SurahInfo(61, "الصف", "As-Saf", "The Ranks", 14, "Medinan"),
        SurahInfo(62, "الجمعة", "Al-Jumu'ah", "The Congregation", 11, "Medinan"),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", 11, "Medinan"),
        SurahInfo(64, "التغابن", "At-Taghabun", "Mutual Disillusion", 18, "Medinan"),
        SurahInfo(65, "الطلاق", "At-Talaq", "The Divorce", 12, "Medinan"),
        SurahInfo(66, "التحريم", "At-Tahrim", "The Prohibition", 12, "Medinan"),
        SurahInfo(67, "الملك", "Al-Mulk", "The Sovereignty", 30, "Meccan"),
        SurahInfo(68, "القلم", "Al-Qalam", "The Pen", 52, "Meccan"),
        SurahInfo(69, "الحاقة", "Al-Haqqah", "The Reality", 52, "Meccan"),
        SurahInfo(70, "المعارج", "Al-Ma'arij", "The Ascending Stairways", 44, "Meccan"),
        SurahInfo(71, "نوح", "Nuh", "Noah", 28, "Meccan"),
        SurahInfo(72, "الجن", "Al-Jinn", "The Jinn", 28, "Meccan"),
        SurahInfo(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", 20, "Meccan"),
        SurahInfo(74, "المدثر", "Al-Muddaththir", "The Cloaked One", 56, "Meccan"),
        SurahInfo(75, "القيامة", "Al-Qiyamah", "The Resurrection", 40, "Meccan"),
        SurahInfo(76, "الإنسان", "Al-Insan", "The Man", 31, "Medinan"),
        SurahInfo(77, "المرسلات", "Al-Mursalat", "The Emissaries", 50, "Meccan"),
        SurahInfo(78, "النبأ", "An-Naba", "The Tidings", 40, "Meccan"),
        SurahInfo(79, "النازعات", "An-Nazi'at", "Those Who Drag Forth", 46, "Meccan"),
        SurahInfo(80, "عبس", "'Abasa", "He Frowned", 42, "Meccan"),
        SurahInfo(81, "التكوير", "At-Takwir", "The Overthrowing", 29, "Meccan"),
        SurahInfo(82, "الانفطار", "Al-Infitar", "The Cleaving", 19, "Meccan"),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", "The Defrauding", 36, "Meccan"),
        SurahInfo(84, "الانشقاق", "Al-Inshiqaq", "The Sundering", 25, "Meccan"),
        SurahInfo(85, "البروج", "Al-Buruj", "The Mansions of the Stars", 22, "Meccan"),
        SurahInfo(86, "الطارق", "At-Tariq", "The Nightcomer", 17, "Meccan"),
        SurahInfo(87, "الأعلى", "Al-A'la", "The Most High", 19, "Meccan"),
        SurahInfo(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", 26, "Meccan"),
        SurahInfo(89, "الفجر", "Al-Fajr", "The Dawn", 30, "Meccan"),
        SurahInfo(90, "البلد", "Al-Balad", "The City", 20, "Meccan"),
        SurahInfo(91, "الشمس", "Ash-Shams", "The Sun", 15, "Meccan"),
        SurahInfo(92, "الليل", "Al-Layl", "The Night", 21, "Meccan"),
        SurahInfo(93, "الضحى", "Ad-Duhaa", "The Morning Hours", 11, "Meccan"),
        SurahInfo(94, "الشرح", "Ash-Sharh", "The Relief", 8, "Meccan"),
        SurahInfo(95, "التين", "At-Tin", "The Fig", 8, "Meccan"),
        SurahInfo(96, "العلق", "Al-'Alaq", "The Clot", 19, "Meccan"),
        SurahInfo(97, "القدر", "Al-Qadr", "The Power", 5, "Meccan"),
        SurahInfo(98, "البينة", "Al-Bayyinah", "The Clear Proof", 8, "Medinan"),
        SurahInfo(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", 8, "Medinan"),
        SurahInfo(100, "العاديات", "Al-'Adiyat", "The Courser", 11, "Meccan"),
        SurahInfo(101, "القارعة", "Al-Qari'ah", "The Calamity", 11, "Meccan"),
        SurahInfo(102, "التكاثر", "At-Takathur", "The Rivalry in World Increase", 8, "Meccan"),
        SurahInfo(103, "العصر", "Al-'Asr", "The Declining Day", 3, "Meccan"),
        SurahInfo(104, "الهمزة", "Al-Humazah", "The Traducer", 9, "Meccan"),
        SurahInfo(105, "الفيل", "Al-Fil", "The Elephant", 5, "Meccan"),
        SurahInfo(106, "قريش", "Quraysh", "Quraysh", 4, "Meccan"),
        SurahInfo(107, "الماعون", "Al-Ma'un", "The Small Kindnesses", 7, "Meccan"),
        SurahInfo(108, "الكوثر", "Al-Kawthar", "The Abundance", 3, "Meccan"),
        SurahInfo(109, "الكافرون", "Al-Kafirun", "The Disbelievers", 6, "Meccan"),
        SurahInfo(110, "النصر", "An-Nasr", "The Divine Support", 3, "Medinan"),
        SurahInfo(111, "المسد", "Al-Masad", "The Palm Fiber", 5, "Meccan"),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", "The Sincerity", 4, "Meccan"),
        SurahInfo(113, "الفلق", "Al-Falaq", "The Daybreak", 5, "Meccan"),
        SurahInfo(114, "الناس", "An-Nas", "Mankind", 6, "Meccan")
    )
}
