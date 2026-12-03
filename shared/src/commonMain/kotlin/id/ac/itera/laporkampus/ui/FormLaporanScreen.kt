
package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

@Composable
fun FormLaporanScreen(
    selesai: () -> Unit = {},
    vm: FormLaporanViewModel = viewModel {
        FormLaporanViewModel()
    }
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.pesan) {
        if (state.pesan != null) {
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

        Text("Prioritas: ${state.prioritas}")

        Slider(
            value = state.prioritas.toFloat(),
            onValueChange = {
                vm.ubahPrioritas(it.roundToInt())
            },
            valueRange = 1f..5f,
            steps = 3
        )

        Button(
            onClick = vm::kirim,
            enabled = state.bisaKirim,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.sedangMengirim) {
                Text("Sedang mengirim...")
            } else {
                Text("Kirim Laporan")
            }
        }

        state.pesan?.let {
            Text(it)
        }
    }
}
