package com.example.ternakku

import com.example.ternakku.modeldata.ApiErrorParser
import com.example.ternakku.modeldata.HewanFormState
import com.example.ternakku.modeldata.HewanFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TernakModelTests {

    @Test
    fun parseErrorBody_extractsSingleMessage() {
        val raw = """{"message":"Email sudah digunakan"}"""
        assertEquals("Email sudah digunakan", ApiErrorParser.parseErrorBody(raw))
    }

    @Test
    fun parseErrorBody_extractsValidationErrorsArray() {
        val raw = """{"success":false,"errors":[{"msg":"Username minimal 3 karakter"},{"msg":"Password minimal 8 karakter"}]}"""
        assertEquals(
            "Username minimal 3 karakter\nPassword minimal 8 karakter",
            ApiErrorParser.parseErrorBody(raw)
        )
    }

    @Test
    fun hewanFormValidation_validAndInvalidCases() {
        val valid = HewanFormState(
            nama = "Sapi Limousin",
            jenis = "Sapi",
            tanggalLahir = "2024-03-15",
            harga = "25000000",
            status = "tersedia"
        )
        assertNull(valid.validate())

        val invalidDate = valid.copy(tanggalLahir = "15-03-2024")
        assertNotNull(invalidDate.validate())

        val invalidHarga = valid.copy(harga = "0")
        assertNotNull(invalidHarga.validate())
    }

    @Test
    fun formatRupiah_and_isValidIsoDate() {
        assertEquals("Rp 24.500.000", HewanFormatter.formatRupiah(24_500_000L))
        assertTrue(HewanFormatter.isValidIsoDate("2024-03-15"))
        assertFalse(HewanFormatter.isValidIsoDate("2024-02-30"))
    }
}
