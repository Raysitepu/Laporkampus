package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.data.buatClient
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assume.assumeTrue
import java.io.File
import java.time.Instant
import kotlin.test.*

@Serializable data class KasusEvaluasi(val id: Int, val deskripsi: String, val kategori: String, val gedung: String, val urgensi: String)
@Serializable data class HasilEvaluasi(val id: Int, val harapan: KasusEvaluasi, val saran: SaranLaporan?, val benar: Boolean)
@Serializable data class LaporanEvaluasi(val mode: String, val model: String, val waktuUtc: String,
    val benar: Int, val total: Int, val akurasi: Double, val hasil: List<HasilEvaluasi>)

class EvaluationTest {
    private val json = Json { prettyPrint = true }
    private val root get() = File(System.getProperty("projectRoot"))
    private fun kasus() = json.decodeFromString<List<KasusEvaluasi>>(File(root, "evaluasi/kasus-gemini.json").readText())

    private suspend fun evaluasi(asisten: AsistenLaporan, mode: String, model: String): LaporanEvaluasi {
        val cases = kasus()
        assertEquals((1..10).toList(), cases.map { it.id })
        val hasil = cases.map { c ->
            val s = asisten.sarankan(c.deskripsi).getOrNull()
            HasilEvaluasi(c.id, c, s, s?.kategori == c.kategori && s.gedung == c.gedung && s.urgensi == c.urgensi)
        }
        val benar = hasil.count { it.benar }
        val report = LaporanEvaluasi(mode, model, Instant.now().toString(), benar, cases.size, benar.toDouble() / cases.size, hasil)
        val output = File(root, "shared/build/reports/evaluasi/hasil-$mode.json")
        output.parentFile.mkdirs(); output.writeText(json.encodeToString(report))
        return report
    }

    @Test fun demoEvaluationIsExplicitlyLabelledAndReproducible() = runBlocking {
        val report = evaluasi(AsistenPalsu(0), "demo", "deterministic-keyword-demo")
        assertEquals(10, report.benar)
    }

    @Test fun liveGeminiEvaluationRequiresExplicitOptInAndLocalCredentials() = runBlocking {
        assumeTrue(System.getProperty("runGeminiEvaluation") == "true")
        val key = System.getenv("GEMINI_API_KEY").orEmpty()
        check(key.isNotBlank()) { "Set GEMINI_API_KEY locally before enabling live evaluation." }
        val model = System.getenv("GEMINI_MODEL") ?: MODEL_GEMINI_DEFAULT
        val client = buatClient()
        try {
            val report = evaluasi(AsistenGemini(client, key, model), "live", model)
            assertEquals(10, report.total)
            assertTrue(report.hasil.any { it.saran != null }, "No live responses; see the evaluation report.")
        } finally { client.close() }
    }
}
