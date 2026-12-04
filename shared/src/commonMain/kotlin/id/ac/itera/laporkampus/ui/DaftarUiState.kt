package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val laporan: List<Laporan>, val pesanOffline: String? = null) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
