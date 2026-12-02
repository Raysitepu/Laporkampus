package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.ringkas

@Composable
fun KartuLaporan(
    laporan: Laporan,
    ringkas: Boolean = false,
    onKlik: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onKlik() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!ringkas) {
                FotoLaporan(laporan)
            }

            Text(
                text = laporan.judul,
                fontWeight = FontWeight.Bold
            )

            Text(laporan.lokasi)

            if (ringkas) {
                LabelStatus(laporan.status)
            } else {
                Text(laporan.ringkas())
            }
        }
    }
}