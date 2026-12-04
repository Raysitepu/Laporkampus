package id.ac.itera.laporkampus.data

import kotlinx.serialization.Serializable
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val status: String,
    val petugas: String? = null,
    val catatan: String? = null
)

@Serializable
data class LaporanBaruDto(
    val judul: String,
    val lokasi: String
)

fun LaporanDto.keLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" ->
            StatusLaporan.Diproses(petugas.orEmpty())

        "Selesai" ->
            StatusLaporan.Selesai(catatan.orEmpty())

        else -> StatusLaporan.Baru
    }
)