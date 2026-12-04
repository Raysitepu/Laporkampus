package id.ac.itera.laporkampus.platform

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit, pesan: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val hasilTerbaru by rememberUpdatedState(hasil)
    val pesanTerbaru by rememberUpdatedState(pesan)
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            val bytes = ByteArrayOutputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output); output.toByteArray()
            }
            hasilTerbaru(bytes)
        } else pesanTerbaru("Pengambilan foto dibatalkan. Laporan tetap dapat dikirim tanpa foto.")
    }
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        if (boleh) kamera.launch(null)
        else pesanTerbaru("Izin kamera ditolak. Kamu tetap bisa mengirim tanpa foto; izinkan kamera melalui Pengaturan aplikasi bila diperlukan.")
    }
    return {
        try {
            if (context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) kamera.launch(null)
            else izin.launch(Manifest.permission.CAMERA)
        } catch (_: Exception) { pesanTerbaru("Kamera tidak tersedia. Laporan dapat dikirim tanpa foto.") }
    }
}
