package com.example.data

import com.example.ui.theme.AppColorTheme
import com.example.util.toUrduDigits

/**
 * Exact page geometry of the bundled 15-line Arabic/Indo-Pak Quran Mushaf PDF
 * (King Fahd Complex edition — مجمع الملک فہد لطباعۃ المصحف الشریف).
 *
 * PDF pages 1..3: Cover, ornamental medallion, title page
 * PDF pages 4..613: Printed Mushaf pages 2..611 (Surah Al-Fatiha through Surah An-Nas)
 * PDF pages 614..616: رموزِ اوقاف (Waqf rules)
 * PDF page 617: Colophon / printing details
 * PDF pages 618..619: سورتوں کی فہرست (Printed Surah Index)
 * PDF pages 620..621: Final seal & ornamental back cover
 */
const val TOTAL_PDF_PAGES = 621
const val FIRST_MUSHAF_PDF_PAGE = 4
const val LAST_MUSHAF_PDF_PAGE = 613
const val TOTAL_MUSHAF_PAGES = 611
const val MUSHAF_PDF_OFFSET = 2 // pdfPage = printedMushafPage + 2

const val PDF_PAGE_COVER = 1
const val PDF_PAGE_WAQF_SIGNS = 614
const val PDF_PAGE_SURAH_INDEX = 618

/**
 * Returns the printed Mushaf page number (2..611) for main Quran pages, or null for cover/back matter.
 */
fun printedMushafPage(pdfPage: Int): Int? =
    if (pdfPage in FIRST_MUSHAF_PDF_PAGE..LAST_MUSHAF_PDF_PAGE) {
        pdfPage - MUSHAF_PDF_OFFSET
    } else {
        null
    }

/**
 * Converts a printed Mushaf page number (1..611) to its 1-based PDF page inside the bundled PDF.
 * Note: printed page 1 maps to Surah Al-Fatiha (PDF page 4 / printed p. 2) safely.
 */
fun pdfPageFromPrintedPage(printedPage: Int): Int =
    (printedPage + MUSHAF_PDF_OFFSET).coerceIn(FIRST_MUSHAF_PDF_PAGE, LAST_MUSHAF_PDF_PAGE)

/**
 * Friendly Urdu page label matching the attached PDF's exact structure.
 */
fun displayPageTitleUrdu(pdfPage: Int): String = when {
    pdfPage == 1 -> "سرورق"
    pdfPage == 2 -> "نقش و نگار"
    pdfPage == 3 -> "صفحہ عنوان"
    pdfPage in FIRST_MUSHAF_PDF_PAGE..LAST_MUSHAF_PDF_PAGE ->
        "صفحہ ${(pdfPage - MUSHAF_PDF_OFFSET).toUrduDigits()}"
    pdfPage in 614..616 -> "رموزِ اوقاف"
    pdfPage == 617 -> "اختتامی کلمات"
    pdfPage in 618..619 -> "سورتوں کی فہرست"
    pdfPage == 620 -> "مہرِ تصدیق"
    else -> "عقبی سرورق"
}

/**
 * Returns the short Urdu label for the page footer/counter pill.
 */
fun displayPageNumberUrdu(pdfPage: Int): String {
    val printed = printedMushafPage(pdfPage)
    return printed?.toUrduDigits() ?: when {
        pdfPage in 1..3 -> "سرورق"
        pdfPage in 614..616 -> "اوقاف"
        pdfPage in 618..619 -> "فہرست"
        else -> "آخری"
    }
}

data class ParaInfo(
    val number: Int,
    val nameArabic: String,
    val nameUrdu: String,
    val startingSurahUrdu: String,
    val startingRef: String,
    val printedStartPage: Int,
    val printedEndPage: Int,
    val pdfStartPage: Int = printedStartPage + MUSHAF_PDF_OFFSET,
    val pdfEndPage: Int = printedEndPage + MUSHAF_PDF_OFFSET,
) {
    val pageCount: Int
        get() = (printedEndPage - printedStartPage + 1).coerceAtLeast(1)
}

data class AyahItem(
    val numberInQuran: Int,
    val numberInSurah: Int,
    val text: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val juz: Int,
    val revelationType: String,
)

data class QuranPageData(
    val pageNumber: Int,
    val ayahs: List<AyahItem>,
    val isFromCache: Boolean = false,
) {
    val primaryJuz: Int
        get() = ayahs.firstOrNull()?.juz ?: paraForPdfPage(pageNumber).number

    val primarySurahName: String
        get() = ayahs.firstOrNull()?.surahNameArabic ?: paraForPdfPage(pageNumber).startingSurahUrdu
}

data class UserPreferences(
    val lastReadPage: Int = FIRST_MUSHAF_PDF_PAGE, // Default to Surah Al-Fatiha (PDF p. 4 / printed p. 2)
    val lastReadSurah: String = "سورۃ الفاتحہ",
    val colorTheme: AppColorTheme = AppColorTheme.SAPPHIRE,
    val volumeNavEnabled: Boolean = true,
    val volumeNavInverted: Boolean = false,
    val keepScreenOn: Boolean = true,
    val fontSizeSp: Float = 26f,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 6,
    val reminderMinute: Int = 0,
    val useMushafImages: Boolean = true,
)

