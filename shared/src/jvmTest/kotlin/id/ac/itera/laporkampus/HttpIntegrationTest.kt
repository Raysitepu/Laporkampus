package id.ac.itera.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.test.*

/** Real Ktor requests to the bundled HTTP server, followed by an offline submission. */
class HttpIntegrationTest {
    @Test fun httpSubmissionAndOfflineOutboxSharePersistentStorage() = runBlocking {
        val root = File(System.getProperty("projectRoot"))
        val folder = Files.createTempDirectory("laporkampus-http").toFile()
        val process = ProcessBuilder("python", File(root, "server/mock_api.py").absolutePath,
            "--port", "0", "--state-file", File(folder, "server.json").absolutePath)
            .redirectErrorStream(true).start()
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        val client = buatClient()
        try {
            val ready = process.inputStream.bufferedReader().readLine()
            require(ready.startsWith("LaporKampus mock API: http://")) { "Mock server did not start: $ready" }
            val api = LaporanApi(client, ready.substringAfter("LaporKampus mock API: "))
            LaporKampusDb.Schema.create(driver)
            val source = SumberLaporanOffline(LaporKampusDb(driver), api)
            source.segarkan(); assertEquals(3, source.semua().size)
            val sent = source.kirim(Laporan(0, "AC mati", "GKU 1", null))
            assertFalse(sent.menungguSinkron)
            assertEquals(sent.id, api.ambil(sent.id).id)
            assertEquals(4, source.semua().size)
            process.destroy()
            assertTrue(process.waitFor(10, TimeUnit.SECONDS))
            assertFails { source.segarkan() }
            assertEquals(4, source.semua().size)
            val queued = source.kirim(Laporan(0, "Lampu rusak", "Lab", null))
            assertTrue(queued.menungguSinkron)
            assertEquals(5, source.semua().size)
        } finally {
            process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS)
            client.close(); driver.close(); folder.deleteRecursively()
        }
    }
}
