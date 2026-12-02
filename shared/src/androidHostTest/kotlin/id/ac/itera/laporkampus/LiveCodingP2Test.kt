package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.model.*
import id.ac.itera.laporkampus.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.system.measureTimeMillis
import org.junit.Test
import org.junit.Assert.assertEquals

class LiveCodingP2Test {

    // Langkah 1 - Data Class
    @Test
    fun ujiDataClass() {
        val a = Laporan(
            7,
            "Proyektor mati",
            "GKU 1 R201",
            null
        )

        val b = a.copy(
            judul = "Proyektor mati total"
        )

        println(a.judul)
        println(b.judul)
    }

    // Langkah 2 - Sealed Class
    @Test
    fun ujiSealedClass() {
        println(warna(StatusLaporan.Baru))

        println(
            warna(StatusLaporan.Diproses("Pak Joko"))
        )

        println(
            warna(StatusLaporan.Selesai("Sudah diperbaiki"))
        )
    }

    // Langkah 3 - Null Safety
    @Test
    fun ujiNullSafety() {
        val laporan = Laporan(
            7,
            "Proyektor mati",
            "GKU 1 R201",
            null
        )

        val foto: String? = laporan.fotoUrl
        val adaFoto = foto?.isNotBlank()
        val teks = foto ?: "Belum ada foto"

        println(adaFoto)
        println(teks)
    }

    // Langkah 4 - Extension Function
    @Test
    fun ujiExtensionFunction() {
        val a = Laporan(
            7,
            "Proyektor mati",
            "GKU 1 R201",
            null
        )

        val b = a.copy(
            status = StatusLaporan.Diproses("Pak Joko")
        )

        println(a == b)
        println(a.status.label())
        println(b.status.label())
        println(a.fotoUrl?.length ?: 0)
        println(a.ringkas())
    }

    // Langkah 4 - Lambda
    @Test
    fun ujiLambda() {
        val a = Laporan(
            7,
            "Proyektor mati",
            "GKU 1 R201",
            null
        )

        val b = a.copy(
            id = 8,
            judul = "AC bocor",
            status = StatusLaporan.Diproses("Pak Joko")
        )

        val semuaLaporan = listOf(a, b)

        val belumDitangani = semuaLaporan.filter {
            it.status is StatusLaporan.Baru
        }

        belumDitangani.forEach {
            println(it.ringkas())
        }
    }

    // Langkah 5 - Suspend Function
    @Test
    fun ujiSuspendFunction() = runBlocking {
        val laporan = ambilLaporan(7)
        val riwayat = ambilRiwayat(7)

        println(laporan.ringkas())
        println(riwayat)
    }

    // Langkah 6 - Launch dan Async
    @Test
    fun ujiLaunchAsync() = runBlocking {
        launch {
            println("Notifikasi terkirim")
        }

        val laporan = async {
            ambilLaporan(7)
        }

        val riwayat = async {
            ambilRiwayat(7)
        }

        println(laporan.await().judul)
        println(riwayat.await())
    }

    // Langkah 6 - Pengukuran Waktu
    @Test
    fun ujiWaktuCoroutine() = runBlocking {
        val bersamaan = measureTimeMillis {
            val a = async {
                ambilLaporan(7)
            }

            val b = async {
                ambilRiwayat(7)
            }

            a.await()
            b.await()
        }

        val berurutan = measureTimeMillis {
            ambilLaporan(7)
            ambilRiwayat(7)
        }

        println("Bersamaan: $bersamaan ms")
        println("Berurutan: $berurutan ms")
    }

    // Langkah 7 - Dispatcher
    @Test
    fun ujiDispatcher() = runBlocking {
        val laporan = muatDetail(7)

        println(laporan.ringkas())
    }

    // Langkah 8 - Flow Collect
    @Test
    fun ujiFlowCollect() = runBlocking {
        val aliran = pantauStatus(7)

        val waktuPertama = measureTimeMillis {
            println("Collect pertama")

            aliran.collect { status ->
                println(status.label())
            }
        }

        val waktuKedua = measureTimeMillis {
            println("Collect kedua")

            aliran.collect { status ->
                println(status.label())
            }
        }

        println("Waktu collect pertama: $waktuPertama ms")
        println("Waktu collect kedua: $waktuKedua ms")
        println("Total waktu: ${waktuPertama + waktuKedua} ms")
    }

    // Langkah 9 - Flow Operators
    @Test
    fun ujiFlowOperator() = runBlocking {
        pantauStatus(7)
            .map {
                it.label()
            }
            .filter {
                it != StatusLaporan.Baru.label()
            }
            .onEach {
                println("Log: $it")
            }
            .collect {
                println("Notifikasi: $it")
            }
    }

    // Langkah 10 - Interface Generic
    @Test
    fun ujiSumberLaporan() = runBlocking {
        val sumber = SumberLaporanPalsu()

        println(sumber.ambil(7).ringkas())

        sumber.pantau(7).collect {
            println(it.status.label())
        }
    }

    // Langkah 10 - Error Handling
    @Test
    fun ujiErrorHandling() = runBlocking {
        val berhasil = muatAman(7)
        val gagal = muatAman(0)

        println(berhasil)
        println(gagal)

        assertEquals(
            "#7 Proyektor mati, GKU 1 R201",
            berhasil
        )

        assertEquals(
            "Gagal memuat laporan #0",
            gagal
        )
    }
    @Test
    fun ujiStatusDitolak() {
        val status = StatusLaporan.Ditolak(
            "Data laporan tidak lengkap"
        )

        println(status.label())
        println(warna(status))

        assertEquals(
            "Ditolak: Data laporan tidak lengkap",
            status.label()
        )

        assertEquals("merah", warna(status))
    }
    @Test
    fun ujiAdaFoto() {
        val laporan = Laporan(
            7,
            "Proyektor mati",
            "GKU 1 R201",
            null
        )

        val denganFoto = laporan.copy(
            fotoUrl = "foto.jpg"
        )

        val fotoKosong = laporan.copy(
            fotoUrl = ""
        )

        println("Tanpa foto: ${laporan.adaFoto()}")
        println("Dengan foto: ${denganFoto.adaFoto()}")
        println("Foto kosong: ${fotoKosong.adaFoto()}")

        assertEquals(false, laporan.adaFoto())
        assertEquals(true, denganFoto.adaFoto())
        assertEquals(false, fotoKosong.adaFoto())
    }
    @Test
    fun ujiAsyncSatuBaris() = runBlocking {
        val waktu = measureTimeMillis {
            val laporan = async { ambilLaporan(7) }.await()

            val riwayat = async { ambilRiwayat(7, 800L) }.await()

            println(laporan.judul)
            println(riwayat)
        }

        println("Total waktu: $waktu ms")
    }
}