object QuranParas {
    /**
     * Exact 30 Para index verified visually against every Para start page
     * of the user's attached 621-page King Fahd Complex 15-line Quran PDF.
     */
    val ALL_30_PARAS: List<ParaInfo> = listOf(
        ParaInfo(1, "الم", "الف لام میم", "سورۃ الفاتحہ", "۱:۱", 2, 22),
        ParaInfo(2, "سَيَقُولُ", "سیقول", "سورۃ البقرۃ", "۲:۱۴۲", 23, 42),
        ParaInfo(3, "تِلْكَ الرُّسُلُ", "تلک الرسل", "سورۃ البقرۃ", "۲:۲۵۳", 43, 62),
        ParaInfo(4, "لَنْ تَنَالُوا", "لن تنالوا", "سورۃ آل عمران", "۳:۹۳", 63, 82),
        ParaInfo(5, "وَالْمُحْصَنَاتُ", "والمحصنت", "سورۃ النساء", "۴:۲۴", 83, 102),
        ParaInfo(6, "لَا يُحِبُّ اللّٰهُ", "لا یحب اللہ", "سورۃ النساء", "۴:۱۴۸", 103, 122),
        ParaInfo(7, "وَإِذَا سَمِعُوا", "واذا سمعوا", "سورۃ المائدۃ", "۵:۸۲", 123, 142),
        ParaInfo(8, "وَلَوْ أَنَّنَا", "ولو اننا", "سورۃ الانعام", "۶:۱۱۱", 143, 162),
        ParaInfo(9, "قَالَ الْمَلَأُ", "قال الملا", "سورۃ الاعراف", "۷:۸۸", 163, 182),
        ParaInfo(10, "وَاعْلَمُوا", "واعلموا", "سورۃ الانفال", "۸:۴۱", 183, 202),
        ParaInfo(11, "يَعْتَذِرُونَ", "یعتذرون", "سورۃ التوبۃ", "۹:۹۳", 203, 222),
        ParaInfo(12, "وَمَا مِنْ دَابَّةٍ", "وما من دآبۃ", "سورۃ ہود", "۱۱:۶", 223, 242),
        ParaInfo(13, "وَمَا أُبَرِّئُ", "وما ابرئ", "سورۃ یوسف", "۱۲:۵۳", 243, 262),
        ParaInfo(14, "رُبَمَا", "ربما", "سورۃ الحجر", "۱۵:۱", 263, 282),
        ParaInfo(15, "سُبْحَانَ الَّذِي", "سبحن الذی", "سورۃ بنی اسرائیل", "۱۷:۱", 283, 302),
        ParaInfo(16, "قَالَ أَلَمْ", "قال الم", "سورۃ الکہف", "۱۸:۷۵", 303, 322),
        ParaInfo(17, "اقْتَرَبَ لِلنَّاسِ", "اقترب للناس", "سورۃ الانبیاء", "۲۱:۱", 323, 342),
        ParaInfo(18, "قَدْ أَفْلَحَ", "قد افلح", "سورۃ المؤمنون", "۲۳:۱", 343, 362),
        ParaInfo(19, "وَقَالَ الَّذِينَ", "وقال الذین", "سورۃ الفرقان", "۲۵:۲۱", 363, 382),
        ParaInfo(20, "أَمَّنْ خَلَقَ", "امن خلق", "سورۃ النمل", "۲۷:۵۶", 383, 402),
        ParaInfo(21, "اتْلُ مَا أُوحِيَ", "اتل ما اوحی", "سورۃ العنکبوت", "۲۹:۴۶", 403, 422),
        ParaInfo(22, "وَمَنْ يَقْنُتْ", "ومن یقنت", "سورۃ الاحزاب", "۳۳:۳۱", 423, 442),
        ParaInfo(23, "وَمَا لِيَ", "وما لی", "سورۃ یس", "۳۶:۲۸", 443, 462),
        ParaInfo(24, "فَمَنْ أَظْلَمُ", "فمن اظلم", "سورۃ الزمر", "۳۹:۳۲", 463, 482),
        ParaInfo(25, "إِلَيْهِ يُرَدُّ", "الیہ یرد", "سورۃ حٰم السجدہ", "۴۱:۴۷", 483, 502),
        ParaInfo(26, "حم", "حم", "سورۃ الاحقاف", "۴۶:۱", 503, 522),
        ParaInfo(27, "قَالَ فَمَا خَطْبُكُمْ", "قال فما خطبکم", "سورۃ الذاریات", "۵۱:۳۱", 523, 542),
        ParaInfo(28, "قَدْ سَمِعَ اللّٰهُ", "قد سمع اللہ", "سورۃ المجادلۃ", "۵۸:۱", 543, 562),
        ParaInfo(29, "تَبَارَكَ الَّذِي", "تبارک الذی", "سورۃ الملک", "۶۷:۱", 563, 586),
        ParaInfo(30, "عَمَّ يَتَسَاءَلُونَ", "عم یتساءلون", "سورۃ النباء", "۷۸:۱", 587, 611),
    )
}

fun paraForPdfPage(pdfPage: Int): ParaInfo {
    val safePage = pdfPage.coerceIn(1, TOTAL_PDF_PAGES)
    if (safePage < FIRST_MUSHAF_PDF_PAGE) return QuranParas.ALL_30_PARAS.first()
    if (safePage > LAST_MUSHAF_PDF_PAGE) return QuranParas.ALL_30_PARAS.last()
    return QuranParas.ALL_30_PARAS.find { safePage in it.pdfStartPage..it.pdfEndPage }
        ?: QuranParas.ALL_30_PARAS.first()
}

fun paraByNumber(number: Int): ParaInfo =
    QuranParas.ALL_30_PARAS.find { it.number == number } ?: QuranParas.ALL_30_PARAS.first()
