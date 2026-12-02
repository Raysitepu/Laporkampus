package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

@Composable
fun TombolAksi() {
    var pesan by remember { mutableStateOf("Pilih aksi") }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(pesan)

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                pesan = "Laporan dikirim"
            }) {
                Text("Kirim")
            }

            OutlinedButton(onClick = {
                pesan = "Laporan dibatalkan"
            }) {
                Text("Batal")
            }

            TextButton(onClick = {
                pesan = "Detail laporan"
            }) {
                Text("Detail")
            }
        }
    }
}