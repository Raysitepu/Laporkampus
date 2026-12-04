package id.ac.itera.laporkampus

import platform.Foundation.NSProcessInfo
import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController { App(NSProcessInfo.processInfo.environment["LAPORKAMPUS_API_URL"] as? String ?: "http://127.0.0.1:18080") }