package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Percobaan variabel biasa
@Composable
fun FormLaporanVariabelBiasa() {
    var judul = ""

    Column {
        TextField(
            value = judul,
            onValueChange = {
                judul = it
                println(it)
            },
            label = { Text("Judul") }
        )

        Text("${judul.length} dari 40 karakter")
    }
}

@Composable
fun FormLaporan() {
    var judul by remember { mutableStateOf("") }

    Column {
        TextField(
            value = judul,
            onValueChange = {
                judul = it
                println(it)
            },
            label = { Text("Judul") }
        )

        Text("${judul.length} dari 40 karakter")
    }
}

@Composable
fun FormLaporanSaveable() {
    var judul by rememberSaveable {
        mutableStateOf("")
    }

    Column {
        TextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul") }
        )

        Text("${judul.length} dari 40 karakter")
    }
}

@Composable
fun FormLaporanHoisting() {
    var judul by rememberSaveable {
        mutableStateOf("")
    }

    var lokasi by rememberSaveable {
        mutableStateOf("")
    }

    var deskripsi by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KolomTeks(
            nilai = judul,
            onNilaiChange = { judul = it },
            label = "Judul"
        )

        Text("${judul.length} dari 40 karakter")

        KolomTeks(
            nilai = lokasi,
            onNilaiChange = { lokasi = it },
            label = "Lokasi"
        )

        KolomTeks(
            nilai = deskripsi,
            onNilaiChange = { deskripsi = it },
            label = "Deskripsi"
        )

        Button(
            onClick = {
                judul = ""
                lokasi = ""
                deskripsi = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kosongkan")
        }
    }
}