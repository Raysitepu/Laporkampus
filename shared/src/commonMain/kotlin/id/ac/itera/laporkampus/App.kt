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
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.di.KonfigurasiAplikasi
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.nav.*
import id.ac.itera.laporkampus.ui.*
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString

@Composable
fun App(konfigurasi: KonfigurasiAplikasi = KonfigurasiAplikasi(), driverFactory: DriverFactory? = null) {
    MaterialTheme {
        Surface(Modifier.fillMaxSize().safeContentPadding()) { LaporKampusApp(konfigurasi, driverFactory) }
    }
}

@Composable
fun LaporKampusApp(konfigurasi: KonfigurasiAplikasi, driverFactory: DriverFactory?) {
    val baseUrl = konfigurasi.apiUrl
    var saran by remember { mutableStateOf<SaranLaporan?>(null) }
    val driver = remember(driverFactory) { driverFactory?.createDriver() }
    val db = remember(driver) { driver?.let { LaporKampusDb(it) } }
    val client = remember(baseUrl) { buatClient() }
    val sumber: Sumber<Laporan> = remember(db, client) {
        if (db != null) SumberLaporanOffline(db, LaporanApi(client, baseUrl)) else SumberLaporanPalsu(reaktif = true)
    }
    val draf = remember(db) { db?.let { PenyimpanDrafSql(it) } }
    DisposableEffect(driver, client) { onDispose { client.close(); driver?.close() } }
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val scope = rememberCoroutineScope()
    Scaffold(bottomBar = {
        NavigationBar { TAB.forEach { tab ->
            NavigationBarItem(selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                onClick = { pindahTab(nav, tab.rute) }, icon = { Text(tab.ikon) }, label = { Text(tab.label) })
        } }
    }) { padding ->
        NavHost(navController = nav, startDestination = RuteBeranda, modifier = Modifier.fillMaxSize().padding(padding)) {
            composable<RuteBeranda> {
                val vm = viewModel { DaftarViewModel(sumber) }
                DaftarScreen(vm, bukaDetail = { nav.navigate(RuteDetail(it)) }, bukaForm = { nav.navigate(RuteForm) })
            }
            composable<RuteDetail> { tujuan ->
                val id = tujuan.toRoute<RuteDetail>().id
                val vm = viewModel(key = "detail-$id") { DetailViewModel(id, sumber) }
                val state by vm.uiState.collectAsState()
                LayarDetail(state, kembali = { nav.popBackStack() }, bisaUbahStatus = sumber is SumberTerpantau,
                    ubahStatus = { status -> scope.launch { (sumber as? SumberTerpantau)?.ubahStatus(id, status) } })
            }
            composable<RuteForm> {
                val vm = viewModel { FormLaporanViewModel(sumber, draf) }
                LaunchedEffect(vm) { saran?.let { vm.terapkanSaran(it); saran = null } }
                FormLaporanScreen(selesai = { nav.popBackStack() }, vm = vm)
            }
            composable<RuteAsisten> {
                val vm = viewModel {
                    AsistenViewModel(if (konfigurasi.kunciGemini.isBlank()) AsistenPalsu()
                        else AsistenGemini(client, konfigurasi.kunciGemini, konfigurasi.modelGemini))
                }
                AsistenScreen(vm, konfigurasi.kunciGemini.isBlank()) { saran = it; nav.navigate(RuteForm) }
            }
            composable<RuteProfil> {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LaporKampus", style = MaterialTheme.typography.headlineSmall)
                    Text(sapaan()); Text("Ray Regan Sitepu - 123140047")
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