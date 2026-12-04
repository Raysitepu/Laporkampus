package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

fun FormLaporanUiState.keLaporan() = Laporan(0, judul.trim(), lokasi.trim(), null,
    kategori = kategori, urgensi = urgensi, foto = foto)

class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanPalsu(reaktif = true),
    private val draf: PenyimpanDraf? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState = _uiState.asStateFlow()
    private var diubah = false
    private var simpanJob: Job? = null
    private val pemuatan: Job = viewModelScope.launch {
        try {
            draf?.ambil()?.let { lama ->
                if (!diubah) _uiState.value = FormLaporanUiState(lama.judul.take(40), lama.lokasi,
                    lama.prioritas, kategori = lama.kategori, urgensi = lama.urgensi,
                    foto = lama.foto, drafTersimpan = true)
            }
        } catch (batal: CancellationException) { throw batal }
        catch (_: Exception) { _uiState.update { it.copy(pesan = "Draf belum bisa dibaca.") } }
    }

    private fun ubah(perubahan: (FormLaporanUiState) -> FormLaporanUiState) {
        if (_uiState.value.sedangMengirim) return
        diubah = true
        _uiState.update { perubahan(it).copy(pesan = null, drafTersimpan = false) }
        simpanJob?.cancel()
        if (draf != null) {
            val s = _uiState.value
            simpanJob = viewModelScope.launch {
                delay(500)
                try {
                    draf.simpan(DrafLaporan(s.judul, s.lokasi, s.prioritas, s.kategori, s.urgensi, s.foto))
                    _uiState.update { it.copy(drafTersimpan = true) }
                } catch (batal: CancellationException) { throw batal }
                catch (_: Exception) { _uiState.update { it.copy(pesan = "Draf belum berhasil disimpan.") } }
            }
        }
    }
    fun ubahJudul(teks: String) = ubah { it.copy(judul = teks.take(40)) }
    fun ubahLokasi(teks: String) = ubah { it.copy(lokasi = teks) }
    fun ubahPrioritas(nilai: Int) = ubah { it.copy(prioritas = nilai.coerceIn(1, 5)) }
    fun ubahKategori(nilai: String) { if (nilai in KATEGORI) ubah { it.copy(kategori = nilai) } }
    fun ubahUrgensi(nilai: String) { if (nilai in URGENSI) ubah { it.copy(urgensi = nilai) } }
    fun lampirkanFoto(foto: ByteArray?) {
        if (foto != null && foto.size > 5 * 1024 * 1024) { pesan("Foto maksimal 5 MB."); return }
        ubah { it.copy(foto = foto) }
    }
    fun pesan(teks: String) { _uiState.update { it.copy(pesan = teks) } }
    fun terapkanSaran(saran: SaranLaporan) {
        if (saran.valid()) ubah { it.copy(kategori = saran.kategori, lokasi = saran.gedung, urgensi = saran.urgensi) }
    }
    fun hapusDraf() {
        if (_uiState.value.sedangMengirim) return
        diubah = true; pemuatan.cancel()
        val sebelumnya = simpanJob
        simpanJob = null
        sebelumnya?.cancel()
        _uiState.value = FormLaporanUiState()
        viewModelScope.launch {
            try { sebelumnya?.join(); draf?.hapus() }
            catch (batal: CancellationException) { throw batal }
            catch (_: Exception) { pesan("Draf belum berhasil dihapus.") }
        }
    }
    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        _uiState.value = s.copy(sedangMengirim = true, pesan = null)
        viewModelScope.launch {
            try {
                simpanJob?.cancelAndJoin()
                val tersimpan = sumber.kirim(s.keLaporan())
                draf?.hapus()
                _uiState.value = FormLaporanUiState(pesan = if (tersimpan.menungguSinkron)
                    "Tersimpan offline. Akan dikirim saat sinkronisasi." else "Laporan terkirim")
            } catch (batal: CancellationException) { throw batal }
            catch (e: Exception) { _uiState.value = s.copy(sedangMengirim = false, pesan = pesanUntuk(e)) }
        }
    }
}
