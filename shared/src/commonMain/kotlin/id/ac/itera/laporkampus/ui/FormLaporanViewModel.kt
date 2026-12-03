package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormLaporanViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(FormLaporanUiState())

    val uiState = _uiState.asStateFlow()

    fun ubahJudul(judul: String) {
        _uiState.update {
            it.copy(judul = judul)
        }
    }

    fun ubahLokasi(lokasi: String) {
        _uiState.update {
            it.copy(lokasi = lokasi)
        }
    }

    fun ubahPrioritas(prioritas: Int) {
        _uiState.update {
            it.copy(prioritas = prioritas)
        }
    }

    fun kirim() {
        val state = _uiState.value

        if (!state.bisaKirim) return

        _uiState.update {
            it.copy(
                sedangMengirim = true,
                pesan = null
            )
        }

        viewModelScope.launch {

            delay(1000)

            val laporan = Laporan(
                id = (
                        PenyimpananLaporan.ambilSemua()
                            .maxOfOrNull { it.id } ?: 0
                        ) + 1,
                judul = state.judul,
                lokasi = state.lokasi,
                fotoUrl = null
            )

            PenyimpananLaporan.tambah(laporan)

            _uiState.update {
                it.copy(
                    sedangMengirim = false,
                    pesan = "Laporan berhasil dikirim"
                )
            }
        }
    }
}