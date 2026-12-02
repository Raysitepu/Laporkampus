package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

val contoh = listOf(
    Laporan(
        1,
        "Proyektor mati",
        "GKU 1 R201",
        null,
        StatusLaporan.Baru
    ),
    Laporan(
        2,
        "AC rusak",
        "GKU 2 R102",
        null,
        StatusLaporan.Diproses("Pak Joko")
    ),
    Laporan(
        3,
        "Lampu kelas mati",
        "Gedung E",
        null,
        StatusLaporan.Selesai("Sudah diperbaiki")
    )
)

@Composable
fun LayarUtama() {

    val laporanAktif = contoh
        .filter { it.status !is StatusLaporan.Selesai }
        .sortedByDescending { it.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "LaporKampus",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(laporanAktif, key = { it.id }) { laporan ->
                KartuLaporan(laporan = laporan)
            }
        }
    }
}