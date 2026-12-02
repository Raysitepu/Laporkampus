package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LayarPerbandingan() {

    var gunakanLazy by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Perbandingan 200 Laporan",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                gunakanLazy = false
            }) {
                Text("Column")
            }

            Button(onClick = {
                gunakanLazy = true
            }) {
                Text("LazyColumn")
            }
        }

        Text(
            if (gunakanLazy) {
                "Menggunakan LazyColumn"
            } else {
                "Menggunakan Column + forEach"
            }
        )

        Text("Jumlah laporan: ${contoh.size}")

        if (gunakanLazy) {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(contoh, key = { it.id }) { laporan ->
                    KartuLaporan(
                        laporan = laporan,
                        ringkas = true
                    )
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                contoh.forEach { laporan ->
                    KartuLaporan(
                        laporan = laporan,
                        ringkas = true
                    )
                }
            }
        }
    }
}