package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt
import id.ac.itera.laporkampus.platform.rememberAmbilFoto

@Composable
fun FormLaporanScreen(
    selesai: () -> Unit = {},
    vm: FormLaporanViewModel = viewModel {
        FormLaporanViewModel()
    }
) {
    val state by vm.uiState.collectAsState()
    val ambilFoto = rememberAmbilFoto(vm::lampirkanFoto, vm::pesan)

    LaunchedEffect(state.pesan) {
        if (state.pesan == "Laporan terkirim" || state.pesan?.startsWith("Tersimpan offline.") == true) {
            selesai()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Form Laporan",
            style = MaterialTheme.typography.headlineSmall
        )

        TextField(
            value = state.judul,
            onValueChange = vm::ubahJudul,
            label = { Text("Judul") },
            isError = state.galatJudul != null,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.sedangMengirim,
            supportingText = {
                state.galatJudul?.let {
                    Text(it)
                }
            }
        )

        Text("${state.judul.length} dari 40 karakter")

        KolomTeks(
            nilai = state.lokasi,
            onNilaiChange = vm::ubahLokasi,
            label = "Lokasi"
        )

        OutlinedButton(ambilFoto, enabled = !state.sedangMengirim) { Text("Ambil foto bukti") }
        state.foto?.let { foto ->
            Text("Foto terlampir: ${foto.size / 1024} KB")
            TextButton({ vm.lampirkanFoto(null) }) { Text("Hapus foto") }
        }
        if (state.drafTersimpan) Text("Draf tersimpan di perangkat")
        TextButton(vm::hapusDraf, enabled = !state.sedangMengirim) { Text("Hapus draf") }
        Text("Prioritas: ${state.prioritas}")

        Slider(
            value = state.prioritas.toFloat(),
            onValueChange = {
                vm.ubahPrioritas(it.roundToInt())
            },
            valueRange = 1f..5f,
            steps = 3,
            enabled = !state.sedangMengirim
        )

        Button(
            onClick = vm::kirim,
            enabled = state.bisaKirim,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (state.sedangMengirim)
                    "Sedang mengirim..."
                else
                    "Kirim Laporan"
            )
        }

        state.pesan?.let {
            Text(
                text = it,
                color = if (it == "Laporan terkirim") {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}