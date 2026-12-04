@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.model.*
import id.ac.itera.laporkampus.ui.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*

class SumberUji : SumberTerpantau {
    val daftar = MutableStateFlow<List<Laporan>>(emptyList())
    var gagal = false
    var gagalKirim = false
    var jeda = 0L
    var jumlahKirim = 0
    override fun pantauSemua(): Flow<List<Laporan>> = daftar
    override suspend fun segarkan() { delay(jeda); if (gagal) error("offline") }
    override suspend fun semua() = daftar.value
    override suspend fun ambil(id: Int) = daftar.value.first { it.id == id }
    override fun pantau(id: Int) = daftar.map { it.first { laporan -> laporan.id == id } }
    override suspend fun kirim(baru: Laporan): Laporan {
        jumlahKirim++; delay(jeda)
        if (gagalKirim) error("offline")
        val tersimpan = baru.copy(id = daftar.value.size + 1)
        daftar.value += tersimpan
        return tersimpan
    }
    override suspend fun ubahStatus(id: Int, status: StatusLaporan) {
        daftar.value = daftar.value.map { if (it.id == id) it.copy(status = status) else it }
    }
}

class DrafUji(var isi: DrafLaporan? = null) : PenyimpanDraf {
    var jumlahSimpan = 0
    override suspend fun ambil() = isi
    override suspend fun simpan(draf: DrafLaporan) { isi = draf; jumlahSimpan++ }
    override suspend fun hapus() { isi = null }
}

open class CoroutineRules {
    protected val dispatcher = StandardTestDispatcher()
    @BeforeTest fun setupMain() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun resetMain() { Dispatchers.resetMain() }
}

class FormStateTest {
    @Test fun emptyFormCannotSubmit() = assertFalse(FormLaporanUiState().bisaKirim)
    @Test fun whitespaceTitleCannotSubmit() = assertFalse(FormLaporanUiState("   ", "GKU 1").bisaKirim)
    @Test fun shortTitleCannotSubmit() = assertFalse(FormLaporanUiState("AC", "GKU 1").bisaKirim)
    @Test fun emptyLocationCannotSubmit() = assertFalse(FormLaporanUiState("AC mati", " ").bisaKirim)
    @Test fun validFormCanSubmit() = assertTrue(FormLaporanUiState("AC mati", "GKU 1").bisaKirim)
    @Test fun fortyCharactersAreAccepted() = assertTrue(FormLaporanUiState("A".repeat(40), "GKU 1").bisaKirim)
    @Test fun fortyOneCharactersAreRejected() = assertFalse(FormLaporanUiState("A".repeat(41), "GKU 1").bisaKirim)
    @Test fun loadingPreventsDuplicateSubmission() = assertFalse(FormLaporanUiState("AC mati", "GKU 1", sedangMengirim = true).bisaKirim)
    @Test fun invalidCategoryCannotSubmit() = assertFalse(FormLaporanUiState("AC mati", "GKU 1", kategori = "Invalid").bisaKirim)
    @Test fun invalidUrgencyCannotSubmit() = assertFalse(FormLaporanUiState("AC mati", "GKU 1", urgensi = "Invalid").bisaKirim)
    @Test fun errorsExplainTitleLimits() {
        assertNotNull(FormLaporanUiState().galatJudul)
        assertNotNull(FormLaporanUiState(judul = "A".repeat(41)).galatJudul)
        assertNull(FormLaporanUiState(judul = "AC mati").galatJudul)
    }
    @Test fun mappingTrimsTextAndRetainsPhotoAndSelections() {
        val bytes = byteArrayOf(1, 2)
        val laporan = FormLaporanUiState(" AC mati ", " GKU 1 ", kategori = "Keamanan", urgensi = "Tinggi", foto = bytes).keLaporan()
        assertEquals("AC mati", laporan.judul); assertEquals("GKU 1", laporan.lokasi)
        assertEquals("Keamanan", laporan.kategori); assertEquals("Tinggi", laporan.urgensi)
        assertContentEquals(bytes, laporan.foto)
    }
}

