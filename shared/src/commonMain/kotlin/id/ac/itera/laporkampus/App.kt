package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.nav.*
import id.ac.itera.laporkampus.ui.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

@Composable
fun App(baseUrl: String = BASE_URL) {

    MaterialTheme {

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
        ) {

            LaporKampusApp(baseUrl)
        }
    }
}

@Composable
fun LaporKampusApp(baseUrl: String = BASE_URL) {

    val client = remember {

        if (baseUrl.isNotBlank()) {
            buatClient()
        } else {
            null
        }
    }

    val sumber: Sumber<Laporan> = remember(client, baseUrl) {

        if (client != null) {

            SumberLaporanJaringan(
                LaporanApi(client, baseUrl)
            )

        } else {

            SumberLaporanPalsu(
                reaktif = true
            )
        }
    }

    DisposableEffect(client) {

        onDispose {
            client?.close()
        }
    }

    val nav = rememberNavController()

    val entry by nav.currentBackStackEntryAsState()

    var revisi by rememberSaveable {
        mutableIntStateOf(0)
    }

    Scaffold(

        bottomBar = {

            NavigationBar {

                TAB.forEach { tab ->

                    NavigationBarItem(

                        selected = entry?.destination
                            ?.hasRoute(
                                tab.rute::class
                            ) == true,

                        onClick = {
                            pindahTab(nav, tab.rute)
                        },

                        icon = {
                            Text(tab.ikon)
                        },

                        label = {
                            Text(tab.label)
                        }
                    )
                }
            }
        }

    ) { padding ->

        NavHost(
            navController = nav,
            startDestination = RuteBeranda,

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // Layar Beranda
            composable<RuteBeranda> {

                val vm = viewModel {
                    DaftarViewModel(sumber)
                }

                LaunchedEffect(revisi) {
                    if (revisi > 0) {
                        vm.muat()
                    }
                }

                DaftarScreen(
                    vm = vm,

                    bukaDetail = { id ->

                        nav.navigate(
                            RuteDetail(id)
                        )
                    },

                    bukaForm = {

                        nav.navigate(RuteForm)
                    }
                )
            }

            // Layar Detail
            composable<RuteDetail> { entry ->

                val id =
                    entry.toRoute<RuteDetail>().id

                val vm = viewModel {

                    DetailViewModel(
                        id,
                        sumber
                    )
                }

                val state by vm.uiState.collectAsState()

                LayarDetail(
                    state = state,

                    kembali = {

                        revisi++

                        nav.popBackStack()
                    },

                    bisaUbahStatus = client == null
                )
            }

            // Layar Form
            composable<RuteForm> {

                val vm = viewModel {

                    FormLaporanViewModel(
                        sumber
                    )
                }

                FormLaporanScreen(

                    vm = vm,

                    selesai = {

                        revisi++

                        nav.popBackStack()
                    }
                )
            }

            // Percobaan Live Coding P6
            composable<RuteAsisten> {

                PercobaanLiveCodingP6(

                    bukaIdSalah = {

                        nav.navigate(
                            RuteDetail(999)
                        )
                    },

                    modeJaringan = client != null
                )
            }

            // Layar Profil
            composable<RuteProfil> {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Profil",
                        style =
                            MaterialTheme.typography.headlineMedium
                    )

                    Text("Ray Regan Sitepu")
                    Text("123140047")
                    Text("Teknik Informatika")
                    Text("Institut Teknologi Sumatera")
                }
            }
        }
    }
}

@Composable
fun PercobaanLiveCodingP6(
    bukaIdSalah: () -> Unit,
    modeJaringan: Boolean
) {

    var pesan by rememberSaveable {
        mutableStateOf("")
    }

    var hasilSimulasi by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    val jsonServer = """
        {
            "id": 7,
            "judul": "AC mati",
            "lokasi": "GKU 1 R201",
            "status": "Diproses",
            "petugas": "Pak Joko",
            "dibuatPada": "2026-10-05"
        }
    """.trimIndent()

    val hasilDto = remember {
        runCatching {
            jsonJaringan
                .decodeFromString<LaporanDto>(jsonServer)
                .keLaporan()
        }
    }

    val laporan = hasilDto.getOrNull()

    LaunchedEffect(Unit) {

        hasilSimulasi = simulasiP6()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Live Coding P6",
            style =
                MaterialTheme.typography.headlineMedium
        )

        Text(
            if (modeJaringan) {
                "Sumber: REST API"
            } else {
                "Sumber: Repository palsu"
            }
        )

        HorizontalDivider()

        // Langkah 3
        Text(
            "HTTP dan Kode Status",
            style =
                MaterialTheme.typography.titleMedium
        )

        listOf(
            200,
            201,
            301,
            400,
            401,
            404,
            500,
            503
        ).forEach { kode ->

            Text(
                "$kode : ${artiStatus(kode)}"
            )
        }

        HorizontalDivider()

        // Langkah 4
        Text(
            "JSON Server",
            style =
                MaterialTheme.typography.titleMedium
        )

        Text(jsonServer)

        HorizontalDivider()

        // Langkah 9
        Text(
            "DTO menjadi Laporan",
            style =
                MaterialTheme.typography.titleMedium
        )

        if (laporan != null) {

            Text("ID: ${laporan.id}")
            Text("Judul: ${laporan.judul}")
            Text("Lokasi: ${laporan.lokasi}")
            Text("Status: ${laporan.status}")

        } else {

            Text(
                text = hasilDto.exceptionOrNull()?.message
                    ?: "Gagal membaca JSON",
                color = MaterialTheme.colorScheme.error
            )
        }

        HorizontalDivider()

        // Langkah 10
        Text(
            "Simulasi Server Palsu",
            style =
                MaterialTheme.typography.titleMedium
        )

        if (hasilSimulasi.isEmpty()) {

            CircularProgressIndicator()

        } else {

            hasilSimulasi.forEach {

                Text(it)
            }
        }

        HorizontalDivider()

        // Percobaan dari P5
        Text(
            "Asisten AI",
            style =
                MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(

            value = pesan,

            onValueChange = {
                pesan = it
            },

            label = {
                Text("Masukkan pesan")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = bukaIdSalah
        ) {
            Text("Uji ID Tidak Ditemukan")
        }
    }
}