package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class SerializedAyah(
    val numberInQuran: Int,
    val numberInSurah: Int,
    val text: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val juz: Int,
    val revelationType: String,
)

class QuranRepository(
    private val apiService: QuranApiService,
    private val pageDao: QuranPageDao,
) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val ayahListType = Types.newParameterizedType(List::class.java, SerializedAyah::class.java)
    private val ayahListAdapter = moshi.adapter<List<SerializedAyah>>(ayahListType)

    private val memoryCache = mutableMapOf<Int, QuranPageData>()

    fun observeCachedPageCount(): Flow<Int> = pageDao.observeCachedPageCount()

    suspend fun loadPage(pageNumber: Int): Result<QuranPageData> = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, TOTAL_MUSHAF_PAGES)

        // 1. Check in-memory cache
        memoryCache[safePage]?.let { return@withContext Result.success(it) }

        // 2. Check Room offline cache
        val cachedEntity = pageDao.getPage(safePage)
        if (cachedEntity != null) {
            val parsed = parseAyahs(cachedEntity.ayahsJson)
            if (!parsed.isNullOrEmpty()) {
                val pageData = QuranPageData(
                    pageNumber = safePage,
                    ayahs = parsed,
                    isFromCache = true,
                )
                memoryCache[safePage] = pageData
                return@withContext Result.success(pageData)
            }
        }

        // 3. Fetch real Uthmani Quran text from AlQuran Cloud API
        try {
            val response = apiService.getPage(safePage)
            val ayahs = response.data.ayahs.map { dto ->
                val cleanedText = stripLeadingBismillahIfNeeded(
                    text = dto.text,
                    surahNumber = dto.surah.number,
                    numberInSurah = dto.numberInSurah,
                )
                AyahItem(
                    numberInQuran = dto.number,
                    numberInSurah = dto.numberInSurah,
                    text = cleanedText,
                    surahNumber = dto.surah.number,
                    surahNameArabic = dto.surah.name,
                    surahNameEnglish = dto.surah.englishName,
                    juz = dto.juz,
                    revelationType = dto.surah.revelationType,
                )
            }

            if (ayahs.isNotEmpty()) {
                val serialized = ayahs.map {
                    SerializedAyah(
                        numberInQuran = it.numberInQuran,
                        numberInSurah = it.numberInSurah,
                        text = it.text,
                        surahNumber = it.surahNumber,
                        surahNameArabic = it.surahNameArabic,
                        surahNameEnglish = it.surahNameEnglish,
                        juz = it.juz,
                        revelationType = it.revelationType,
                    )
                }
                pageDao.insertPage(
                    CachedQuranPageEntity(
                        pageNumber = safePage,
                        ayahsJson = ayahListAdapter.toJson(serialized),
                        cachedAtMillis = System.currentTimeMillis(),
                    )
                )
                val pageData = QuranPageData(
                    pageNumber = safePage,
                    ayahs = ayahs,
                    isFromCache = false,
                )
                memoryCache[safePage] = pageData
                return@withContext Result.success(pageData)
            }
        } catch (_: Exception) {
            // Fall through to bundled authentic starter pages if offline
        }

        // 4. Instant authentic offline fallback for Page 1 (Al-Fatiha) and Page 604 (Last 3 Surahs)
        bundledOfflinePage(safePage)?.let { fallback ->
            memoryCache[safePage] = fallback
            return@withContext Result.success(fallback)
        }

        Result.failure(IllegalStateException("Unable to load page $safePage offline"))
    }

    private fun parseAyahs(json: String): List<AyahItem>? {
        return try {
            ayahListAdapter.fromJson(json)?.map {
                AyahItem(
                    numberInQuran = it.numberInQuran,
                    numberInSurah = it.numberInSurah,
                    text = it.text,
                    surahNumber = it.surahNumber,
                    surahNameArabic = it.surahNameArabic,
                    surahNameEnglish = it.surahNameEnglish,
                    juz = it.juz,
                    revelationType = it.revelationType,
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun stripLeadingBismillahIfNeeded(
        text: String,
        surahNumber: Int,
        numberInSurah: Int,
    ): String {
        if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) {
            return text.trim()
        }
        val candidates = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
            "بسم الله الرحمن الرحيم",
        )
        var trimmed = text.trim()
        for (prefix in candidates) {
            if (trimmed.startsWith(prefix)) {
                trimmed = trimmed.removePrefix(prefix).trim()
                break
            }
        }
        return trimmed.ifEmpty { text.trim() }
    }

    private fun bundledOfflinePage(page: Int): QuranPageData? = when (page) {
        1 -> QuranPageData(
            pageNumber = 1,
            isFromCache = true,
            ayahs = listOf(
                AyahItem(1, 1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
                AyahItem(2, 2, "الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِينَ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
                AyahItem(3, 3, "الرَّحْمٰنِ الرَّحِيمِ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
                AyahItem(4, 4, "مَالِكِ يَوْمِ الدِّينِ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
                AyahItem(5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
                AyahItem(6, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
                AyahItem(7, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", 1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", 1, "Meccan"),
            ),
        )
        604 -> QuranPageData(
            pageNumber = 604,
            isFromCache = true,
            ayahs = listOf(
                AyahItem(6222, 1, "قُلْ هُوَ اللّٰهُ أَحَدٌ", 112, "سُورَةُ الإِخْلَاصِ", "Al-Ikhlas", 30, "Meccan"),
                AyahItem(6223, 2, "اللّٰهُ الصَّمَدُ", 112, "سُورَةُ الإِخْلَاصِ", "Al-Ikhlas", 30, "Meccan"),
                AyahItem(6224, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", 112, "سُورَةُ الإِخْلَاصِ", "Al-Ikhlas", 30, "Meccan"),
                AyahItem(6225, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", 112, "سُورَةُ الإِخْلَاصِ", "Al-Ikhlas", 30, "Meccan"),
                AyahItem(6226, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", 113, "سُورَةُ الفَلَقِ", "Al-Falaq", 30, "Meccan"),
                AyahItem(6227, 2, "مِن شَرِّ مَا خَلَقَ", 113, "سُورَةُ الفَلَقِ", "Al-Falaq", 30, "Meccan"),
                AyahItem(6228, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", 113, "سُورَةُ الفَلَقِ", "Al-Falaq", 30, "Meccan"),
                AyahItem(6229, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", 113, "سُورَةُ الفَلَقِ", "Al-Falaq", 30, "Meccan"),
                AyahItem(6230, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", 113, "سُورَةُ الفَلَقِ", "Al-Falaq", 30, "Meccan"),
                AyahItem(6231, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", 114, "سُورَةُ النَّاسِ", "An-Nas", 30, "Meccan"),
                AyahItem(6232, 2, "مَلِكِ النَّاسِ", 114, "سُورَةُ النَّاسِ", "An-Nas", 30, "Meccan"),
                AyahItem(6233, 3, "إِلٰهِ النَّاسِ", 114, "سُورَةُ النَّاسِ", "An-Nas", 30, "Meccan"),
                AyahItem(6234, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", 114, "سُورَةُ النَّاسِ", "An-Nas", 30, "Meccan"),
                AyahItem(6235, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", 114, "سُورَةُ النَّاسِ", "An-Nas", 30, "Meccan"),
                AyahItem(6236, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", 114, "سُورَةُ النَّاسِ", "An-Nas", 30, "Meccan"),
            ),
        )
        else -> null
    }
}
