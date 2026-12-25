package com.example.util

private val URDU_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
private val ARABIC_INDIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun Int.toUrduDigits(): String {
    val raw = this.toString()
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch in '0'..'9') {
            sb.append(URDU_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toArabicDigits(): String {
    val raw = this.toString()
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch in '0'..'9') {
            sb.append(ARABIC_INDIC_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun String.normalizeDigitsToAscii(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        when (ch) {
            in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
            in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun formatTimeUrdu(hour24: Int, minute: Int): String {
    val period = if (hour24 < 12) "صبح" else if (hour24 < 17) "دوپہر" else if (hour24 < 20) "شام" else "رات"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val minStr = minute.toString().padStart(2, '0').map {
        if (it in '0'..'9') URDU_DIGITS[it - '0'] else it
    }.joinToString("")
    return "$period ${hour12.toUrduDigits()}:$minStr"
}
