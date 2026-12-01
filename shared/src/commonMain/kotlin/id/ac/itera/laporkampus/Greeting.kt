package id.ac.itera.laporkampus

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return "LaporKampus berjalan di ${platform.name}"
    }
}