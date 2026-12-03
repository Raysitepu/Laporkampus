
package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed class DetailUiState {

    data object Memuat : DetailUiState()

    data class Ada(
        val laporan: Laporan
    ) : DetailUiState()

    data object TidakDitemukan : DetailUiState()
}

class DetailViewModel(id: Int) : ViewModel() {

    val uiState: StateFlow<DetailUiState> =
        PenyimpananLaporan.daftar
            .map { semua ->

                val laporan = semua.find {
                    it.id == id
                }

                if (laporan == null) {
                    DetailUiState.TidakDitemukan
                } else {
                    DetailUiState.Ada(laporan)
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DetailUiState.Memuat
            )
}
