package com.example.data.api

data class CountryDialCode(
    val isoCode: String,
    val nameAr: String,
    val dialCode: String,
    val flagEmoji: String,
    val exampleHint: String
)

sealed interface PhoneFormatResult {
    data class Valid(val e164: String, val nationalDisplay: String) : PhoneFormatResult
    data class Invalid(val errorMessageAr: String) : PhoneFormatResult
}

object PhoneNumberFormatter {

    val SUPPORTED_COUNTRIES: List<CountryDialCode> = listOf(
        CountryDialCode("EG", "مصر", "+20", "🇪🇬", "01012345678"),
        CountryDialCode("SA", "السعودية", "+966", "🇸🇦", "0501234567"),
        CountryDialCode("AE", "الإمارات", "+971", "🇦🇪", "0501234567"),
        CountryDialCode("KW", "الكويت", "+965", "🇰🇼", "50123456"),
        CountryDialCode("QA", "قطر", "+974", "🇶🇦", "33123456"),
        CountryDialCode("BH", "البحرين", "+973", "🇧🇭", "36123456"),
        CountryDialCode("OM", "عُمان", "+968", "🇴🇲", "92123456"),
        CountryDialCode("JO", "الأردن", "+962", "🇯🇴", "0791234567"),
        CountryDialCode("LB", "لبنان", "+961", "🇱🇧", "03123456"),
        CountryDialCode("MA", "المغرب", "+212", "🇲🇦", "0612345678"),
        CountryDialCode("TN", "تونس", "+216", "🇹🇳", "20123456"),
        CountryDialCode("US", "أمريكا", "+1", "🇺🇸", "2025550123"),
        CountryDialCode("GB", "بريطانيا", "+44", "🇬🇧", "07700900123")
    )

    val DEFAULT_COUNTRY: CountryDialCode = SUPPORTED_COUNTRIES.first()

    fun normalizeAsciiDigits(input: String): String {
        return buildString(input.length) {
            input.forEach { ch ->
                when (ch) {
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                    in '0'..'9' -> append(ch)
                }
            }
        }
    }

    fun formatToE164(
        country: CountryDialCode,
        rawPhoneInput: String
    ): PhoneFormatResult {
        val trimmed = rawPhoneInput.trim()
        if (trimmed.isEmpty()) {
            return PhoneFormatResult.Invalid("يرجى إدخال رقم الهاتف.")
        }

        val hasExplicitPlus = trimmed.startsWith("+")
        var digits = normalizeAsciiDigits(trimmed)
        if (digits.isEmpty()) {
            return PhoneFormatResult.Invalid("رقم الهاتف يجب أن يحتوي على أرقام صحيحة.")
        }

        val dialDigits = country.dialCode.removePrefix("+")

        // Strip international 00 prefix or explicit +countryCode if the user pasted full number
        if (digits.startsWith("00")) {
            digits = digits.removePrefix("00")
            if (digits.startsWith(dialDigits)) {
                digits = digits.removePrefix(dialDigits)
            }
        } else if (hasExplicitPlus && digits.startsWith(dialDigits)) {
            digits = digits.removePrefix(dialDigits)
        } else if (digits.startsWith(dialDigits) && digits.length >= dialDigits.length + 9) {
            // e.g. user typed "201115134295" while +20 is selected
            digits = digits.removePrefix(dialDigits)
        }

        return if (country.dialCode == "+20") {
            formatEgyptNumber(digits)
        } else {
            formatInternationalNumber(country, digits)
        }
    }

    private fun formatEgyptNumber(rawDigits: String): PhoneFormatResult {
        var subscriber = rawDigits
        if (subscriber.startsWith("0")) {
            subscriber = subscriber.removePrefix("0")
        }
        if (subscriber.length != 10) {
            return PhoneFormatResult.Invalid(
                "رقم الهاتف المصري يجب أن يتكون من 11 رقماً (مثل 01115134295) أو 10 أرقام بعد +20."
            )
        }
        val prefixTwo = subscriber.take(2)
        if (prefixTwo !in setOf("10", "11", "12", "15")) {
            return PhoneFormatResult.Invalid(
                "رقم الموبايل المصري يجب أن يبدأ بـ 010 أو 011 أو 012 أو 015."
            )
        }
        return PhoneFormatResult.Valid(
            e164 = "+20$subscriber",
            nationalDisplay = "0$subscriber"
        )
    }

    private fun formatInternationalNumber(
        country: CountryDialCode,
        rawDigits: String
    ): PhoneFormatResult {
        val subscriber = rawDigits.trimStart('0')
        if (subscriber.length !in 7..13) {
            return PhoneFormatResult.Invalid(
                "يرجى إدخال رقم هاتف صحيح لدولة ${country.nameAr} (مثال: ${country.exampleHint})."
            )
        }
        val dialDigits = country.dialCode.removePrefix("+")
        val fullLength = dialDigits.length + subscriber.length
        if (fullLength !in 8..15) {
            return PhoneFormatResult.Invalid("طول رقم الهاتف الدولي غير صحيح.")
        }
        return PhoneFormatResult.Valid(
            e164 = "${country.dialCode}$subscriber",
            nationalDisplay = subscriber
        )
    }

    fun normalizeOtpCode(rawCode: String): String {
        return normalizeAsciiDigits(rawCode).take(6)
    }

    fun isValidOtpCode(rawCode: String): Boolean {
        return normalizeOtpCode(rawCode).length == 6
    }

    fun toLocalEditablePhone(e164OrRaw: String?): String {
        if (e164OrRaw.isNullOrBlank()) return ""
        val trimmed = e164OrRaw.trim()
        return if (trimmed.startsWith("+20") && trimmed.length == 13) {
            "0" + trimmed.removePrefix("+20")
        } else {
            trimmed
        }
    }
}