class FormViewModelTest : CoroutineRules() {
    private fun valid(vm: FormLaporanViewModel) { vm.ubahJudul("AC mati"); vm.ubahLokasi("GKU 1") }
    @Test fun titleIsTruncatedAtFortyCharacters() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji()); vm.ubahJudul("x".repeat(100))
        assertEquals(40, vm.uiState.value.judul.length)
    }
    @Test fun invalidSubmissionNeverCallsSource() = runTest(dispatcher) {
        val sumber = SumberUji(); val vm = FormLaporanViewModel(sumber); vm.kirim(); advanceUntilIdle()
        assertEquals(0, sumber.jumlahKirim)
    }
    @Test fun validSubmissionUpdatesListAndClearsDraft() = runTest(dispatcher) {
        val sumber = SumberUji(); val draf = DrafUji(); val vm = FormLaporanViewModel(sumber, draf)
        valid(vm); vm.kirim(); advanceUntilIdle()
        assertEquals(1, sumber.daftar.value.size); assertNull(draf.isi)
        assertEquals("Laporan terkirim", vm.uiState.value.pesan)
    }
    @Test fun loadingLocksEditsAndDuplicateSends() = runTest(dispatcher) {
        val sumber = SumberUji().apply { jeda = 100 }; val vm = FormLaporanViewModel(sumber)
        valid(vm); vm.kirim(); vm.ubahJudul("Modified"); vm.kirim(); runCurrent()
        assertTrue(vm.uiState.value.sedangMengirim); assertEquals("AC mati", vm.uiState.value.judul)
        advanceUntilIdle(); assertEquals(1, sumber.jumlahKirim)
    }
    @Test fun failedSendRetainsInputAndAllowsRetry() = runTest(dispatcher) {
        val sumber = SumberUji().apply { gagalKirim = true }; val vm = FormLaporanViewModel(sumber)
        valid(vm); vm.kirim(); advanceUntilIdle()
        assertEquals("AC mati", vm.uiState.value.judul); assertFalse(vm.uiState.value.sedangMengirim)
        assertNotNull(vm.uiState.value.pesan)
        sumber.gagalKirim = false; vm.kirim(); advanceUntilIdle(); assertEquals(1, sumber.daftar.value.size)
    }
    @Test fun draftIsRestoredWhenFormOpens() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji(), DrafUji(DrafLaporan("Lampu mati", "Lab", 4, "Keamanan", "Tinggi")))
        advanceUntilIdle(); assertEquals("Lampu mati", vm.uiState.value.judul)
        assertEquals("Lab", vm.uiState.value.lokasi); assertTrue(vm.uiState.value.drafTersimpan)
    }
    @Test fun restoredDraftNeverOverwritesNewInput() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji(), DrafUji(DrafLaporan("Old title", "Lab")))
        vm.ubahJudul("New title"); advanceUntilIdle(); assertEquals("New title", vm.uiState.value.judul)
    }
    @Test fun draftWritesAreDebounced() = runTest(dispatcher) {
        val draf = DrafUji(); val vm = FormLaporanViewModel(SumberUji(), draf); runCurrent()
        vm.ubahJudul("A"); advanceTimeBy(100); vm.ubahJudul("AC mati"); advanceTimeBy(499); runCurrent()
        assertEquals(0, draf.jumlahSimpan)
        advanceTimeBy(1); runCurrent(); assertEquals(1, draf.jumlahSimpan)
        assertEquals("AC mati", draf.isi?.judul)
    }
    @Test fun deletingDraftCancelsPendingAutosave() = runTest(dispatcher) {
        val draf = DrafUji(); val vm = FormLaporanViewModel(SumberUji(), draf)
        valid(vm); vm.hapusDraf(); advanceUntilIdle(); assertNull(draf.isi); assertEquals("", vm.uiState.value.judul)
    }
    @Test fun aiSuggestionOnlyPrefillsForm() = runTest(dispatcher) {
        val sumber = SumberUji(); val vm = FormLaporanViewModel(sumber)
        vm.terapkanSaran(SaranLaporan("Kebersihan", "GKU 2", "Rendah")); advanceUntilIdle()
        assertEquals("GKU 2", vm.uiState.value.lokasi); assertEquals("Kebersihan", vm.uiState.value.kategori)
        assertEquals(0, sumber.jumlahKirim); assertEquals("", vm.uiState.value.judul)
    }
    @Test fun invalidSuggestionDoesNotChangeForm() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji()); vm.terapkanSaran(SaranLaporan("Invalid", "X", "X"))
        assertEquals("Fasilitas", vm.uiState.value.kategori)
    }
    @Test fun photoCanBeAttachedAndRemoved() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji()); vm.lampirkanFoto(byteArrayOf(1)); assertNotNull(vm.uiState.value.foto)
        vm.lampirkanFoto(null); assertNull(vm.uiState.value.foto)
    }
    @Test fun oversizedPhotoIsRejectedWithoutBlockingManualForm() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji()); valid(vm); vm.lampirkanFoto(ByteArray(5 * 1024 * 1024 + 1))
        assertNull(vm.uiState.value.foto); assertNotNull(vm.uiState.value.pesan); assertTrue(vm.uiState.value.bisaKirim)
    }
    @Test fun priorityAndSelectionsAreValidated() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(SumberUji()); vm.ubahPrioritas(99); assertEquals(5, vm.uiState.value.prioritas)
        vm.ubahPrioritas(-1); assertEquals(1, vm.uiState.value.prioritas)
        vm.ubahKategori("Invalid"); vm.ubahUrgensi("Invalid")
        assertEquals("Fasilitas", vm.uiState.value.kategori); assertEquals("Sedang", vm.uiState.value.urgensi)
        vm.ubahUrgensi("Tinggi"); assertEquals("Tinggi", vm.uiState.value.urgensi)
    }
}

