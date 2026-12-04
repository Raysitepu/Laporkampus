package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun FormLaporanUiState.keLaporan() =
    Laporan(
        0,
        judul,
        lokasi,
        null
    )

class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> =
        SumberLaporanPalsu(reaktif = true)
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(FormLaporanUiState())

    val uiState = _uiState.asStateFlow()

    fun ubahJudul(judul: String) {

        _uiState.update {
            if (it.sedangMengirim) it
            else it.copy(judul = judul.take(40))
        }
    }

    fun ubahLokasi(lokasi: String) {

        _uiState.update {
            if (it.sedangMengirim) it
            else it.copy(lokasi = lokasi)
        }
    }

    fun ubahPrioritas(prioritas: Int) {

        _uiState.update {
            if (it.sedangMengirim) it
            else it.copy(prioritas = prioritas)
        }
    }

    fun kirim() {

        val s = _uiState.value

        if (!s.bisaKirim) return

        _uiState.value = s.copy(
            sedangMengirim = true,
            pesan = null
        )

        viewModelScope.launch {

            _uiState.value = try {

                sumber.kirim(
                    s.keLaporan()
                )

                FormLaporanUiState(
                    pesan = "Laporan terkirim"
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                s.copy(
                    sedangMengirim = false,
                    pesan = pesanUntuk(e)
                )
            }
        }
    }
}