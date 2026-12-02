package id.ac.itera.laporkampus

fun ulangi(
    jumlah: Int,
    aksi: (Int) -> Unit
) {
    for (i in 0 until jumlah) {
        aksi(i)
    }
}