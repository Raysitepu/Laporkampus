
package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.nav.*
import id.ac.itera.laporkampus.ui.LayarDaftar
import id.ac.itera.laporkampus.ui.LayarDetail
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun App() {
    MaterialTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
        ) {
            LaporKampusApp()
        }
    }
}

@Composable
fun LaporKampusApp() {

    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                TAB.forEach { tab ->
                    NavigationBarItem(
                        selected = entry?.destination
                            ?.hasRoute(tab.rute::class) == true,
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

            composable<RuteBeranda> {
                LayarDaftar(
                    bukaDetail = { id ->
                        nav.navigate(RuteDetail(id))
                    },
                    bukaForm = {
                        nav.navigate(RuteForm)
                    }
                )
            }

            composable<RuteDetail> { entry ->

                val id = entry.toRoute<RuteDetail>().id

                val vm = viewModel {
                    DetailViewModel(id)
                }

                val state by vm.uiState.collectAsState()

                LayarDetail(
                    state = state,
                    kembali = {
                        nav.popBackStack()
                    }
                )
            }

            composable<RuteForm> {
                FormLaporanScreen(
                    selesai = {
                        nav.popBackStack()
                    }
                )
            }



            composable<RuteAsisten> {

                var pesan by rememberSaveable {
                    mutableStateOf("")
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Asisten AI",
                        style = MaterialTheme.typography.headlineMedium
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
                        onClick = {
                            nav.navigate(RuteDetail(999))
                        }
                    ) {
                        Text("Uji ID Tidak Ditemukan")
                    }
                }
            }


            composable<RuteProfil> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Profil",
                        style = MaterialTheme.typography.headlineMedium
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
