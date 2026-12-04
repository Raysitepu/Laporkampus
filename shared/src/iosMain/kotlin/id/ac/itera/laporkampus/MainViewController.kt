package id.ac.itera.laporkampus

import androidx.compose.runtime.remember
import id.ac.itera.laporkampus.data.DriverFactory
import platform.Foundation.NSProcessInfo
import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController { App(NSProcessInfo.processInfo.environment["LAPORKAMPUS_API_URL"] as? String ?: "http://127.0.0.1:18080", remember { DriverFactory() }) }