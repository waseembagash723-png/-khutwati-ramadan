package com.example.domain.services

import com.example.domain.model.AdhkarItem

object AdhkarCatalog {
    val items: List<AdhkarItem> = listOf(
        // Salawat on the Prophet (peace and blessings be upon him)
        AdhkarItem(
            id = "salawat_1",
            category = "salawat",
            textAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ.",
            translationEn = "O Allah, send prayers, peace, and blessings upon our Prophet Muhammad ﷺ.",
            sourceAr = "حديث شريف: مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا (مسلم)",
            sourceEn = "Sahih Muslim — One Salawat brings ten blessings from Allah",
            repeatCount = 10
        ),
        AdhkarItem(
            id = "salawat_2",
            category = "salawat",
            textAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            translationEn = "O Allah, send prayers upon Muhammad and the family of Muhammad as You sent prayers upon Ibrahim and the family of Ibrahim; indeed You are Praiseworthy and Glorious.",
            sourceAr = "الصيغة الإبراهيمية — متفق عليه (البخاري ومسلم)",
            sourceEn = "Al-Ibrahimiyyah — Sahih al-Bukhari & Muslim",
            repeatCount = 3
        ),
        AdhkarItem(
            id = "salawat_3",
            category = "salawat",
            textAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ عَبْدِكَ وَرَسُولِكَ النَّبِيِّ الْأُمِّيِّ وَعَلَى آلِهِ وَصَحْبِهِ وَسَلِّمْ تَسْلِيمًا.",
            translationEn = "O Allah, bestow prayers and abundant peace upon Muhammad, Your servant and Messenger, the unlettered Prophet, and upon his family and companions.",
            sourceAr = "فضل الصلاة على النبي ﷺ يوم الجمعة وفي كل حين",
            sourceEn = "Virtue of abundant Salawat",
            repeatCount = 10
        ),
        // Morning
        AdhkarItem(
            id = "morning_1",
            category = "morning",
            textAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            translationEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner; to Him belongs all sovereignty and praise, and He is over all things omnipotent.",
            sourceAr = "صحيح مسلم (2723)",
            sourceEn = "Sahih Muslim (2723)",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "morning_2",
            category = "morning",
            textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            translationEn = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant, and I abide by Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your favor upon me and I acknowledge my sin, so forgive me, for verily none can forgive sin except You.",
            sourceAr = "صحيح البخاري (6306) - سيد الاستغفار",
            sourceEn = "Sahih al-Bukhari (6306) - Sayyid al-Istighfar",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "morning_3",
            category = "morning",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            translationEn = "In the name of Allah with whose name nothing is harmed on earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
            sourceAr = "سنن أبي داود والترمذي",
            sourceEn = "Sunan Abi Dawud & At-Tirmidhi",
            repeatCount = 3
        ),
        AdhkarItem(
            id = "morning_4",
            category = "morning",
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            translationEn = "Glory be to Allah and praise be to Him.",
            sourceAr = "صحيح مسلم (2692)",
            sourceEn = "Sahih Muslim (2692)",
            repeatCount = 100
        ),
        // Evening
        AdhkarItem(
            id = "evening_1",
            category = "evening",
            textAr = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            translationEn = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone.",
            sourceAr = "صحيح مسلم (2723)",
            sourceEn = "Sahih Muslim (2723)",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "evening_2",
            category = "evening",
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            translationEn = "I seek refuge in the perfect words of Allah from the evil of that which He has created.",
            sourceAr = "صحيح مسلم (2709)",
            sourceEn = "Sahih Muslim (2709)",
            repeatCount = 3
        ),
        AdhkarItem(
            id = "evening_3",
            category = "evening",
            textAr = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            translationEn = "Allah is sufficient for me. None has the right to be worshipped except Him; upon Him I rely and He is the Lord of the Great Throne.",
            sourceAr = "سورة التوبة (129) / سنن أبي داود",
            sourceEn = "Surah At-Tawbah 9:129 / Abi Dawud",
            repeatCount = 7
        ),
        // After Prayer
        AdhkarItem(
            id = "prayer_1",
            category = "after_prayer",
            textAr = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            translationEn = "I ask Allah for forgiveness (3 times). O Allah, You are Peace and from You comes peace. Blessed are You, O Owner of Majesty and Honor.",
            sourceAr = "صحيح مسلم (591)",
            sourceEn = "Sahih Muslim (591)",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "prayer_2",
            category = "after_prayer",
            textAr = "سُبْحَانَ اللَّهِ (33)، وَالْحَمْدُ لِلَّهِ (33)، وَاللَّهُ أَكْبَرُ (33)، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.",
            translationEn = "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (33), followed by La ilaha illallahu wahdahu la sharika lah.",
            sourceAr = "صحيح مسلم (597)",
            sourceEn = "Sahih Muslim (597)",
            repeatCount = 1
        ),
        // Sleeping
        AdhkarItem(
            id = "sleep_1",
            category = "sleeping",
            textAr = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            translationEn = "In Your name, O Allah, I die and I live.",
            sourceAr = "صحيح البخاري (6324)",
            sourceEn = "Sahih al-Bukhari (6324)",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "sleep_2",
            category = "sleeping",
            textAr = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            translationEn = "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            sourceAr = "سنن أبي داود (5045)",
            sourceEn = "Sunan Abi Dawud (5045)",
            repeatCount = 3
        ),
        // Ramadan Dua
        AdhkarItem(
            id = "ramadan_1",
            category = "ramadan",
            textAr = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ.",
            translationEn = "Thirst has gone, the veins are moistened, and the reward is confirmed, if Allah wills.",
            sourceAr = "سنن أبي داود (2357) - دعاء الإفطار",
            sourceEn = "Sunan Abi Dawud (2357) - Breaking Fast",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "ramadan_2",
            category = "ramadan",
            textAr = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.",
            translationEn = "O Allah, You are Pardoning and You love pardon, so pardon me.",
            sourceAr = "سنن الترمذي (3513) - دعاء ليلة القدر",
            sourceEn = "Sunan At-Tirmidhi (3513) - Laylat al-Qadr",
            repeatCount = 3
        ),
        // General Dua
        AdhkarItem(
            id = "general_1",
            category = "general",
            textAr = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.",
            translationEn = "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire.",
            sourceAr = "سورة البقرة (201) / متفق عليه",
            sourceEn = "Surah Al-Baqarah 2:201 / Bukhari & Muslim",
            repeatCount = 1
        ),
        AdhkarItem(
            id = "general_2",
            category = "general",
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى.",
            translationEn = "O Allah, I ask You for guidance, piety, chastity, and self-sufficiency.",
            sourceAr = "صحيح مسلم (2721)",
            sourceEn = "Sahih Muslim (2721)",
            repeatCount = 1
        )
    )
}
