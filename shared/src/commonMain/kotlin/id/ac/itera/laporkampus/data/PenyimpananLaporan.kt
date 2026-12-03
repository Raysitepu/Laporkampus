package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object PenyimpananLaporan {

    private val _daftarLaporan =
        MutableStateFlow<List<Laporan>>(emptyList())

    val daftarLaporan =
        _daftarLaporan.asStateFlow()

    fun tambah(laporan: Laporan) {
        _daftarLaporan.update {
            it + laporan
        }
    }

    fun ambilSemua(): List<Laporan> {
        return _daftarLaporan.value
    }
}