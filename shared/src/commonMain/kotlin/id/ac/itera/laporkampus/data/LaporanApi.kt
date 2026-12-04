package id.ac.itera.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

const val BASE_URL = "http://127.0.0.1:18080"

class LaporanApi(
    private val client: HttpClient,
    private val baseUrl: String = BASE_URL
) {

    suspend fun semua(): List<LaporanDto> =
        client.get("$baseUrl/laporan").body()

    suspend fun ambil(id: Int): LaporanDto =
        client.get("$baseUrl/laporan/$id").body()

    suspend fun kirim(
        baru: LaporanBaruDto
    ): LaporanDto =
        client.post("$baseUrl/laporan") {

            contentType(ContentType.Application.Json)

            setBody(baru)

        }.body()
}
