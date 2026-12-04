package id.ac.itera.laporkampus.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit, pesan: (String) -> Unit): () -> Unit
