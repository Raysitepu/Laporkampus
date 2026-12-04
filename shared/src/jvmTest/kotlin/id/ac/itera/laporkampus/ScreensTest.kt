@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package id.ac.itera.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.ui.*
import id.ac.itera.laporkampus.data.contohLaporan
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.PenyimpanDraf
import id.ac.itera.laporkampus.model.Laporan
import org.koin.dsl.module
import kotlin.test.*
import java.io.File
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain

private fun ComposeUiTest.screenshot(name: String) {
    val image = onRoot().captureToImage()
    val pixels = IntArray(image.width * image.height)
    image.readPixels(pixels)
    val output = File(System.getProperty("projectRoot"), "shared/build/reports/screenshots/$name.png")
    output.parentFile.mkdirs()
    val bitmap = BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_ARGB)
    bitmap.setRGB(0, 0, image.width, image.height, pixels, 0, image.width)
    ImageIO.write(bitmap, "png", output)
}

class ScreensTest {
    // Offscreen pointer events run on the test thread rather than the Swing EDT.
    @BeforeTest fun setupMain() { Dispatchers.setMain(Dispatchers.Unconfined) }
    @AfterTest fun resetMain() { Dispatchers.resetMain() }

    @Test fun applicationConnectsFormListDetailAssistantAndProfile() = runComposeUiTest {
        val source = SumberUji()
        setContent { App(modulTambahan = listOf(module {
            single<Sumber<Laporan>> { source }
            single<PenyimpanDraf> { DrafUji() }
            single<AsistenLaporan> { AsistenPalsu(0) }
        })) }
        onNodeWithText("+").performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithTag("form-title").performTextInput("AC mati")
        onNodeWithTag("form-location").performScrollTo().performTextInput("GKU 1")
        onNodeWithTag("form-submit").performScrollTo().performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithText("AC mati").assertIsDisplayed().performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithText("Kembali").assertIsDisplayed().performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithText("Profil").performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithText("LaporKampus").assertIsDisplayed()
        onNodeWithText("Asisten").performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithTag("ai-input").performTextInput("Sampah di GKU 2")
        onNodeWithTag("ai-submit").performScrollTo().performClick()
        onNodeWithTag("ai-use").performScrollTo().performClick()
        mainClock.advanceTimeBy(1000); waitForIdle()
        onNodeWithTag("form-location").performScrollTo().assertTextContains("GKU 2")
        runOnIdle { assertEquals(1, source.jumlahKirim) }
        mainClock.advanceTimeBy(1000); waitForIdle()

    }

    @Test fun reusableActionsUpdateTheirVisibleResult() = runComposeUiTest {
        setContent { MaterialTheme { Surface { TombolAksi() } } }
        onNodeWithText("Kirim").performClick(); onNodeWithText("Laporan dikirim").assertIsDisplayed()
        onNodeWithText("Batal").performClick(); onNodeWithText("Laporan dibatalkan").assertIsDisplayed()
        onNodeWithText("Detail").performClick(); onNodeWithText("Detail laporan").assertIsDisplayed()
    }

    @Test fun lazyListOmitsCompletedReportsAndShowsNewestActiveReport() = runComposeUiTest {
        setContent { MaterialTheme { Surface { LayarUtama() } } }
        onNodeWithText("Laporan 199").assertIsDisplayed()
        onNodeWithText("Laporan 198").assertDoesNotExist()
    }

    @Test fun hoistedFormClearActionResetsAllFields() = runComposeUiTest {
        setContent { MaterialTheme { Surface { FormLaporanHoisting() } } }
        onNodeWithText("Judul").performTextInput("AC mati")
        onNodeWithText("Lokasi").performTextInput("Lab")
        onNodeWithText("Deskripsi").performTextInput("Ruang gelap")
        onNodeWithText("Kosongkan").performClick()
        onNodeWithText("AC mati").assertDoesNotExist()
        onNodeWithText("Lab").assertDoesNotExist()
        onNodeWithText("Ruang gelap").assertDoesNotExist()
    }

