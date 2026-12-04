package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class SumberLaporanPalsu(
    private val reaktif: Boolean = false
) : SumberTerpantau {
    override fun pantauSemua() = PenyimpananLaporan.daftar
    override suspend fun segarkan() { delay(500) }
    override suspend fun ubahStatus(id: Int, status: StatusLaporan) = PenyimpananLaporan.ubahStatus(id, status)


    override suspend fun semua(): List<Laporan> {
        delay(500)

        return PenyimpananLaporan.ambilSemua()
    }

    override suspend fun ambil(id: Int): Laporan {

        if (!reaktif) {
            delay(1000)
            return contohLaporan(id)
        }

        return PenyimpananLaporan
            .ambilSemua()
            .first { it.id == id }
    }

    override fun pantau(id: Int): Flow<Laporan> {

        if (reaktif) {
            return PenyimpananLaporan.daftar.map { semua ->
                semua.first { it.id == id }
            }
        }

        // Percobaan Flow Pertemuan 2
        return flow {

            val laporan = contohLaporan(id)

            emit(
                laporan.copy(
                    status = StatusLaporan.Baru
                )
            )

            delay(1500)

            emit(
                laporan.copy(
                    status = StatusLaporan.Diproses(
                        "Pak Joko"
                    )
                )
            )

            delay(2000)

            emit(
                laporan.copy(
                    status = StatusLaporan.Selesai(
                        "Lampu proyektor diganti"
                    )
                )
            )
        }
    }

    override suspend fun kirim(baru: Laporan): Laporan {

        delay(500)

        val idBaru = (
                PenyimpananLaporan
                    .ambilSemua()
                    .maxOfOrNull { it.id } ?: 0
                ) + 1

        val tersimpan = baru.copy(
            id = idBaru
        )

        PenyimpananLaporan.tambah(tersimpan)

        return tersimpan
    }
}