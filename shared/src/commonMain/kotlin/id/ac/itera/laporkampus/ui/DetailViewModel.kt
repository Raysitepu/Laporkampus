package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.Laporan
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*

sealed class DetailUiState {

    data object Memuat : DetailUiState()

    data class Ada(
        val laporan: Laporan
    ) : DetailUiState()

    data object TidakDitemukan : DetailUiState()

    data class Gagal(
        val pesan: String
    ) : DetailUiState()
}

class DetailViewModel(
    id: Int,
    sumber: Sumber<Laporan> =
        SumberLaporanPalsu(reaktif = true)
) : ViewModel() {

    val uiState: StateFlow<DetailUiState> =
        sumber.pantau(id)

            .map<Laporan, DetailUiState> { laporan ->

                DetailUiState.Ada(laporan)

            }.catch { e ->

                if (e is CancellationException) {
                    throw e
                }

                if (
                    e is NoSuchElementException ||
                    (
                            e is ClientRequestException &&
                                    e.response.status.value == 404
                            )
                ) {

                    emit(
                        DetailUiState.TidakDitemukan
                    )

                } else {

                    emit(
                        DetailUiState.Gagal(
                            pesanUntuk(e)
                        )
                    )
                }

            }.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DetailUiState.Memuat
            )
}