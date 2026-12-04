package id.ac.itera.laporkampus.ui

internal val KATEGORI = listOf("Fasilitas", "Kebersihan", "Keamanan", "Lainnya")
internal val URGENSI = listOf("Rendah", "Sedang", "Tinggi")

data class FormLaporanUiState(
    val judul: String = "", val lokasi: String = "", val prioritas: Int = 3,
    val sedangMengirim: Boolean = false, val pesan: String? = null,
    val kategori: String = "Fasilitas", val urgensi: String = "Sedang",
    val foto: ByteArray? = null, val drafTersimpan: Boolean = false,
) {
    val bisaKirim: Boolean get() = !sedangMengirim && judul.trim().length >= 3 && judul.length <= 40 && lokasi.isNotBlank()
        && kategori in KATEGORI && urgensi in URGENSI
    val galatJudul: String? get() = when {
        judul.trim().length < 3 -> "Judul minimal 3 huruf"
        judul.length > 40 -> "Judul maksimal 40 karakter"
        else -> null
    }
}
