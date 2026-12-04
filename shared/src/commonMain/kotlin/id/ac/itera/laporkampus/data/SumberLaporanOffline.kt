package id.ac.itera.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.db.LaporanEntity
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface SumberTerpantau : Sumber<Laporan> {
    fun pantauSemua(): Flow<List<Laporan>>
    suspend fun segarkan()
    suspend fun ubahStatus(id: Int, status: StatusLaporan)
}

/** Database is the source of truth; failed uploads remain in a durable outbox. */
class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SumberTerpantau {
    private val q = db.laporanQueries
    private val sinkron = Mutex()

    override fun pantauSemua(): Flow<List<Laporan>> = q.semua().asFlow()
        .mapToList(dispatcher).map { rows -> rows.map { it.keDomain() } }

    override suspend fun semua(): List<Laporan> = withContext(dispatcher) {
        q.semua().executeAsList().map { it.keDomain() }
    }

    override suspend fun ambil(id: Int): Laporan = withContext(dispatcher) {
        q.byId(id.toLong()).executeAsOneOrNull()?.keDomain() ?: throw NoSuchElementException()
    }

    override fun pantau(id: Int): Flow<Laporan> = q.byId(id.toLong()).asFlow().map {
        withContext(dispatcher) { it.executeAsOneOrNull()?.keDomain() ?: throw NoSuchElementException() }
    }

    override suspend fun kirim(baru: Laporan): Laporan = sinkron.withLock {
        withContext(dispatcher) {
            val lokal = baru.copy(id = minOf(q.semua().executeAsList().minOfOrNull { it.id } ?: 0L, 0L).toInt() - 1, menungguSinkron = true, clientId = baru.clientId ?: (kotlin.random.Random.nextLong().toString(16) + kotlin.random.Random.nextLong().toString(16)))
            simpan(lokal)
            try {
                val hasil = api.kirim(lokal.keDto()).keLaporan()
                db.transaction { q.hapus(lokal.id.toLong()); simpan(hasil) }
                hasil
            } catch (batal: CancellationException) { throw batal }
            catch (_: Exception) { lokal }
        }
    }

    override suspend fun segarkan() = sinkron.withLock {
        withContext(dispatcher) {
            // An idempotency key prevents duplicate submissions after an interrupted response.
            q.antrean().executeAsList().map { it.keDomain() }.forEach { lokal ->
                val hasil = api.kirim(lokal.keDto()).keLaporan()
                db.transaction { q.hapus(lokal.id.toLong()); simpan(hasil) }
            }
            val terbaru = api.semua().map { it.keLaporan() }
            db.transaction {
                q.hapusTersinkron()
                terbaru.forEach { simpan(it) }
            }
        }
    }

    override suspend fun ubahStatus(id: Int, status: StatusLaporan) = withContext(dispatcher) {
        simpan(ambil(id).copy(status = status))
    }

    private fun simpan(laporan: Laporan) {
        val status = when (laporan.status) {
            StatusLaporan.Baru -> "Baru"
            is StatusLaporan.Diproses -> "Diproses"
            is StatusLaporan.Selesai -> "Selesai"
            is StatusLaporan.Ditolak -> "Ditolak"
        }
        val keterangan = when (val s = laporan.status) {
            StatusLaporan.Baru -> null
            is StatusLaporan.Diproses -> s.petugas
            is StatusLaporan.Selesai -> s.catatan
            is StatusLaporan.Ditolak -> s.alasan
        }
        q.simpan(laporan.id.toLong(), laporan.judul, laporan.lokasi, status, keterangan,
            laporan.kategori, laporan.urgensi, laporan.foto, if (laporan.menungguSinkron) 1L else 0L, laporan.clientId)
    }
}

private fun LaporanEntity.keDomain() = Laporan(
    id.toInt(), judul, lokasi, null,
    when (status) {
        "Diproses" -> StatusLaporan.Diproses(keterangan.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(keterangan.orEmpty())
        "Ditolak" -> StatusLaporan.Ditolak(keterangan.orEmpty())
        else -> StatusLaporan.Baru
    }, kategori, urgensi, foto, menunggu == 1L, client_id,
)
