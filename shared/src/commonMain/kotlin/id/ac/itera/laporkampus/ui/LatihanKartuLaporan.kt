package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LatihanKartuLaporan() {

    var pesan by remember {
        mutableStateOf("Belum ada kartu yang diklik")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(pesan)

        // Cara 1: Parameter default
        KartuLaporan(contoh[0])

        // Cara 2: Tampilan ringkas
        KartuLaporan(
            laporan = contoh[1],
            ringkas = true
        )

        // Cara 3: Menggunakan lambda onKlik
        KartuLaporan(
            laporan = contoh[2],
            ringkas = false
        ) {
            pesan = "Kartu ${contoh[2].judul} diklik"
        }
    }
}