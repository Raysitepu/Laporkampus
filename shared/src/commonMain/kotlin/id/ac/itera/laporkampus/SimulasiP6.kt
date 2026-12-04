package id.ac.itera.laporkampus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private sealed interface KeadaanSimulasi {

    data object Memuat : KeadaanSimulasi

    data class Berhasil(
        val laporan: List<String>
    ) : KeadaanSimulasi

    data class Gagal(
        val pesan: String
    ) : KeadaanSimulasi
}

suspend fun simulasiP6(): List<String> {

    var ke = 0

    suspend fun serverPalsu(): List<String> {

        ke++
        delay(500)

        if (ke == 1) {
            throw Exception("internet mati")
        }

        return listOf(
            "AC mati",
            "Proyektor rusak"
        )
    }

    val keluaran = mutableListOf<String>()

    repeat(2) {

        keluaran.add(
            KeadaanSimulasi.Memuat.toString()
        )

        val hasil = try {

            KeadaanSimulasi.Berhasil(
                serverPalsu()
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            KeadaanSimulasi.Gagal(
                "Tidak bisa terhubung. Periksa internet."
            )
        }

        keluaran.add(hasil.toString())
    }

    return keluaran
}