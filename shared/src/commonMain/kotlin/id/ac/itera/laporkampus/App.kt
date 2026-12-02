package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun App() {

    val hasil = buildString {
        ulangi(5) { index ->
            appendLine("Perulangan ke-${index + 1}")
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(hasil)
            }
        }
    }
}