package com.example.crypto

import java.text.Normalizer
import kotlin.math.log2

enum class NormalizationMode {
  RAW_UTF8,
  NFC,
  PERSIAN_UNIFIED,
}

enum class StrengthLevel {
  EMPTY,
  WEAK,
  MODERATE,
  STRONG,
  VERY_STRONG,
}

data class EntropyAssessment(
  val bits: Double,
  val progress: Float,
  val level: StrengthLevel,
  val characterCount: Int,
  val byteCount: Int,
)

data class CharByteInfo(
  val index: Int,
  val displaySymbol: String,
  val unicodeLabel: String,
  val description: String,
  val utf8Hex: String,
)

object PersianTextNormalizer {

  fun normalize(input: String, mode: NormalizationMode): String {
    return when (mode) {
      NormalizationMode.RAW_UTF8 -> input
      NormalizationMode.NFC -> Normalizer.normalize(input, Normalizer.Form.NFC)
      NormalizationMode.PERSIAN_UNIFIED -> {
        val unified = buildString(input.length) {
          for (ch in input.trim()) {
            when (ch) {
              '\u064A', '\u0649' -> append('\u06CC') // Arabic Yeh / Alef Maksura -> Persian Yeh
              '\u0643' -> append('\u06A9') // Arabic Kaf -> Persian Kaf
              in '\u0660'..'\u0669' -> append(('۰'.code + (ch.code - 0x0660)).toChar())
              else -> append(ch)
            }
          }
        }
        Normalizer.normalize(unified, Normalizer.Form.NFC)
      }
    }
  }

  fun inspectCharacters(text: String): List<CharByteInfo> {
    if (text.isEmpty()) return emptyList()
    val result = mutableListOf<CharByteInfo>()
    var i = 0
    var charIndex = 0
    while (i < text.length) {
      val codePoint = text.codePointAt(i)
      val charCount = Character.charCount(codePoint)
      val substring = text.substring(i, i + charCount)
      val bytes = substring.toByteArray(Charsets.UTF_8)
      val hexBytes = bytes.joinToString(" ") { "%02X".format(it) }
      val unicodeLabel = "U+%04X".format(codePoint)

      val (displaySymbol, description) = when (codePoint) {
        0x200C -> "ZWNJ" to "نیم‌فاصله (فاصله مجازی)"
        0x200D -> "ZWJ" to "اتصال مجازی"
        0x0020 -> "SPACE" to "فاصله معمولی"
        0x000A -> "↵" to "خط جدید"
        0x06CC -> substring to "یای فارسی"
        0x064A -> substring to "یای عربی (نقطه‌دار)"
        0x06A9 -> substring to "کاف فارسی"
        0x0643 -> substring to "کاف عربی"
        in 0x06F0..0x06F9 -> substring to "رقم فارسی"
        in 0x0660..0x0669 -> substring to "رقم عربی"
        in 0x0600..0x06FF -> substring to "حرف یا نشانه فارسی/عربی"
        in 0x0030..0x0039 -> substring to "رقم لاتین"
        in 0x0041..0x005A, in 0x0061..0x007A -> substring to "حرف لاتین"
        else -> substring to "کاراکتر یونیکد"
      }

      result.add(
        CharByteInfo(
          index = charIndex,
          displaySymbol = displaySymbol,
          unicodeLabel = unicodeLabel,
          description = description,
          utf8Hex = hexBytes,
        )
      )
      i += charCount
      charIndex++
    }
    return result
  }

  fun estimateEntropy(text: String, salt: String): EntropyAssessment {
    val combined = if (salt.isNotEmpty()) "$text$salt" else text
    val bytes = combined.toByteArray(Charsets.UTF_8)
    if (text.isEmpty()) {
      return EntropyAssessment(
        bits = 0.0,
        progress = 0f,
        level = StrengthLevel.EMPTY,
        characterCount = 0,
        byteCount = 0,
      )
    }

    var poolSize = 0
    var hasPersian = false
    var hasAsciiLower = false
    var hasAsciiUpper = false
    var hasDigits = false
    var hasSymbolsOrZwnj = false

    for (ch in combined) {
      when {
        ch.code in 0x0600..0x06FF -> hasPersian = true
        ch in 'a'..'z' -> hasAsciiLower = true
        ch in 'A'..'Z' -> hasAsciiUpper = true
        ch in '0'..'9' || ch.code in 0x06F0..0x06F9 || ch.code in 0x0660..0x0669 -> hasDigits = true
        else -> hasSymbolsOrZwnj = true
      }
    }

    if (hasPersian) poolSize += 38
    if (hasAsciiLower) poolSize += 26
    if (hasAsciiUpper) poolSize += 26
    if (hasDigits) poolSize += 10
    if (hasSymbolsOrZwnj) poolSize += 24
    if (poolSize == 0) poolSize = 20

    val uniqueCount = combined.toSet().size.coerceAtLeast(1)
    val diversityRatio = (uniqueCount.toDouble() / combined.length.toDouble()).coerceIn(0.35, 1.0)
    val rawBits = combined.length * log2(poolSize.toDouble()) * (0.55 + 0.45 * diversityRatio)
    val bits = rawBits.coerceAtLeast(0.0)
    val progress = (bits / 160.0).toFloat().coerceIn(0.05f, 1f)

    val level = when {
      bits < 45.0 -> StrengthLevel.WEAK
      bits < 80.0 -> StrengthLevel.MODERATE
      bits < 120.0 -> StrengthLevel.STRONG
      else -> StrengthLevel.VERY_STRONG
    }

    return EntropyAssessment(
      bits = bits,
      progress = progress,
      level = level,
      characterCount = text.codePointCount(0, text.length),
      byteCount = text.toByteArray(Charsets.UTF_8).size,
    )
  }
}
