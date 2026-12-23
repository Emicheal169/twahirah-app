package com.twahirah.center.data

data class DuaItem(
    val id: Int,
    val category: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val reference: String
)

object DuasData {
    val categories = listOf(
        "All",
        "Morning & Evening",
        "Meals",
        "Sleep & Waking",
        "Home & Mosque",
        "Travel",
        "Knowledge",
        "Forgiveness"
    )

    val all: List<DuaItem> = listOf(
        DuaItem(
            id = 1,
            category = "Morning & Evening",
            title = "Seeking Beneficial Knowledge & Provision",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            transliteration = "Allahumma inni as'aluka 'ilman nafi'an, wa rizqan tayyiban, wa 'amalan mutaqabbalan.",
            translation = "O Allah, I ask You for beneficial knowledge, goodly provision, and deeds that are accepted.",
            reference = "Ibn Majah 925"
        ),
        DuaItem(
            id = 2,
            category = "Morning & Evening",
            title = "Contentment in Islam",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            transliteration = "Raditu billahi rabban, wa bil-islami dinan, wa bi Muhammadin (sallallahu 'alayhi wa sallam) nabiyyan.",
            translation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad (peace be upon him) as my Prophet.",
            reference = "Abu Dawud 5072"
        ),
        DuaItem(
            id = 3,
            category = "Morning & Evening",
            title = "Protection in Allah's Name",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-Sami'ul-'Alim.",
            translation = "In the name of Allah, with whose name nothing can cause harm on earth or in the heavens, and He is the All-Hearing, the All-Knowing.",
            reference = "Abu Dawud 5088"
        ),
        DuaItem(
            id = 4,
            category = "Meals",
            title = "Before Eating",
            arabic = "بِسْمِ اللَّهِ",
            transliteration = "Bismillah.",
            translation = "In the name of Allah.",
            reference = "Sahih al-Bukhari 5376"
        ),
        DuaItem(
            id = 5,
            category = "Meals",
            title = "If You Forgot at the Start of a Meal",
            arabic = "بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ",
            transliteration = "Bismillahi awwalahu wa akhirahu.",
            translation = "In the name of Allah at its beginning and at its end.",
            reference = "Abu Dawud 3767"
        ),
        DuaItem(
            id = 6,
            category = "Meals",
            title = "After Finishing a Meal",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            transliteration = "Alhamdulillahil-ladhi at'amani hadha wa razaqanihi min ghayri hawlin minni wa la quwwah.",
            translation = "All praise is due to Allah who fed me this and provided it for me without any might or power from myself.",
            reference = "At-Tirmidhi 3458"
        ),
        DuaItem(
            id = 7,
            category = "Sleep & Waking",
            title = "Before Going to Sleep",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya.",
            translation = "In Your name, O Allah, I die and I live.",
            reference = "Sahih al-Bukhari 6324"
        ),
        DuaItem(
            id = 8,
            category = "Sleep & Waking",
            title = "Upon Waking Up",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Alhamdulillahil-ladhi ahyana ba'da ma amatana wa ilayhin-nushur.",
            translation = "All praise is due to Allah who gave us life after causing us to die, and to Him is the resurrection.",
            reference = "Sahih al-Bukhari 6312"
        ),
        DuaItem(
            id = 9,
            category = "Home & Mosque",
            title = "Leaving the Home",
            arabic = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillahi, tawakkaltu 'alallahi, wa la hawla wa la quwwata illa billah.",
            translation = "In the name of Allah, I place my trust in Allah, and there is no power nor strength except through Allah.",
            reference = "Abu Dawud 5095"
        ),
        DuaItem(
            id = 10,
            category = "Home & Mosque",
            title = "Entering the Mosque",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            transliteration = "Allahummaftah li abwaba rahmatik.",
            translation = "O Allah, open for me the doors of Your mercy.",
            reference = "Sahih Muslim 713"
        ),
        DuaItem(
            id = 11,
            category = "Home & Mosque",
            title = "Leaving the Mosque",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            transliteration = "Allahumma inni as'aluka min fadlik.",
            translation = "O Allah, I ask You of Your bounty.",
            reference = "Sahih Muslim 713"
        ),
        DuaItem(
            id = 12,
            category = "Travel",
            title = "Supplication for Travelling",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            transliteration = "Subhanal-ladhi sakhkhara lana hadha wa ma kunna lahu muqrinin, wa inna ila rabbina lamunqalibun.",
            translation = "Glory be to Him who has subjected this to us, and we could not have done so ourselves. Surely to our Lord we shall return.",
            reference = "Surah Az-Zukhruf 43:13–14"
        ),
        DuaItem(
            id = 13,
            category = "Knowledge",
            title = "Increase Me in Knowledge",
            arabic = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma.",
            translation = "My Lord, increase me in knowledge.",
            reference = "Surah Ta-Ha 20:114"
        ),
        DuaItem(
            id = 14,
            category = "Knowledge",
            title = "Ease of Speech & Understanding",
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي يَفْقَهُوا قَوْلِي",
            transliteration = "Rabbishrah li sadri, wa yassir li amri, wahlul 'uqdatan min lisani, yafqahu qawli.",
            translation = "My Lord, expand for me my chest, ease for me my task, and untie the knot from my tongue that they may understand my speech.",
            reference = "Surah Ta-Ha 20:25–28"
        ),
        DuaItem(
            id = 15,
            category = "Forgiveness",
            title = "Prophetic Dua for Parents",
            arabic = "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            transliteration = "Rabbir-hamhuma kama rabbayani saghira.",
            translation = "My Lord, have mercy upon them both as they brought me up when I was small.",
            reference = "Surah Al-Isra 17:24"
        ),
        DuaItem(
            id = 16,
            category = "Forgiveness",
            title = "Seeking Forgiveness (Istighfar)",
            arabic = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbana zalamna anfusana wa in lam taghfir lana wa tarhamna lanakunanna minal-khasirin.",
            translation = "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
            reference = "Surah Al-A'raf 7:23"
        ),
        DuaItem(
            id = 17,
            category = "Forgiveness",
            title = "Good in This World & the Hereafter",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
            translation = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
            reference = "Surah Al-Baqarah 2:201"
        ),
        DuaItem(
            id = 18,
            category = "Forgiveness",
            title = "Dua for Ease in Difficulty",
            arabic = "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            transliteration = "Allahumma la sahla illa ma ja'altahu sahlan, wa anta taj'alul-hazna idha shi'ta sahlan.",
            translation = "O Allah, there is no ease except in what You have made easy, and You make difficulty easy if You will.",
            reference = "Ibn Hibban 974"
        )
    )
}
