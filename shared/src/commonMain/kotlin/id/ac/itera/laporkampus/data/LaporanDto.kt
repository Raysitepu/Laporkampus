package id.ac.itera.laporkampus.data

import kotlinx.serialization.Serializable
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlin.io.encoding.Base64

@Serializable
data class LaporanDto(
    val id: Int, val judul: String, val lokasi: String, val status: String,
    val petugas: String? = null, val catatan: String? = null,
    val kategori: String = "Fasilitas", val urgensi: String = "Sedang",
    val fotoBase64: String? = null,
)

@Serializable
data class LaporanBaruDto(
    val judul: String, val lokasi: String,
    val kategori: String = "Fasilitas", val urgensi: String = "Sedang",
    val fotoBase64: String? = null, val clientId: String? = null,
)

fun LaporanDto.keLaporan() = Laporan(id, judul, lokasi, null,
    when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        "Ditolak" -> StatusLaporan.Ditolak(catatan.orEmpty())
        else -> StatusLaporan.Baru
    }, kategori, urgensi, fotoBase64?.let { Base64.decode(it) },
)

fun Laporan.keDto() = LaporanBaruDto(judul, lokasi, kategori, urgensi,
    foto?.let { Base64.encode(it) }, clientId)
