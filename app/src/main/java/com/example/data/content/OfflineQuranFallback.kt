package com.example.data.content

import com.example.data.model.AyahItem
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary

/**
 * Bundled authentic Indonesian Al-Quran fallback for key short surahs so the reader
 * works seamlessly even on first launch without an active internet connection.
 */
object OfflineQuranFallback {

    val coreSurahs: List<SurahSummary> = listOf(
        SurahSummary(1, "Al-Fatihah", "الفاتحة", 7, "Mekah", "Pembukaan"),
        SurahSummary(2, "Al-Baqarah", "البقرة", 286, "Madinah", "Sapi Betina"),
        SurahSummary(18, "Al-Kahfi", "الكهف", 110, "Mekah", "Goa"),
        SurahSummary(36, "Yasin", "يس", 83, "Mekah", "Yasin"),
        SurahSummary(55, "Ar-Rahman", "الرحمن", 78, "Madinah", "Yang Maha Pemurah"),
        SurahSummary(56, "Al-Waqi'ah", "الواقعة", 96, "Mekah", "Hari Kiamat"),
        SurahSummary(67, "Al-Mulk", "الملك", 30, "Mekah", "Kerajaan"),
        SurahSummary(103, "Al-'Asr", "العصر", 3, "Mekah", "Masa"),
        SurahSummary(108, "Al-Kautsar", "الكوثر", 3, "Mekah", "Nikmat yang Banyak"),
        SurahSummary(112, "Al-Ikhlas", "الإخلاص", 4, "Mekah", "Ikhlas"),
        SurahSummary(113, "Al-Falaq", "الفلق", 5, "Mekah", "Waktu Subuh"),
        SurahSummary(114, "An-Nas", "الناس", 6, "Mekah", "Manusia"),
    )

