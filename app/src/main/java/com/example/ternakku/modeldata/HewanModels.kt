package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = STATUS_TERSEDIA,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val isTersedia: Boolean
        get() = status.equals(STATUS_TERSEDIA, ignoreCase = true)

    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
    }
}

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = Hewan.STATUS_TERSEDIA
)

@Serializable
data class HewanListResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: List<Hewan> = emptyList()
)

@Serializable
data class HewanSingleResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: Hewan? = null
)

@Serializable
data class DeleteResponse(
    val success: Boolean = true,
    val message: String = ""
)

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = Hewan.STATUS_TERSEDIA
) {
    fun validate(): String? {
        if (nama.isBlank()) return "Nama hewan wajib diisi"
        if (jenis.isBlank()) return "Jenis hewan wajib diisi"
        val numericHarga = harga.trim().toLongOrNull()
        if (numericHarga == null || numericHarga <= 0L) {
            return "Harga harus berupa angka lebih dari 0"
        }
        if (numericHarga > 2_000_000_000L) {
            return "Harga maksimal Rp 2.000.000.000"
        }
        if (tanggalLahir.isNotBlank() && !HewanFormatter.isValidIsoDate(tanggalLahir.trim())) {
            return "Format tanggal lahir harus YYYY-MM-DD (contoh: 2024-03-15)"
        }
        return null
    }

    fun toRequest(): HewanRequest = HewanRequest(
        nama = nama.trim(),
        jenis = jenis.trim(),
        tanggalLahir = tanggalLahir.trim().ifBlank { null },
        harga = harga.trim().toLong(),
        status = status
    )

    companion object {
        fun fromHewan(hewan: Hewan): HewanFormState = HewanFormState(
            nama = hewan.nama,
            jenis = hewan.jenis,
            tanggalLahir = hewan.tanggalLahir.orEmpty(),
            harga = hewan.harga.toString(),
            status = hewan.status
        )
    }
}

object HewanFormatter {
    private val indonesiaLocale: Locale = Locale.Builder().setLanguage("id").setRegion("ID").build()
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun isValidIsoDate(value: String): Boolean {
        if (!dateRegex.matches(value)) return false
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            sdf.parse(value) != null
        }.getOrDefault(false)
    }

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
        return "Rp ${formatter.format(amount)}"
    }

    fun hitungUmur(tanggalLahir: String?): String {
        if (tanggalLahir.isNullOrBlank()) return "Belum dicatat"
        val trimmed = tanggalLahir.trim()
        if (!isValidIsoDate(trimmed)) return trimmed

        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val parsedDate = sdf.parse(trimmed) ?: return trimmed
            val birthCal = Calendar.getInstance().apply { time = parsedDate }
            val nowCal = Calendar.getInstance()

            if (birthCal.after(nowCal)) return "Tanggal belum tiba"

            var years = nowCal.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
            var months = nowCal.get(Calendar.MONTH) - birthCal.get(Calendar.MONTH)
            var days = nowCal.get(Calendar.DAY_OF_MONTH) - birthCal.get(Calendar.DAY_OF_MONTH)

            if (days < 0) {
                months -= 1
                val prevMonth = (nowCal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            }
            if (months < 0) {
                years -= 1
                months += 12
            }

            when {
                years > 0 && months > 0 -> "$years thn $months bln"
                years > 0 -> "$years tahun"
                months > 0 -> "$months bulan"
                else -> "$days hari"
            }
        }.getOrDefault(trimmed)
    }
}
