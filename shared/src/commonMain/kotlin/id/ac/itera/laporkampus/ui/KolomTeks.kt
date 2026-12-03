package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun KolomTeks(
    nilai: String,
    onNilaiChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = nilai,
        onValueChange = onNilaiChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth()
    )
}