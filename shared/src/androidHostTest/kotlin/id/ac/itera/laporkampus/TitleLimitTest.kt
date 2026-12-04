package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.FormLaporanUiState
import org.junit.Assert.*
import org.junit.Test

class TitleLimitTest {
    @Test fun titleIsLimitedToFortyCharacters() {
        val vm = FormLaporanViewModel()
        vm.ubahJudul("x".repeat(80))
        assertEquals(40, vm.uiState.value.judul.length)
    }
    @Test fun shortTitleCannotBeSubmitted() {
        assertFalse(FormLaporanUiState("AC", "GKU 1").bisaKirim)
    }
}
