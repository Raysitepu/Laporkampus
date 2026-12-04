package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DaftarViewModel(
    private val sumber: Sumber<Laporan>
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DaftarUiState>(
            DaftarUiState.Memuat
        )

    val uiState = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {

        viewModelScope.launch {

            _uiState.value = DaftarUiState.Memuat

            _uiState.value = try {

                DaftarUiState.Berhasil(
                    sumber.semua()
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                DaftarUiState.Gagal(
                    pesanUntuk(e)
                )
            }
        }
    }
}