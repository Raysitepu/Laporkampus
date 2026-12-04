package id.ac.itera.laporkampus.ui

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val prioritas: Int = 3,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null
) {
    val bisaKirim: Boolean
        get() = !sedangMengirim &&
                judul.trim().length >= 3 && judul.length <= 40 &&
                lokasi.isNotBlank()

    val galatJudul: String?
        get() = if (judul.trim().length < 3) {
            "Judul minimal 3 huruf"
        } else {
            null
        }
}