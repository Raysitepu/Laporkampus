
package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object PenyimpananLaporan {

    private val _daftarLaporan = MutableStateFlow(
        listOf(
            Laporan(
                id = 7,
                judul = "Proyektor mati",
                lokasi = "GKU 1 R201",
                fotoUrl = null
            ),
            Laporan(
                id = 8,
                judul = "AC rusak",
                lokasi = "GKU 2 R102",
                fotoUrl = null
            ),
            Laporan(
                id = 9,
                judul = "Lampu kelas mati",
                lokasi = "GKU 1 R305",
                fotoUrl = null
            )
        )
    )

    val daftarLaporan: StateFlow<List<Laporan>> =
        _daftarLaporan.asStateFlow()

    val daftar: StateFlow<List<Laporan>> =
        daftarLaporan

    fun tambah(laporan: Laporan) {
        _daftarLaporan.update {
            it + laporan
        }
    }

    fun ambilSemua(): List<Laporan> {
        return _daftarLaporan.value
    }

    fun ubahStatus(id: Int, status: StatusLaporan) {
        _daftarLaporan.update { semua ->
            semua.map { laporan ->
                if (laporan.id == id) {
                    laporan.copy(status = status)
                } else {
                    laporan
                }
            }
        }
    }
}
