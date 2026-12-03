package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.DaftarLaporanP4

@Composable
fun App() {

    var bukaForm by rememberSaveable {
        mutableStateOf(false)
    }

    val vm: FormLaporanViewModel = viewModel()

    MaterialTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { bukaForm = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Form")
                    }

                    Button(
                        onClick = { bukaForm = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Daftar")
                    }
                }

                if (bukaForm) {
                    FormLaporanScreen(vm)
                } else {
                    DaftarLaporanP4()
                }
            }
        }
    }
}