package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GayaState() {

    // Gaya 1: Menggunakan by
    var judul1 by remember { mutableStateOf("") }

    // Gaya 2: Menggunakan .value
    val judul2 = remember { mutableStateOf("") }

    // Gaya 3: Menggunakan destructuring
    val (judul3, setJudul3) = remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text("Gaya 1: Menggunakan by")

        TextField(
            value = judul1,
            onValueChange = { judul1 = it },
            label = { Text("Judul") }
        )

        Text("${judul1.length} dari 40 karakter")

        HorizontalDivider()

        Text("Gaya 2: Menggunakan .value")

        TextField(
            value = judul2.value,
            onValueChange = { judul2.value = it },
            label = { Text("Judul") }
        )

        Text("${judul2.value.length} dari 40 karakter")

        HorizontalDivider()

        Text("Gaya 3: Menggunakan destructuring")

        TextField(
            value = judul3,
            onValueChange = setJudul3,
            label = { Text("Judul") }
        )

        Text("${judul3.length} dari 40 karakter")
    }
}