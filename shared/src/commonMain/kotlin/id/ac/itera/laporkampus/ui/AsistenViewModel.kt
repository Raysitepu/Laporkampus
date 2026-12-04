package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranLaporan) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}

class AsistenViewModel(private val asisten: AsistenLaporan) : ViewModel() {
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui = _ui.asStateFlow()
    private val _catatan = MutableStateFlow("")
    val catatan = _catatan.asStateFlow()
    fun ubahCatatan(teks: String) { if (_ui.value != AsistenUiState.Memuat) _catatan.value = teks.take(2000) }
    fun minta() {
        if (_ui.value == AsistenUiState.Memuat || _catatan.value.isBlank()) return
        _ui.value = AsistenUiState.Memuat
        viewModelScope.launch {
            try {
                _ui.value = asisten.sarankan(_catatan.value).fold(
                    onSuccess = { if (it.valid()) AsistenUiState.Saran(it) else AsistenUiState.Gagal("Saran tidak valid.") },
                    onFailure = { AsistenUiState.Gagal(it.message ?: "Saran belum tersedia. Coba lagi.") })
            } catch (batal: CancellationException) { throw batal }
            catch (_: Exception) { _ui.value = AsistenUiState.Gagal("Saran belum tersedia. Coba lagi.") }
        }
    }
    fun abaikan() { if (_ui.value != AsistenUiState.Memuat) _ui.value = AsistenUiState.Kosong }
}
