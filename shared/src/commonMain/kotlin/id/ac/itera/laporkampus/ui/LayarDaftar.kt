package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LayarDaftar(
    arrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp)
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