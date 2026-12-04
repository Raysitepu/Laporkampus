package id.ac.itera.laporkampus.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

val KATEGORI = listOf("Fasilitas", "Kebersihan", "Keamanan", "Lainnya")
val GEDUNG = listOf("GKU 1", "GKU 2", "Laboratorium", "Perpustakaan", "Lainnya")
val URGENSI = listOf("Rendah", "Sedang", "Tinggi")

@Serializable
data class SaranLaporan(val kategori: String, val gedung: String, val urgensi: String, val alasan: String = "") {
    fun valid(): Boolean = kategori in KATEGORI && gedung in GEDUNG && urgensi in URGENSI
}

interface AsistenLaporan { suspend fun sarankan(isi: String): Result<SaranLaporan> }

/** Explicit demo implementation, never represented as a live Gemini result. */
class AsistenPalsu(private val jeda: Long = 300) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        delay(jeda)
        if (isi.isBlank()) return Result.failure(IllegalArgumentException("Tuliskan deskripsi laporan."))
        val teks = isi.lowercase()
        val kategori = when {
            listOf("sampah", "kotor", "bau", "smpah").any { it in teks } -> "Kebersihan"
            listOf("hilang", "maling", "curi", "berkelahi").any { it in teks } -> "Keamanan"
            listOf("ac", "lampu", "proyektor", "bocor", "kabel", "rusak").any { it in teks } -> "Fasilitas"
            else -> "Lainnya"
        }
        val gedung = when {
            "gku 2" in teks || "gku2" in teks -> "GKU 2"
            "gku 1" in teks || "gku1" in teks -> "GKU 1"
            "lab" in teks -> "Laboratorium"
            "perpustakaan" in teks -> "Perpustakaan"
            else -> "Lainnya"
        }
        val urgensi = when {
            listOf("api", "terbakar", "bahaya", "berkelahi", "tersengat").any { it in teks } -> "Tinggi"
            "sampah" in teks || "smpah" in teks -> "Rendah"
            else -> "Sedang"
        }
        return Result.success(SaranLaporan(kategori, gedung, urgensi, "Contoh mode demo. Periksa kondisi sebenarnya sebelum memakai saran."))
    }
}
