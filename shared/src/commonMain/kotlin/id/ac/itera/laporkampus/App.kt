package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.ui.*
import id.ac.itera.laporkampus.model.*

@Composable
fun App() {
    MaterialTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                FotoLaporan(
                    laporan = Laporan(
                        1,
                        "Proyektor mati",
                        "GKU 1 R201",
                        null
                    ),
                    labelDiAtas = true
                )
            }
        }
    }
}