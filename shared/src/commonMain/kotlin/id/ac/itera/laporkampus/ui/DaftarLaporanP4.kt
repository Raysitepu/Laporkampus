package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.data.PenyimpananLaporan

@Composable
fun DaftarLaporanP4() {

    val daftar by PenyimpananLaporan
        .daftarLaporan.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Daftar Laporan",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(16.dp))

        if (daftar.isEmpty()) {
            Text("Belum ada laporan")
        } else {
            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                items(daftar, key = { it.id }) { laporan ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text("ID: ${laporan.id}")
                            Text("Judul: ${laporan.judul}")
                            Text("Lokasi: ${laporan.lokasi}")
                        }
                    }
                }
            }
        }
    }
}