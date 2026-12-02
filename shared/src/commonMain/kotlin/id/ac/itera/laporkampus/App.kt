package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.ac.itera.laporkampus.ui.SapaanPelapor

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
                SapaanPelapor("Ray")
            }
        }
    }
}