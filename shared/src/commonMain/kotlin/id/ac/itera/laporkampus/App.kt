package id.ac.itera.laporkampus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun App() = MaterialTheme {
    var tampil by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .safeContentPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Halo, Ray Regan Sitepu")
        Text("NIM: 123140047")

        Button(onClick = { tampil = !tampil }) {
            Text("Cek platform")
        }

        AnimatedVisibility(tampil) {
            Text(sapaan())
        }
    }
}