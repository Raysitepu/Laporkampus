package id.ac.itera.laporkampus.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

const val MODEL_GEMINI_DEFAULT = "gemini-3.8-flash"

@Serializable data class BagianGemini(val text: String)
@Serializable data class IsiGemini(val parts: List<BagianGemini>)
@Serializable data class KandidatGemini(val content: IsiGemini? = null)
@Serializable data class JawabanGemini(val candidates: List<KandidatGemini> = emptyList())
@Serializable data class KonfigurasiGenerasi(val responseMimeType: String, val responseJsonSchema: JsonObject)
@Serializable data class PermintaanGemini(val contents: List<IsiGemini>, val generationConfig: KonfigurasiGenerasi)

fun skemaSaran(): JsonObject = buildJsonObject {
    put("type", "object")
    putJsonObject("properties") {
        listOf("kategori" to KATEGORI, "gedung" to GEDUNG, "urgensi" to URGENSI).forEach { (nama, nilai) ->
            putJsonObject(nama) { put("type", "string"); put("enum", JsonArray(nilai.map(::JsonPrimitive))) }
        }
        putJsonObject("alasan") { put("type", "string") }
    }
    put("required", JsonArray(listOf("kategori", "gedung", "urgensi", "alasan").map(::JsonPrimitive)))
}

class AsistenGemini(private val client: HttpClient, private val kunci: String,
    private val model: String = MODEL_GEMINI_DEFAULT) : AsistenLaporan {
    private val json = Json { ignoreUnknownKeys = true }
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (isi.isBlank()) return Result.failure(IllegalArgumentException("Tuliskan deskripsi laporan."))
        if (kunci.isBlank()) return Result.failure(IllegalStateException("Kunci Gemini belum tersedia."))
        return try {
            require(model.matches(Regex("[A-Za-z0-9._-]+")))
            val hasil = client.post("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent") {
                header("x-goog-api-key", kunci)
                contentType(ContentType.Application.Json)
                setBody(PermintaanGemini(listOf(IsiGemini(listOf(BagianGemini(susunPrompt(isi))))), KonfigurasiGenerasi("application/json", skemaSaran())))
            }.body<JawabanGemini>()
            val teks = hasil.candidates.firstOrNull()?.content?.parts?.joinToString("") { it.text }
                ?: error("Gemini tidak mengembalikan saran.")
            val saran = json.decodeFromString<SaranLaporan>(teks)
            require(saran.valid()) { "Saran tidak sesuai pilihan formulir." }
            Result.success(saran)
        } catch (batal: CancellationException) { throw batal }
        catch (_: Exception) { Result.failure(IllegalStateException("Saran belum tersedia. Periksa koneksi atau kuota, lalu coba lagi.")) }
    }
}
