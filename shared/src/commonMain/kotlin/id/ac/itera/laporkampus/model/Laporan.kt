package id.ac.itera.laporkampus.model

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val fotoUrl: String?,
    val status: StatusLaporan = StatusLaporan.Baru,
    val kategori: String = "Fasilitas",
    val urgensi: String = "Sedang",
    val foto: ByteArray? = null,
    val menungguSinkron: Boolean = false,
    val clientId: String? = null,
)
