package id.ac.itera.laporkampus.data

fun artiStatus(kode: Int): String = when (kode / 100) {
    2 -> "berhasil"
    3 -> "pengalihan"
    4 -> "permintaan kita keliru"
    5 -> "server bermasalah"
    else -> "lainnya"
}