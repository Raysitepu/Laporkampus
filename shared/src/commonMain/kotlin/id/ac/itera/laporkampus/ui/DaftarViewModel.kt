package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DaftarViewModel(private val sumber: Sumber<Laporan>) : ViewModel() {
    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState = _uiState.asStateFlow()
    private var daftar = emptyList<Laporan>()
    private var pesan: String? = null
    private var selesai = false
    private var muatJob: Job? = null

    init {
        if (sumber is SumberTerpantau) viewModelScope.launch {
            sumber.pantauSemua().collect { daftar = it; tampilkan() }
        }
        muat()
    }

    private fun tampilkan() {
        _uiState.value = when {
            daftar.isNotEmpty() -> DaftarUiState.Berhasil(daftar, pesan)
            !selesai -> DaftarUiState.Memuat
            pesan != null -> DaftarUiState.Gagal(pesan!!)
            else -> DaftarUiState.Berhasil(daftar)
        }
    }

    fun muat() {
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            selesai = false; pesan = null; tampilkan()
            try {
                if (sumber is SumberTerpantau) sumber.segarkan()
                daftar = sumber.semua()
            } catch (batal: CancellationException) { throw batal }
            catch (e: Exception) { pesan = "Mode offline. " + pesanUntuk(e) }
            finally { selesai = true; tampilkan() }
        }
    }
}
