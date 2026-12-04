package id.ac.itera.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus"
    ) {
        App(System.getenv("LAPORKAMPUS_API_URL") ?: "http://127.0.0.1:18080")
    }
}
