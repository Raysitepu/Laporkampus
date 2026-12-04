package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.ai.SaranLaporan

@Composable
fun AsistenScreen(vm: AsistenViewModel, modeDemo: Boolean, pakai: (SaranLaporan) -> Unit) {
    val state by vm.ui.collectAsState()
    val catatan by vm.catatan.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Asisten LaporKampus", style = MaterialTheme.typography.headlineSmall)
        if (modeDemo) Text("Mode demo: saran simulasi, tanpa panggilan Gemini.")
        Text("Deskripsikan masalah tanpa NIM, nomor telepon, atau data pribadi. Pada mode Gemini, deskripsi dikirim ke layanan Google.")
        OutlinedTextField(catatan, vm::ubahCatatan, label = { Text("Deskripsi masalah") },
            enabled = state != AsistenUiState.Memuat, modifier = Modifier.fillMaxWidth().testTag("ai-input"))
        Button(vm::minta, enabled = catatan.isNotBlank() && state != AsistenUiState.Memuat,
            modifier = Modifier.testTag("ai-submit")) { Text("Minta saran") }
        when (val s = state) {
            AsistenUiState.Kosong -> Unit
            AsistenUiState.Memuat -> CircularProgressIndicator()
            is AsistenUiState.Gagal -> { Text(s.pesan); TextButton(vm::minta) { Text("Coba lagi") } }
            is AsistenUiState.Saran -> Card(Modifier.fillMaxWidth().testTag("ai-card")) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Saran AI - periksa dan ubah sebelum mengirim")
                    Text("Kategori: ${s.isi.kategori}"); Text("Gedung: ${s.isi.gedung}"); Text("Urgensi: ${s.isi.urgensi}")
                    Text(s.isi.alasan)
                    Button({ pakai(s.isi) }, modifier = Modifier.testTag("ai-use")) { Text("Pakai di form") }
                    TextButton(vm::abaikan, modifier = Modifier.testTag("ai-dismiss")) { Text("Abaikan") }
                }
            }
        }
    }
}