    private val detailsMap: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", "Bismillāhir-raḥmānir-raḥīm(i).", "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang."),
            AyahItem(2, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَۙ", "Al-ḥamdu lillāhi rabbil-'ālamīn(a).", "Segala puji bagi Allah, Tuhan semesta alam,"),
            AyahItem(3, "الرَّحْمٰنِ الرَّحِيْمِۙ", "Ar-raḥmānir-raḥīm(i).", "Yang Maha Pengasih lagi Maha Penyayang,"),
            AyahItem(4, "مٰلِكِ يَوْمِ الدِّيْنِۗ", "Māliki yaumid-dīn(i).", "Pemilik hari Pembalasan."),
            AyahItem(5, "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَعِيْنُۗ", "Iyyāka na'budu wa iyyāka nasta'īn(u).", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami memohon pertolongan."),
            AyahItem(6, "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَۙ", "Ihdinaṣ-ṣirāṭal-mustaqīm(a).", "Bimbinglah kami ke jalan yang lurus,"),
            AyahItem(7, "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ەۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ ࣖ", "Ṣirāṭal-lażīna an'amta 'alaihim, gairil-magḍūbi 'alaihim wa laḍ-ḍāllīn(a).", "(yaitu) jalan orang-orang yang telah Engkau beri nikmat, bukan (jalan) mereka yang dimurkai dan bukan (pula jalan) orang-orang yang sesat."),
        ),
        103 to listOf(
            AyahItem(1, "وَالْعَصْرِۙ", "Wal-'aṣr(i).", "Demi masa,"),
            AyahItem(2, "اِنَّ الْاِنْسَانَ لَفِيْ خُسْرٍۙ", "Innal-insāna lafī khusr(in).", "sesungguhnya manusia benar-benar berada dalam kerugian,"),
            AyahItem(3, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصّٰلِحٰتِ وَتَوَاصَوْا بِالْحَقِّ ەۙ وَتَوَاصَوْا بِالصَّبْرِ ࣖ", "Illal-lażīna āmanū wa 'amiluṣ-ṣāliḥāti wa tawāṣau bil-ḥaqqi wa tawāṣau biṣ-ṣabr(i).", "kecuali orang-orang yang beriman dan beramal saleh serta saling menasihati untuk kebenaran dan saling menasihati untuk kesabaran."),
        ),
        108 to listOf(
            AyahItem(1, "اِنَّآ اَعْطَيْنٰكَ الْكَوْثَرَۗ", "Innā a'ṭainākal-kauṡar(a).", "Sesungguhnya Kami telah memberimu (Nabi Muhammad) nikmat yang banyak."),
            AyahItem(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْۗ", "Faṣalli lirabbika wanḥar.", "Maka, laksanakanlah salat karena Tuhanmu dan berkurbanlah!"),
            AyahItem(3, "اِنَّ شَانِئَكَ هُوَ الْاَبْتَرُ ࣖ", "Inna syāni'aka huwal-abtar(u).", "Sesungguhnya orang yang membencimu, dialah yang terputus (dari rahmat Allah)."),
        ),
        112 to listOf(
            AyahItem(1, "قُلْ هُوَ اللّٰهُ اَحَدٌۚ", "Qul huwallāhu aḥad(un).", "Katakanlah (Nabi Muhammad), \"Dialah Allah Yang Maha Esa.\""),
            AyahItem(2, "اَللّٰهُ الصَّمَدُۚ", "Allāhuṣ-ṣamad(u).", "Allah tempat meminta segala sesuatu."),
            AyahItem(3, "لَمْ يَلِدْ وَلَمْ يُوْلَدْۙ", "Lam yalid wa lam yūlad.", "Dia tidak beranak dan tidak pula diperanakkan"),
            AyahItem(4, "وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ ࣖ", "Wa lam yakul lahū kufuwan aḥad(un).", "serta tidak ada sesuatu pun yang setara dengan-Nya."),
        ),
        113 to listOf(
            AyahItem(1, "قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِۙ", "Qul a'ūżu birabbil-falaq(i).", "Katakanlah (Nabi Muhammad), \"Aku berlindung kepada Tuhan yang (menjaga) fajar (subuh)"),
            AyahItem(2, "مِنْ شَرِّ مَا خَلَقَۙ", "Min syarri mā khalaq(a).", "dari kejahatan (makhluk yang) Dia ciptakan,"),
            AyahItem(3, "وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَۙ", "Wa min syarri gāsiqin iżā waqab(a).", "dari kejahatan malam apabila telah gelap gulita,"),
            AyahItem(4, "وَمِنْ شَرِّ النَّفّٰثٰتِ فِى الْعُقَدِۙ", "Wa min syarrin-naffāṡāti fil-'uqad(i).", "dari kejahatan perempuan-perempuan (penyihir) yang meniup pada buhul-buhul (talinya),"),
            AyahItem(5, "وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ ࣖ", "Wa min syarri ḥāsidin iżā ḥasad(a).", "dan dari kejahatan orang yang dengki apabila dia dengki.\""),
        ),
        114 to listOf(
            AyahItem(1, "قُلْ اَعُوْذُ بِرَبِّ النَّاسِۙ", "Qul a'ūżu birabbin-nās(i).", "Katakanlah (Nabi Muhammad), \"Aku berlindung kepada Tuhan manusia,"),
            AyahItem(2, "مَلِكِ النَّاسِۙ", "Malikin-nās(i).", "raja manusia,"),
            AyahItem(3, "اِلٰهِ النَّاسِۙ", "Ilāhin-nās(i).", "sembahan manusia"),
            AyahItem(4, "مِنْ شَرِّ الْوَسْوَاسِ ەۙ الْخَنَّاسِۖ", "Min syarril-waswāsil-khannās(i).", "dari kejahatan (setan) pembisik yang bersembunyi,"),
            AyahItem(5, "الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِۙ", "Allażī yuwaswisu fī ṣudūrin-nās(i).", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
            AyahItem(6, "مِنَ الْجِنَّةِ وَالنَّاسِ ࣖ", "Minal jinnati wan-nās(i).", "dari (golongan) jin dan manusia.\""),
        ),
    )

    fun getDetailOrNull(surahNumber: Int): SurahDetail? {
        val summary = coreSurahs.find { it.number == surahNumber } ?: return null
        val rawAyahs = detailsMap[surahNumber] ?: return null
        val surahPad = surahNumber.toString().padStart(3, '0')
        val ayahsWithAudio = rawAyahs.map { ayah ->
            val ayahPad = ayah.numberInSurah.toString().padStart(3, '0')
            ayah.copy(
                audioUrl = ayah.audioUrl.ifBlank {
                    "https://everyayah.com/data/Alafasy_128kbps/${surahPad}${ayahPad}.mp3"
                }
            )
        }
        return SurahDetail(
            summary = summary,
            ayahs = ayahsWithAudio,
            fullAudioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/${surahNumber}.mp3",
            isOfflineFallback = true,
        )
    }
}
