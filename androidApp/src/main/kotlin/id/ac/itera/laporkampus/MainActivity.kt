package id.ac.itera.laporkampus

import androidx.compose.runtime.remember
import id.ac.itera.laporkampus.data.DriverFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            App(BuildConfig.LAPORKAMPUS_API_URL, remember { DriverFactory(applicationContext) })
        }
    }
}