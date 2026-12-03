package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Contoh yang salah
@Composable
private fun KolomTeksSalah(
    nilai: String,
    label: String
) {
    var nilaiLokal by remember {
        mutableStateOf(nilai)
    }

    TextField(
        value = nilaiLokal,
        onValueChange = {
            nilaiLokal = it
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth()
    )
}

// Percobaan kesalahan dan perbaikan
@Composable
fun PercobaanHoisting() {

    var judul by remember {
        mutableStateOf("")
    }

    var sudahDiperbaiki by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Percobaan State Hoisting",
            style = MaterialTheme.typography.titleLarge
        )

        if (sudahDiperbaiki) {

            KolomTeks(
                nilai = judul,
                onNilaiChange = {
                    judul = it
                },
                label = "Judul"
            )

        } else {
            KolomTeksSalah(
                nilai = judul,
                label = "Judul"
            )
        }

        Text("State parent: $judul")

        Text("Jumlah karakter: ${judul.length}")

        Button(
            onClick = {
                judul = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kosongkan")
        }

        Button(
            onClick = {
                judul = ""
                sudahDiperbaiki = !sudahDiperbaiki
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (sudahDiperbaiki) {
                    "Ulangi Kesalahan"
                } else {
                    "Perbaiki"
                }
            )
        }
    }
}