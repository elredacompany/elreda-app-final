package com.example

import com.example.data.api.PhoneFormatResult
import com.example.data.api.PhoneNumberFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneAuthFormatterTest {

    private val egypt = PhoneNumberFormatter.SUPPORTED_COUNTRIES.first { it.isoCode == "EG" }
    private val ksa = PhoneNumberFormatter.SUPPORTED_COUNTRIES.first { it.isoCode == "SA" }
    private val usa = PhoneNumberFormatter.SUPPORTED_COUNTRIES.first { it.isoCode == "US" }

    @Test
    fun `egyptian local number with leading zero formats to E164 without duplicate zero`() {
        val result = PhoneNumberFormatter.formatToE164(egypt, "01115134295")
        assertTrue(result is PhoneFormatResult.Valid)
        val valid = result as PhoneFormatResult.Valid
        assertEquals("+201115134295", valid.e164)
        assertEquals("01115134295", valid.nationalDisplay)
    }

    @Test
    fun `egyptian number without leading zero formats to E164`() {
        val result = PhoneNumberFormatter.formatToE164(egypt, "1012345678")
        assertTrue(result is PhoneFormatResult.Valid)
        assertEquals("+201012345678", (result as PhoneFormatResult.Valid).e164)
    }

    @Test
    fun `egyptian number with arabic indic digits and spaces normalizes cleanly`() {
        val result = PhoneNumberFormatter.formatToE164(egypt, "٠١٥٥ ١٢٣ ٤٥٦٧")
        assertTrue(result is PhoneFormatResult.Valid)
        assertEquals("+201551234567", (result as PhoneFormatResult.Valid).e164)
    }

    @Test
    fun `egyptian number pasted with +20 or 0020 avoids double prefix`() {
        val withPlus = PhoneNumberFormatter.formatToE164(egypt, "+20 122 345 6789")
        assertTrue(withPlus is PhoneFormatResult.Valid)
        assertEquals("+201223456789", (withPlus as PhoneFormatResult.Valid).e164)

        val with00 = PhoneNumberFormatter.formatToE164(egypt, "00201115134295")
        assertTrue(with00 is PhoneFormatResult.Valid)
        assertEquals("+201115134295", (with00 as PhoneFormatResult.Valid).e164)
    }

    @Test
    fun `invalid egyptian prefix or short length returns Invalid`() {
        val wrongPrefix = PhoneNumberFormatter.formatToE164(egypt, "01312345678")
        assertTrue(wrongPrefix is PhoneFormatResult.Invalid)

        val tooShort = PhoneNumberFormatter.formatToE164(egypt, "011123")
        assertTrue(tooShort is PhoneFormatResult.Invalid)
    }

    @Test
    fun `international numbers strip leading trunk zero and format to E164`() {
        val ksaResult = PhoneNumberFormatter.formatToE164(ksa, "0501234567")
        assertTrue(ksaResult is PhoneFormatResult.Valid)
        assertEquals("+966501234567", (ksaResult as PhoneFormatResult.Valid).e164)

        val usResult = PhoneNumberFormatter.formatToE164(usa, "202-555-0123")
        assertTrue(usResult is PhoneFormatResult.Valid)
        assertEquals("+12025550123", (usResult as PhoneFormatResult.Valid).e164)
    }

    @Test
    fun `otp code normalizes arabic digits and enforces six digits`() {
        assertEquals("123456", PhoneNumberFormatter.normalizeOtpCode("١٢٣٤٥٦"))
        assertTrue(PhoneNumberFormatter.isValidOtpCode("١٢٣٤٥٦"))
        assertFalse(PhoneNumberFormatter.isValidOtpCode("12345"))
    }

    @Test
    fun `toLocalEditablePhone converts +20 E164 back to Egyptian local format`() {
        assertEquals("01115134295", PhoneNumberFormatter.toLocalEditablePhone("+201115134295"))
        assertEquals("+966501234567", PhoneNumberFormatter.toLocalEditablePhone("+966501234567"))
    }
}
