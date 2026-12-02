package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.StatusLaporan

@Composable
fun LabelStatus(status: StatusLaporan) {
    val (teks, warna) = when (status) {
        StatusLaporan.Baru ->
            "Baru" to Color.LightGray

        is StatusLaporan.Diproses ->
            "Diproses" to Color.Yellow

        is StatusLaporan.Selesai ->
            "Selesai" to Color.Green

        is StatusLaporan.Ditolak ->
            "Ditolak" to Color.Red
    }

    Text(
        text = teks,
        color = Color.Black,
        modifier = Modifier
            .background(warna, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}