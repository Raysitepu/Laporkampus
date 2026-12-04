
package id.ac.itera.laporkampus.nav

import androidx.navigation.NavController

fun pindahTab(
    nav: NavController,
    rute: Any
) {
    nav.navigate(rute) {
        popUpTo<RuteBeranda>() {
            saveState = true
        }

        launchSingleTop = true
        restoreState = true
    }
}
