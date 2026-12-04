package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun DaftarScreen(
    vm: DaftarViewModel,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {

    val state by vm.uiState.collectAsState()

    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        when (val s = state) {

            DaftarUiState.Memuat ->
                CircularProgressIndicator()

            is DaftarUiState.Berhasil ->
                Column {
                    s.pesanOffline?.let { Text(it); TextButton(onClick = vm::muat) { Text("Coba lagi") } }
                    LayarDaftar(s.laporan, bukaDetail, bukaForm)
                }

            is DaftarUiState.Gagal -> Column {
                PesanGagal(s.pesan, vm::muat)
                OutlinedButton(onClick = bukaForm) { Text("Buat laporan offline") }
            }
        }
    }
}

@Composable
fun PesanGagal(
    pesan: String,
    onCobaLagi: () -> Unit
) {

    Column(
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(pesan)

        Button(onClick = onCobaLagi) {
            Text("Coba lagi")
        }
    }
}
