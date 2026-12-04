package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan

@Composable
fun LayarDaftar(
    daftar: List<Laporan>,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {

    Scaffold(
        floatingActionButton = {

            FloatingActionButton(
                onClick = bukaForm
            ) {
                Text("+")
            }
        }
    ) { padding ->

        Box(
            Modifier.padding(padding)
        ) {

            DaftarLaporan(
                daftar = daftar,
                onPilih = {
                    bukaDetail(it.id)
                }
            )
        }
    }
}

@Composable
fun DaftarLaporan(
    daftar: List<Laporan>,
    onPilih: (Laporan) -> Unit
) {

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        items(
            daftar,
            key = { it.id }
        ) { laporan ->

            KartuLaporan(
                laporan = laporan,
                onKlik = {
                    onPilih(laporan)
                }
            )
        }
    }
}

// Pemanggilan Pertemuan 5
@Composable
fun LayarDaftar(
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {

    val daftar by PenyimpananLaporan
        .daftar.collectAsState()

    LayarDaftar(
        daftar,
        bukaDetail,
        bukaForm
    )
}

// Percobaan Pertemuan 3
@Composable
fun LayarDaftar(
    arrangement: Arrangement.Vertical =
        Arrangement.spacedBy(8.dp)
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp),

        verticalArrangement = arrangement
    ) {

        Text("Proyektor mati")
        Text("AC rusak")
        Text("Lampu kelas mati")
    }
}