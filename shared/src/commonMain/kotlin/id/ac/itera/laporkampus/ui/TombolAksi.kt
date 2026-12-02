package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun TombolAksi() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(onClick = {}) {
            Text("Kirim")
        }

        OutlinedButton(onClick = {}) {
            Text("Batal")
        }

        TextButton(onClick = {}) {
            Text("Detail")
        }
    }
}