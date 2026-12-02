package id.ac.itera.laporkampus.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun SapaanPelapor(nama: String = "Pelapor") {
    Text(text = "Halo, $nama!")
}

@Composable
fun TampilSapaan() {
    SapaanPelapor("Ray")
}