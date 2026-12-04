package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label

@Composable
fun LayarDetail(
    state: DetailUiState,
    kembali: () -> Unit,
    bisaUbahStatus: Boolean = true,
    ubahStatus: (StatusLaporan) -> Unit = { }
) {

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        TextButton(onClick = kembali) {
            Text("Kembali")
        }

        when (state) {

            DetailUiState.Memuat -> {

                CircularProgressIndicator()
            }

            DetailUiState.TidakDitemukan -> {

                Text("Laporan tidak ditemukan")
            }

            is DetailUiState.Gagal -> {

                Text(
                    state.pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is DetailUiState.Ada -> {

                Text(
                    state.laporan.judul,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                if (state.laporan.menungguSinkron) Text("Menunggu sinkronisasi")
                Text("Kategori: ${state.laporan.kategori} | Urgensi: ${state.laporan.urgensi}")
                Text(
                    state.laporan.lokasi,
                    color = Color.Gray
                )

                LabelStatus(
                    state.laporan.status
                )

                Text(
                    state.laporan.status.label()
                )

                if (bisaUbahStatus) {
                    Text("Simulasi status lokal; sinkronisasi server dapat menggantinya.")

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {

                            ubahStatus(StatusLaporan.Baru)
                        }
                    ) {
                        Text("Ubah Menjadi Baru")
                    }

                    Button(
                        onClick = {

                            ubahStatus(StatusLaporan.Diproses(
                                    "Pak Joko"
                                ))
                        }
                    ) {
                        Text("Ubah Menjadi Diproses")
                    }

                    Button(
                        onClick = {

                            ubahStatus(StatusLaporan.Selesai(
                                    "Sudah diperbaiki"
                                ))
                        }
                    ) {
                        Text("Ubah Menjadi Selesai")
                    }
                }
            }
        }
    }
}