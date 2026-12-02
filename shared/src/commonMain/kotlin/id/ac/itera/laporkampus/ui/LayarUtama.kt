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

val contoh = List(200) { index ->
    Laporan(
        id = index + 1,
        judul = "Laporan ${index + 1}",
        lokasi = "Gedung ${(index % 5) + 1}",
        fotoUrl = null,
        status = when (index % 3) {
            0 -> StatusLaporan.Baru

            1 -> StatusLaporan.Diproses("Pak Joko")

            else -> StatusLaporan.Selesai(
                "Sudah diperbaiki"
            )
        }
    )
}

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