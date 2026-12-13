package com.example.sofrehyar.core.util

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Calendar
import java.util.regex.Pattern

data class ScannedExpiryResult(
    val rawText: String,
    val formattedJalali: String,
    val dateMillis: Long
)

object ExpiryDateAnalyzer {

    // الگوهای تشخیص تاریخ شمسی و میلادی در متن‌های لِیبِل
    private val JALALI_FULL_PATTERN = Pattern.compile("""\b(13\d{2}|14\d{2})[/. :-](0?[1-9]|1[0-2])[/. :-](0?[1-9]|[12]\d|3[01])\b""")
    private val JALALI_SHORT_PATTERN = Pattern.compile("""\b(0[0-9]|1[0-9]|2[0-9]|3[0-9])[/. :-](0?[1-9]|1[0-2])[/. :-](0?[1-9]|[12]\d|3[01])\b""")
    private val GREGORIAN_FULL_PATTERN = Pattern.compile("""\b(202\d|203\d)[/. :-](0?[1-9]|1[0-2])[/. :-](0?[1-9]|[12]\d|3[01])\b""")
    private val GREGORIAN_REVERSE_PATTERN = Pattern.compile("""\b(0?[1-9]|[12]\d|3[01])[/. :-](0?[1-9]|1[0-2])[/. :-](202\d|203\d)\b""")

    private val textRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    fun analyzeBitmap(bitmap: Bitmap, onResult: (ScannedExpiryResult?) -> Unit) {
        val image = InputImage.fromBitmap(bitmap, 0)
        analyzeInputImage(image, onResult)
    }

    fun analyzeInputImage(inputImage: InputImage, onResult: (ScannedExpiryResult?) -> Unit) {
        textRecognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val result = extractExpiryDate(visionText.text)
                onResult(result)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    fun extractExpiryDate(text: String): ScannedExpiryResult? {
        if (text.isBlank()) return null

        val cleanText = JalaliDateUtils.convertPersianToEnglishDigits(text)
        val lines = cleanText.split("\n", "\r")

        // ترجیح با خطوطی است که حاوی کلمات کلیدی تاریخ انقضا مانند exp، expiry، انقضا هستند
        val expiryKeywordRegex = Regex("""(?i)(exp|expiry|best|bb|انقضا|انقضاء|م انقضا|ت\.انقضا)""")

        val prioritizedLines = lines.sortedByDescending { expiryKeywordRegex.containsMatchIn(it) }

        for (line in prioritizedLines) {
            val result = findDateInText(line)
            if (result != null) {
                return result
            }
        }

        // اگر در خطوط با اولویت پیدا نشد، کل متن بررسی می‌شود
        return findDateInText(cleanText)
    }

    private fun findDateInText(input: String): ScannedExpiryResult? {
        // 1. بررسی تاریخ شمسی ۴ رقمی (مثلاً 1404/05/20)
        val jFullMatcher = JALALI_FULL_PATTERN.matcher(input)
        if (jFullMatcher.find()) {
            val year = jFullMatcher.group(1)?.toIntOrNull() ?: return null
            val month = jFullMatcher.group(2)?.toIntOrNull() ?: return null
            val day = jFullMatcher.group(3)?.toIntOrNull() ?: return null

            val (gY, gM, gD) = JalaliDateUtils.jalaliToGregorian(year, month, day)
            val cal = Calendar.getInstance().apply {
                set(gY, gM - 1, gD, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val millis = cal.timeInMillis
            val formatted = JalaliDateUtils.formatDate(millis)
            return ScannedExpiryResult(jFullMatcher.group(0) ?: "", formatted, millis)
        }

        // 2. بررسی تاریخ میلادی YYYY/MM/DD (مثلاً 2025/11/20)
        val gFullMatcher = GREGORIAN_FULL_PATTERN.matcher(input)
        if (gFullMatcher.find()) {
            val year = gFullMatcher.group(1)?.toIntOrNull() ?: return null
            val month = gFullMatcher.group(2)?.toIntOrNull() ?: return null
            val day = gFullMatcher.group(3)?.toIntOrNull() ?: return null

            val cal = Calendar.getInstance().apply {
                set(year, month - 1, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val millis = cal.timeInMillis
            val formatted = JalaliDateUtils.formatDate(millis)
            return ScannedExpiryResult(gFullMatcher.group(0) ?: "", formatted, millis)
        }

        // 3. بررسی تاریخ میلادی DD/MM/YYYY (مثلاً 20/11/2025)
        val gRevMatcher = GREGORIAN_REVERSE_PATTERN.matcher(input)
        if (gRevMatcher.find()) {
            val day = gRevMatcher.group(1)?.toIntOrNull() ?: return null
            val month = gRevMatcher.group(2)?.toIntOrNull() ?: return null
            val year = gRevMatcher.group(3)?.toIntOrNull() ?: return null

            val cal = Calendar.getInstance().apply {
                set(year, month - 1, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val millis = cal.timeInMillis
            val formatted = JalaliDateUtils.formatDate(millis)
            return ScannedExpiryResult(gRevMatcher.group(0) ?: "", formatted, millis)
        }

        // 4. بررسی تاریخ کوتاه شمسی ۲ رقمی (مثلاً 04/05/20 -> 1404/05/20)
        val jShortMatcher = JALALI_SHORT_PATTERN.matcher(input)
        if (jShortMatcher.find()) {
            val shortYear = jShortMatcher.group(1)?.toIntOrNull() ?: return null
            val month = jShortMatcher.group(2)?.toIntOrNull() ?: return null
            val day = jShortMatcher.group(3)?.toIntOrNull() ?: return null

            val fullYear = if (shortYear < 70) 1400 + shortYear else 1300 + shortYear
            val (gY, gM, gD) = JalaliDateUtils.jalaliToGregorian(fullYear, month, day)
            val cal = Calendar.getInstance().apply {
                set(gY, gM - 1, gD, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val millis = cal.timeInMillis
            val formatted = JalaliDateUtils.formatDate(millis)
            return ScannedExpiryResult(jShortMatcher.group(0) ?: "", formatted, millis)
        }

        return null
    }
}
