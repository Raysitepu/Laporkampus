package id.ac.itera.laporkampus.model

sealed class StatusLaporan {
    data object Baru : StatusLaporan()

    data class Diproses(
        val petugas: String
    ) : StatusLaporan()

    data class Selesai(
        val catatan: String
    ) : StatusLaporan()
}

fun warna(s: StatusLaporan): String = when (s) {
    StatusLaporan.Baru -> "abu-abu"
    is StatusLaporan.Diproses -> "kuning"
    is StatusLaporan.Selesai -> "hijau"
}