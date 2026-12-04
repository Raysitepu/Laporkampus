package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.db.LaporKampusDb
import kotlinx.coroutines.*

data class DrafLaporan(val judul: String, val lokasi: String, val prioritas: Int = 3,
    val kategori: String = "Fasilitas", val urgensi: String = "Sedang", val foto: ByteArray? = null)

interface PenyimpanDraf {
    suspend fun ambil(): DrafLaporan?
    suspend fun simpan(draf: DrafLaporan)
    suspend fun hapus()
}

class PenyimpanDrafSql(private val db: LaporKampusDb,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : PenyimpanDraf {
    override suspend fun ambil(): DrafLaporan? = withContext(dispatcher) {
        db.drafQueries.ambil().executeAsOneOrNull()?.let {
            DrafLaporan(it.judul, it.lokasi, it.prioritas.toInt(), it.kategori, it.urgensi, it.foto)
        }
    }
    override suspend fun simpan(draf: DrafLaporan) = withContext(dispatcher) {
        db.drafQueries.simpan(draf.judul, draf.lokasi, draf.prioritas.toLong(), draf.kategori, draf.urgensi, draf.foto)
        Unit
    }
    override suspend fun hapus() = withContext(dispatcher) { db.drafQueries.hapus(); Unit }
}
