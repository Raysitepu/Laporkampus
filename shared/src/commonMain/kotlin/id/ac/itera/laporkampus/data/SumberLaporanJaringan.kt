package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.flow

class SumberLaporanJaringan(
    private val api: LaporanApi
) : Sumber<Laporan> {

    override suspend fun semua() =
        api.semua().map {
            it.keLaporan()
        }

    override suspend fun ambil(id: Int) =
        api.ambil(id).keLaporan()

    override fun pantau(id: Int) = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(baru: Laporan) =
        api.kirim(
            LaporanBaruDto(
                baru.judul,
                baru.lokasi
            )
        ).keLaporan()
}