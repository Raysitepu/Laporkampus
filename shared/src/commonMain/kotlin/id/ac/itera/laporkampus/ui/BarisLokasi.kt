package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BarisLokasi(
    lokasi: String,
    waktu: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = lokasi,
            modifier = Modifier.weight(2f)
        )

        Text(
            text = waktu,
            modifier = Modifier.weight(1f)
        )
    }
}