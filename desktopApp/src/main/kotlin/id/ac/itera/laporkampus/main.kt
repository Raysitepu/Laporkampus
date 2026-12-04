package id.ac.itera.laporkampus

import androidx.compose.runtime.remember
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.di.KonfigurasiAplikasi
import id.ac.itera.laporkampus.ai.MODEL_GEMINI_DEFAULT
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus"
    ) {
        App(KonfigurasiAplikasi(System.getenv("LAPORKAMPUS_API_URL") ?: "http://127.0.0.1:18080", System.getenv("GEMINI_API_KEY").orEmpty(), System.getenv("GEMINI_MODEL") ?: MODEL_GEMINI_DEFAULT), remember { DriverFactory() })
    }
}
