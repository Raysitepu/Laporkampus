package id.ac.itera.laporkampus.platform

import androidx.compose.runtime.*
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit, pesan: (String) -> Unit): () -> Unit {
    val hasilTerbaru by rememberUpdatedState(hasil)
    val pesanTerbaru by rememberUpdatedState(pesan)
    return {
        try {
            val dialog = FileDialog(null as Frame?, "Pilih foto bukti (JPEG/PNG)", FileDialog.LOAD)
            try {
                dialog.isVisible = true
                dialog.file?.let {
                    val file = File(dialog.directory, it)
                    require(file.length() <= 5 * 1024 * 1024) { "Foto maksimal 5 MB." }
                    require(file.extension.lowercase() in listOf("jpg", "jpeg", "png")) { "Pilih foto JPEG atau PNG." }
                    hasilTerbaru(file.readBytes())
                }
            } finally { dialog.dispose() }
        } catch (e: Exception) { pesanTerbaru(e.message ?: "Foto belum bisa dibuka. Kamu tetap dapat mengirim laporan.") }
    }
}
