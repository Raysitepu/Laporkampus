package id.ac.itera.laporkampus.di

import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.*
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

data class KonfigurasiAplikasi(val apiUrl: String = BASE_URL, val kunciGemini: String = "", val modelGemini: String = MODEL_GEMINI_DEFAULT)

class SumberDayaLokal(factory: DriverFactory?) {
    val driver = factory?.createDriver()
    val db: LaporKampusDb? = driver?.let { LaporKampusDb(it) }
}

fun dataModule(konfigurasi: KonfigurasiAplikasi, factory: DriverFactory?): Module = module {
    single { konfigurasi }
    single<HttpClient> { buatClient() }
    single { LaporanApi(get(), konfigurasi.apiUrl) }
    single { SumberDayaLokal(factory) }
    single<Sumber<Laporan>> {
        get<SumberDayaLokal>().db?.let { SumberLaporanOffline(it, get()) } ?: SumberLaporanPalsu(reaktif = true)
    }
    single<PenyimpanDraf> {
        get<SumberDayaLokal>().db?.let { PenyimpanDrafSql(it) } ?: object : PenyimpanDraf {
            private var isi: DrafLaporan? = null
            override suspend fun ambil() = isi
            override suspend fun simpan(draf: DrafLaporan) { isi = draf }
            override suspend fun hapus() { isi = null }
        }
    }
    single<AsistenLaporan> {
        if (konfigurasi.kunciGemini.isBlank()) AsistenPalsu()
        else AsistenGemini(get(), konfigurasi.kunciGemini, konfigurasi.modelGemini)
    }
}

val uiModule: Module = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { FormLaporanViewModel(get(), get()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
    viewModel { AsistenViewModel(get()) }
}
