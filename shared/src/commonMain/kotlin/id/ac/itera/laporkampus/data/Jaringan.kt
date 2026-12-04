package id.ac.itera.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

val jsonJaringan = Json {
    ignoreUnknownKeys = true
}

fun buatClient() = HttpClient {

    install(ContentNegotiation) {
        json(jsonJaringan)
    }

    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
    }

    expectSuccess = true
}