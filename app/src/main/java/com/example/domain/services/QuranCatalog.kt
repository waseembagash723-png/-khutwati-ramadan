package com.example.domain.services

import com.example.domain.model.QuranAyah
import com.example.domain.model.SurahInfo

object QuranCatalog {

    val allSurahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatihah", 7, 1, 1, 1, true),
        SurahInfo(2, "البقرة", "Al-Baqarah", 286, 2, 49, 1, false),
        SurahInfo(3, "آل عمران", "Aal-E-Imran", 200, 50, 76, 3, false),
        SurahInfo(4, "النساء", "An-Nisa", 176, 77, 106, 4, false),
        SurahInfo(5, "المائدة", "Al-Ma'idah", 120, 106, 127, 6, false),
        SurahInfo(6, "الأنعام", "Al-An'am", 165, 128, 150, 7, true),
        SurahInfo(7, "الأعراف", "Al-A'raf", 206, 151, 176, 8, true),
        SurahInfo(8, "الأنفال", "Al-Anfal", 75, 177, 186, 9, false),
        SurahInfo(9, "التوبة", "At-Tawbah", 129, 187, 207, 10, false),
        SurahInfo(10, "يونس", "Yunus", 109, 208, 221, 11, true),
        SurahInfo(11, "هود", "Hud", 123, 221, 235, 11, true),
        SurahInfo(12, "يوسف", "Yusuf", 111, 235, 248, 12, true),
        SurahInfo(13, "الرعد", "Ar-Ra'd", 43, 249, 255, 13, false),
        SurahInfo(14, "إبراهيم", "Ibrahim", 52, 255, 261, 13, true),
        SurahInfo(15, "الحجر", "Al-Hijr", 99, 262, 267, 14, true),
        SurahInfo(16, "النحل", "An-Nahl", 128, 267, 281, 14, true),
        SurahInfo(17, "الإسراء", "Al-Isra", 111, 282, 293, 15, true),
        SurahInfo(18, "الكهف", "Al-Kahf", 110, 293, 304, 15, true),
        SurahInfo(19, "مريم", "Maryam", 98, 305, 312, 16, true),
        SurahInfo(20, "طه", "Ta-Ha", 135, 312, 321, 16, true),
        SurahInfo(21, "الأنبياء", "Al-Anbiya", 112, 322, 331, 17, true),
        SurahInfo(22, "الحج", "Al-Hajj", 78, 332, 341, 17, false),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", 118, 342, 349, 18, true),
        SurahInfo(24, "النور", "An-Nur", 64, 350, 359, 18, false),
        SurahInfo(25, "الفرقان", "Al-Furqan", 77, 359, 366, 18, true),
        SurahInfo(26, "الشعراء", "Ash-Shu'ara", 227, 367, 376, 19, true),
        SurahInfo(27, "النمل", "An-Naml", 93, 377, 385, 19, true),
        SurahInfo(28, "القصص", "Al-Qasas", 88, 385, 396, 20, true),
        SurahInfo(29, "العنكبوت", "Al-Ankabut", 69, 396, 404, 20, true),
        SurahInfo(30, "الروم", "Ar-Rum", 60, 404, 410, 21, true),
        SurahInfo(31, "لقمان", "Luqman", 34, 411, 414, 21, true),
        SurahInfo(32, "السجدة", "As-Sajdah", 30, 415, 417, 21, true),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", 73, 418, 427, 21, false),
        SurahInfo(34, "سبأ", "Saba", 54, 428, 434, 22, true),
        SurahInfo(35, "فاطر", "Fatir", 45, 434, 440, 22, true),
        SurahInfo(36, "يس", "Ya-Sin", 83, 440, 445, 22, true),
        SurahInfo(37, "الصافات", "As-Saffat", 182, 446, 452, 23, true),
        SurahInfo(38, "ص", "Sad", 88, 453, 458, 23, true),
        SurahInfo(39, "الزمر", "Az-Zumar", 75, 458, 467, 23, true),
        SurahInfo(40, "غافر", "Ghafir", 85, 467, 476, 24, true),
        SurahInfo(41, "فصلت", "Fussilat", 54, 477, 482, 24, true),
        SurahInfo(42, "الشورى", "Ash-Shura", 53, 483, 489, 25, true),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", 89, 489, 495, 25, true),
        SurahInfo(44, "الدخان", "Ad-Dukhan", 59, 496, 498, 25, true),
        SurahInfo(45, "الجاثية", "Al-Jathiyah", 37, 499, 502, 25, true),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", 35, 502, 506, 26, true),
        SurahInfo(47, "محمد", "Muhammad", 38, 507, 510, 26, false),
        SurahInfo(48, "الفتح", "Al-Fath", 29, 511, 515, 26, false),
        SurahInfo(49, "الحجرات", "Al-Hujurat", 18, 515, 517, 26, false),
        SurahInfo(50, "ق", "Qaf", 45, 518, 520, 26, true),
        SurahInfo(51, "الذاريات", "Adh-Dhariyat", 60, 520, 523, 26, true),
        SurahInfo(52, "الطور", "At-Tur", 49, 523, 525, 27, true),
        SurahInfo(53, "النجم", "An-Najm", 62, 526, 528, 27, true),
        SurahInfo(54, "القمر", "Al-Qamar", 55, 528, 531, 27, true),
        SurahInfo(55, "الرحمن", "Ar-Rahman", 78, 531, 534, 27, false),
        SurahInfo(56, "الواقعة", "Al-Waqi'ah", 96, 534, 537, 27, true),
        SurahInfo(57, "الحديد", "Al-Hadid", 29, 537, 541, 27, false),
        SurahInfo(58, "المجادلة", "Al-Mujadila", 22, 542, 545, 28, false),
        SurahInfo(59, "الحشر", "Al-Hashr", 24, 545, 548, 28, false),
        SurahInfo(60, "الممتحنة", "Al-Mumtahanah", 13, 549, 551, 28, false),
        SurahInfo(61, "الصف", "As-Saff", 14, 551, 552, 28, false),
        SurahInfo(62, "الجمعة", "Al-Jumu'ah", 11, 553, 554, 28, false),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", 11, 554, 555, 28, false),
        SurahInfo(64, "التغابن", "At-Taghabun", 18, 556, 557, 28, false),
        SurahInfo(65, "الطلاق", "At-Talaq", 12, 558, 559, 28, false),
        SurahInfo(66, "التحريم", "At-Tahrim", 12, 560, 561, 28, false),
        SurahInfo(67, "الملك", "Al-Mulk", 30, 562, 564, 29, true),
        SurahInfo(68, "القلم", "Al-Qalam", 52, 564, 566, 29, true),
        SurahInfo(69, "الحاقة", "Al-Haqqah", 52, 566, 568, 29, true),
        SurahInfo(70, "المعارج", "Al-Ma'arij", 44, 568, 570, 29, true),
        SurahInfo(71, "نوح", "Nuh", 28, 570, 571, 29, true),
        SurahInfo(72, "الجن", "Al-Jinn", 28, 572, 573, 29, true),
        SurahInfo(73, "المزمل", "Al-Muzzammil", 20, 574, 575, 29, true),
        SurahInfo(74, "المدثر", "Al-Muddaththir", 56, 575, 577, 29, true),
        SurahInfo(75, "القيامة", "Al-Qiyamah", 40, 577, 578, 29, true),
        SurahInfo(76, "الإنسان", "Al-Insan", 31, 578, 580, 29, false),
        SurahInfo(77, "المرسلات", "Al-Mursalat", 50, 580, 581, 29, true),
        SurahInfo(78, "النبأ", "An-Naba", 40, 582, 583, 30, true),
        SurahInfo(79, "النازعات", "An-Nazi'at", 46, 583, 584, 30, true),
        SurahInfo(80, "عبس", "Abasa", 42, 585, 585, 30, true),
        SurahInfo(81, "التكوير", "At-Takwir", 29, 586, 586, 30, true),
        SurahInfo(82, "الانفطار", "Al-Infitar", 19, 587, 587, 30, true),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", 36, 587, 589, 30, true),
        SurahInfo(84, "الانشقاق", "Al-Inshiqaq", 25, 589, 589, 30, true),
        SurahInfo(85, "البروج", "Al-Buruj", 22, 590, 590, 30, true),
        SurahInfo(86, "الطارق", "At-Tariq", 17, 591, 591, 30, true),
        SurahInfo(87, "الأعلى", "Al-A'la", 19, 591, 592, 30, true),
        SurahInfo(88, "الغاشية", "Al-Ghashiyah", 26, 592, 592, 30, true),
        SurahInfo(89, "الفجر", "Al-Fajr", 30, 593, 594, 30, true),
        SurahInfo(90, "البلد", "Al-Balad", 20, 594, 594, 30, true),
        SurahInfo(91, "الشمس", "Ash-Shams", 15, 595, 595, 30, true),
        SurahInfo(92, "الليل", "Al-Layl", 21, 595, 596, 30, true),
        SurahInfo(93, "الضحى", "Ad-Duhaa", 11, 596, 596, 30, true),
        SurahInfo(94, "الشرح", "Ash-Sharh", 8, 596, 596, 30, true),
        SurahInfo(95, "التين", "At-Tin", 8, 597, 597, 30, true),
        SurahInfo(96, "العلق", "Al-Alaq", 19, 597, 597, 30, true),
        SurahInfo(97, "القدر", "Al-Qadr", 5, 598, 598, 30, true),
        SurahInfo(98, "البينة", "Al-Bayyinah", 8, 598, 599, 30, false),
        SurahInfo(99, "الزلزلة", "Az-Zalzalah", 8, 599, 599, 30, false),
        SurahInfo(100, "العاديات", "Al-Adiyat", 11, 599, 600, 30, true),
        SurahInfo(101, "القارعة", "Al-Qari'ah", 11, 600, 600, 30, true),
        SurahInfo(102, "التكاثر", "At-Takathur", 8, 600, 600, 30, true),
        SurahInfo(103, "العصر", "Al-Asr", 3, 601, 601, 30, true),
        SurahInfo(104, "الهمزة", "Al-Humazah", 9, 601, 601, 30, true),
        SurahInfo(105, "الفيل", "Al-Fil", 5, 601, 601, 30, true),
        SurahInfo(106, "قريش", "Quraysh", 4, 602, 602, 30, true),
        SurahInfo(107, "الماعون", "Al-Ma'un", 7, 602, 602, 30, true),
        SurahInfo(108, "الكوثر", "Al-Kawthar", 3, 602, 602, 30, true),
        SurahInfo(109, "الكافرون", "Al-Kafirun", 6, 603, 603, 30, true),
        SurahInfo(110, "النصر", "An-Nasr", 3, 603, 603, 30, false),
        SurahInfo(111, "المسد", "Al-Masad", 5, 603, 603, 30, true),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", 4, 604, 604, 30, true),
        SurahInfo(113, "الفلق", "Al-Falaq", 5, 604, 604, 30, true),
        SurahInfo(114, "الناس", "An-Nas", 6, 604, 604, 30, true)
    )

    // Standard 30 Juz starting Mushaf pages
    val juzStartPages: List<Pair<Int, Int>> = listOf(
        1 to 1, 2 to 22, 3 to 42, 4 to 62, 5 to 82,
        6 to 102, 7 to 121, 8 to 142, 9 to 162, 10 to 182,
        11 to 201, 12 to 222, 13 to 242, 14 to 262, 15 to 282,
        16 to 302, 17 to 322, 18 to 342, 19 to 362, 20 to 382,
        21 to 402, 22 to 422, 23 to 442, 24 to 462, 25 to 482,
        26 to 502, 27 to 522, 28 to 542, 29 to 562, 30 to 582
    )

    // Verified authentic Quranic text (never AI-generated) for key Surahs & verses
    val verifiedVerses: Map<Int, List<QuranAyah>> = mapOf(
        1 to listOf(
            QuranAyah(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 1),
            QuranAyah(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "All praise is due to Allah, Lord of the worlds -", 1),
            QuranAyah(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", 1),
            QuranAyah(1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense.", 1),
            QuranAyah(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", 1),
            QuranAyah(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path -", 1),
            QuranAyah(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked anger or of those who are astray.", 1)
        ),
        2 to listOf(
            QuranAyah(2, 1, "الم", "Alif, Lam, Meem.", 2),
            QuranAyah(2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "This is the Book about which there is no doubt, a guidance for those conscious of Allah -", 2),
            QuranAyah(2, 183, "يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ كَمَا كُتِبَ عَلَى الَّذِينَ مِن قَبْلِكُمْ لَعَلَّكُمْ تَتَّقُونَ", "O you who have believed, decreed upon you is fasting as it was decreed upon those before you that you may become righteous.", 28),
            QuranAyah(2, 185, "شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ هُدًى لِّلنَّاسِ وَبَيِّنَاتٍ مِّنَ الْهُدَىٰ وَالْفُرْقَانِ", "The month of Ramadan is that in which was revealed the Qur'an, a guidance for the people and clear proofs of guidance and criterion.", 28),
            QuranAyah(2, 186, "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ", "And when My servants ask you concerning Me - indeed I am near. I respond to the invocation of the supplicant when he calls upon Me.", 28),
            QuranAyah(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ", "Allah - there is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep.", 42)
        ),
        97 to listOf(
            QuranAyah(97, 1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Indeed, We sent the Qur'an down during the Night of Decree.", 598),
            QuranAyah(97, 2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "And what can make you know what is the Night of Decree?", 598),
            QuranAyah(97, 3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "The Night of Decree is better than a thousand months.", 598),
            QuranAyah(97, 4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "The angels and the Spirit descend therein by permission of their Lord for every matter.", 598),
            QuranAyah(97, 5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Peace it is until the emergence of dawn.", 598)
        ),
        103 to listOf(
            QuranAyah(103, 1, "وَالْعَصْرِ", "By time,", 601),
            QuranAyah(103, 2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,", 601),
            QuranAyah(103, 3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", 601)
        ),
        112 to listOf(
            QuranAyah(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, 'He is Allah, [who is] One,", 604),
            QuranAyah(112, 2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", 604),
            QuranAyah(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", 604),
            QuranAyah(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.'", 604)
        ),
        113 to listOf(
            QuranAyah(113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, 'I seek refuge in the Lord of daybreak", 604),
            QuranAyah(113, 2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", 604),
            QuranAyah(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", 604),
            QuranAyah(113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", 604),
            QuranAyah(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.'", 604)
        ),
        114 to listOf(
            QuranAyah(114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, 'I seek refuge in the Lord of mankind,", 604),
            QuranAyah(114, 2, "مَلِكِ النَّاسِ", "The Sovereign of mankind,", 604),
            QuranAyah(114, 3, "إِلَٰهِ النَّاسِ", "The God of mankind,", 604),
            QuranAyah(114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer -", 604),
            QuranAyah(114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind -", 604),
            QuranAyah(114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.'", 604)
        )
    )

    fun surahByPage(page: Int): SurahInfo =
        allSurahs.lastOrNull { page >= it.startPage } ?: allSurahs.first()

    fun surahByNumber(number: Int): SurahInfo =
        allSurahs.firstOrNull { it.number == number } ?: allSurahs.first()

    fun juzForPage(page: Int): Int =
        juzStartPages.lastOrNull { page >= it.second }?.first ?: 1
}
