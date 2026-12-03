
package id.ac.itera.laporkampus.nav

data class Tab(
    val label: String,
    val ikon: String,
    val rute: Any
)

val TAB = listOf(
    Tab("Beranda", "⌂", RuteBeranda),
    Tab("Asisten", "✦", RuteAsisten),
    Tab("Profil", "●", RuteProfil)
)
