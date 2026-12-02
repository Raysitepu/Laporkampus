package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ContohModifier() {
    Text(
        text = "LaporKampus",
        color = Color.Black,
        modifier = Modifier
            .padding(16.dp)
            .background(Color.Yellow)
            .padding(8.dp)
    )
}