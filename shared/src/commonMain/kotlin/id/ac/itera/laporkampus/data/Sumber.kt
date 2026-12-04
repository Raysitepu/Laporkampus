package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow

interface Sumber<T> {

    suspend fun semua(): List<T>

    suspend fun ambil(id: Int): T

    fun pantau(id: Int): Flow<T>

    suspend fun kirim(baru: T): T
}

fun contohLaporan(id: Int) = Laporan(
    id,
    "Proyektor mati",
    "GKU 1 R201",
    null
)