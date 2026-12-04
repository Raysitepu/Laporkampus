package id.ac.itera.laporkampus

import android.os.Bundle
import androidx.compose.runtime.remember
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.di.KonfigurasiAplikasi
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            App(KonfigurasiAplikasi(BuildConfig.LAPORKAMPUS_API_URL, BuildConfig.GEMINI_API_KEY, BuildConfig.GEMINI_MODEL), remember { DriverFactory(applicationContext) })
        }
    }
}