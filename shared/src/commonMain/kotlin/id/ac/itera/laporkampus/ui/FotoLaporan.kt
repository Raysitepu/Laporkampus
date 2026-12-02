package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

@Composable
fun FotoAtauKosong(fotoUrl: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.surfaceVariant
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (fotoUrl.isNullOrBlank()) {
                "Belum ada foto"
            } else {
                "Foto laporan"
            }
        )
    }
}

@Composable
fun FotoLaporan(
    laporan: Laporan,
    labelDiAtas: Boolean = true
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        if (labelDiAtas) {
            FotoAtauKosong(laporan.fotoUrl)
            LabelStatus(laporan.status)
        } else {
            LabelStatus(laporan.status)
            FotoAtauKosong(laporan.fotoUrl)
        }
    }
}