    @Test fun retainedNetworkingExerciseParsesJsonAndExposesMissingIdAction() = runComposeUiTest {
        var missingIdOpened = false
        setContent { MaterialTheme { Surface { PercobaanLiveCodingP6({ missingIdOpened = true }, false) } } }
        mainClock.advanceTimeBy(1500); waitForIdle()
        onNodeWithText("HTTP dan Kode Status").assertIsDisplayed()
        onNodeWithText("ID: 7").performScrollTo().assertIsDisplayed()
        onNodeWithText("Masukkan pesan").performScrollTo().performTextInput("Periksa laporan")
        onNodeWithText("Uji ID Tidak Ditemukan").performScrollTo().performClick()
        runOnIdle { assertTrue(missingIdOpened) }
    }
    @Test fun formRequiresValidFieldsAndSubmitsOneReport() = runComposeUiTest {
        val source = SumberUji(); val vm = FormLaporanViewModel(source)
        setContent { MaterialTheme { Surface { FormLaporanScreen(vm = vm) } } }
        onNodeWithTag("form-submit").performScrollTo().assertIsNotEnabled()
        onNodeWithTag("form-title").performScrollTo().performTextInput("AC mati")
        onNodeWithTag("form-location").performScrollTo().performTextInput("GKU 1")
        onNodeWithTag("form-submit").performScrollTo().assertIsEnabled()
        screenshot("form-valid")
        onNodeWithTag("form-submit").performClick()
        waitUntil(timeoutMillis = 5_000) { source.jumlahKirim == 1 }
        runOnIdle { assertEquals("AC mati", source.daftar.value.single().judul) }
    }
    @Test fun listDisplaysCachedReportAndOpensItsId() = runComposeUiTest {
        var selected: Int? = null
        val source = SumberUji().apply { daftar.value = listOf(contohLaporan(7)); gagal = true }
        val vm = DaftarViewModel(source)
        setContent { MaterialTheme { Surface { DaftarScreen(vm, { selected = it }, {}) } } }
        onNodeWithText("Proyektor mati").assertIsDisplayed().performClick()
        onNodeWithText("Coba lagi").assertIsDisplayed()
        screenshot("offline-list")
        runOnIdle { assertEquals(7, selected) }
    }
    @Test fun assistantSuggestionsCanBeDiscardedWithoutSaving() = runComposeUiTest {
        var used = false
        val vm = AsistenViewModel(AsistenPalsu(0))
        setContent { MaterialTheme { Surface { AsistenScreen(vm, true) { used = true } } } }
        onNodeWithTag("ai-input").performTextInput("AC rusak di GKU 1")
        onNodeWithTag("ai-submit").performScrollTo().performClick()
        onNodeWithTag("ai-card").performScrollTo().assertIsDisplayed()
        screenshot("assistant-demo")
        onNodeWithTag("ai-dismiss").performScrollTo().performClick()
        onNodeWithTag("ai-card").assertDoesNotExist()
        runOnIdle { assertFalse(used); assertEquals("AC rusak di GKU 1", vm.catatan.value) }
    }
    @Test fun useSuggestionOnlyInvokesPrefillCallback() = runComposeUiTest {
        var suggestion: SaranLaporan? = null
        val vm = AsistenViewModel(AsistenPalsu(0))
        setContent { MaterialTheme { Surface { AsistenScreen(vm, true) { suggestion = it } } } }
        onNodeWithTag("ai-input").performTextInput("AC rusak di GKU 1")
        onNodeWithTag("ai-submit").performScrollTo().performClick()
        onNodeWithTag("ai-use").performScrollTo().performClick()
        runOnIdle { assertEquals("GKU 1", suggestion?.gedung) }
    }
    @Test fun emptyOfflineStateStillAllowsOpeningForm() = runComposeUiTest {
        var opened = false
        val vm = DaftarViewModel(SumberUji().apply { gagal = true })
        setContent { MaterialTheme { Surface { DaftarScreen(vm, {}, { opened = true }) } } }
        onNodeWithText("Buat laporan offline").assertIsDisplayed().performClick()
        runOnIdle { assertTrue(opened) }
    }

}
