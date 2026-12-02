package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface Sumber<T> {
    suspend fun ambil(id: Int): T

    fun pantau(id: Int): Flow<T>
}

fun contohLaporan(id: Int) = Laporan(
    id,
    "Proyektor mati",
    "GKU 1 R201",
    null
)

class SumberLaporanPalsu : Sumber<Laporan> {

    override suspend fun ambil(id: Int): Laporan {
        delay(1000)

        return contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val laporan = contohLaporan(id)

        emit(
            laporan.copy(
                status = StatusLaporan.Baru
            )
        )

        delay(1500)

        emit(
            laporan.copy(
                status = StatusLaporan.Diproses("Pak Joko")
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