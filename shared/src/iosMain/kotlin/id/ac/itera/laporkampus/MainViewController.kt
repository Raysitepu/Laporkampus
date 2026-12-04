package id.ac.itera.laporkampus

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.di.KonfigurasiAplikasi
import id.ac.itera.laporkampus.ai.MODEL_GEMINI_DEFAULT
import platform.Foundation.NSProcessInfo

fun MainViewController() = ComposeUIViewController {
    val env = NSProcessInfo.processInfo.environment
    App(KonfigurasiAplikasi(env["LAPORKAMPUS_API_URL"] as? String ?: "http://127.0.0.1:18080",
        env["GEMINI_API_KEY"] as? String ?: "", env["GEMINI_MODEL"] as? String ?: MODEL_GEMINI_DEFAULT), remember { DriverFactory() })
}