class AsistenRulesTest : CoroutineRules() {
    @Test fun assistantStartsEmpty() { assertEquals(AsistenUiState.Kosong, AsistenViewModel(AsistenPalsu()).ui.value) }
    @Test fun blankInputMakesNoRequest() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenPalsu()); vm.minta(); advanceUntilIdle(); assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }
    @Test fun loadingThenStructuredSuggestion() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenPalsu(100)); vm.ubahCatatan("AC rusak di GKU 1"); vm.minta()
        assertEquals(AsistenUiState.Memuat, vm.ui.value); vm.ubahCatatan("Ignored"); vm.minta()
        assertEquals("AC rusak di GKU 1", vm.catatan.value)
        advanceUntilIdle(); assertEquals("Fasilitas", assertIs<AsistenUiState.Saran>(vm.ui.value).isi.kategori)
    }
    @Test fun discardRetainsUserInput() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenPalsu()); vm.ubahCatatan("AC rusak"); vm.minta(); advanceUntilIdle(); vm.abaikan()
        assertEquals(AsistenUiState.Kosong, vm.ui.value); assertEquals("AC rusak", vm.catatan.value)
    }
    @Test fun failedAssistantShowsActionableError() = runTest(dispatcher) {
        val vm = AsistenViewModel(object : AsistenLaporan { override suspend fun sarankan(isi: String) = Result.failure<SaranLaporan>(Exception("Quota exhausted")) })
        vm.ubahCatatan("AC rusak"); vm.minta(); advanceUntilIdle()
        assertEquals("Quota exhausted", assertIs<AsistenUiState.Gagal>(vm.ui.value).pesan)
    }
    @Test fun unexpectedFailureDoesNotCrashUi() = runTest(dispatcher) {
        val vm = AsistenViewModel(object : AsistenLaporan { override suspend fun sarankan(isi: String): Result<SaranLaporan> = error("private server detail") })
        vm.ubahCatatan("AC rusak"); vm.minta(); advanceUntilIdle(); assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }
    @Test fun invalidResponseIsRejected() = runTest(dispatcher) {
        val vm = AsistenViewModel(object : AsistenLaporan { override suspend fun sarankan(isi: String) = Result.success(SaranLaporan("Unknown", "Unknown", "Unknown")) })
        vm.ubahCatatan("AC rusak"); vm.minta(); advanceUntilIdle(); assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }
    @Test fun inputLengthIsBounded() { val vm = AsistenViewModel(AsistenPalsu()); vm.ubahCatatan("x".repeat(3000)); assertEquals(2000, vm.catatan.value.length) }
}

class DaftarRulesTest : CoroutineRules() {
    @Test fun loadingResolvesToList() = runTest(dispatcher) {
        val sumber = SumberUji().apply { jeda = 100; daftar.value = listOf(contohLaporan(1)) }
        val vm = DaftarViewModel(sumber); assertEquals(DaftarUiState.Memuat, vm.uiState.value)
        advanceUntilIdle(); assertEquals(1, assertIs<DaftarUiState.Berhasil>(vm.uiState.value).laporan.size)
    }
    @Test fun failureWithoutCacheCanBeRetried() = runTest(dispatcher) {
        val sumber = SumberUji().apply { gagal = true }; val vm = DaftarViewModel(sumber); advanceUntilIdle()
        assertIs<DaftarUiState.Gagal>(vm.uiState.value)
        sumber.gagal = false; vm.muat(); advanceUntilIdle(); assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
    }
    @Test fun failureKeepsCachedReportsVisible() = runTest(dispatcher) {
        val sumber = SumberUji().apply { gagal = true; daftar.value = listOf(contohLaporan(1)) }
        val vm = DaftarViewModel(sumber); advanceUntilIdle(); val state = assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
        assertEquals(1, state.laporan.size); assertNotNull(state.pesanOffline)
    }
    @Test fun databaseChangesUpdateVisibleList() = runTest(dispatcher) {
        val sumber = SumberUji(); val vm = DaftarViewModel(sumber); advanceUntilIdle()
        sumber.kirim(contohLaporan(0)); runCurrent(); assertEquals(1, assertIs<DaftarUiState.Berhasil>(vm.uiState.value).laporan.size)
    }
}
