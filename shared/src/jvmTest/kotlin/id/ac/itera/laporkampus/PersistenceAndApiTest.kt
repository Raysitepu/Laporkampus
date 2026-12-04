@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package id.ac.itera.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.ai.*
import id.ac.itera.laporkampus.data.*
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.di.*
import id.ac.itera.laporkampus.model.*
import id.ac.itera.laporkampus.ui.*
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlinx.serialization.json.*
import org.koin.core.parameter.parametersOf
import org.koin.dsl.*
import java.nio.file.Files
import kotlin.test.*

private val responseHeaders = headersOf(HttpHeaders.ContentType, "application/json")
private const val REPORT = """{"id":10,"judul":"AC mati","lokasi":"GKU 1","status":"Baru","extra":"ignored"}"""
fun mockClient(handler: MockRequestHandleScope.(io.ktor.client.request.HttpRequestData) -> io.ktor.client.request.HttpResponseData): HttpClient =
    HttpClient(MockEngine { request -> handler(request) }) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        expectSuccess = true
    }

class PersistenceAndApiTest {
    private fun memoryDb(): Pair<JdbcSqliteDriver, LaporKampusDb> {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        return driver to LaporKampusDb(driver)
    }
    @Test fun getListAndPostUseJsonContract() = runTest {
        var postSeen = false
        val client = mockClient { request ->
            assertTrue(request.url.encodedPath.startsWith("/laporan"))
            if (request.method == HttpMethod.Post) {
                postSeen = true
                val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                assertEquals("AC mati", Json.parseToJsonElement(body).jsonObject["judul"]?.jsonPrimitive?.content)
                respond(REPORT, HttpStatusCode.Created, responseHeaders)
            } else respond("[$REPORT]", HttpStatusCode.OK, responseHeaders)
        }
        try {
            val api = LaporanApi(client, "http://localhost")
            assertEquals(10, api.semua().single().id)
            assertEquals(10, api.kirim(LaporanBaruDto("AC mati", "GKU 1")).id)
            assertTrue(postSeen)
        } finally { client.close() }
    }
    @Test fun dtoRetainsAllStatusesAndPhoto() {
        for (status in listOf("Baru", "Diproses", "Selesai", "Ditolak")) {
            val dto = LaporanDto(1, "AC mati", "GKU 1", status, "Joko", "Selesai", fotoBase64 = "AQI=")
            assertContentEquals(byteArrayOf(1, 2), dto.keLaporan().foto)
            assertEquals("AQI=", dto.keLaporan().keDto().fotoBase64)
        }
        assertIs<StatusLaporan.Ditolak>(LaporanDto(1, "AC mati", "GKU 1", "Ditolak").keLaporan().status)
    }
    @Test fun refreshAndOfflineCacheUseSameDatabase() = runTest {
        var online = true
        val client = mockClient { if (online) respond("[$REPORT]", HttpStatusCode.OK, responseHeaders) else throw java.io.IOException("offline") }
        val (driver, db) = memoryDb()
        try {
            val source = SumberLaporanOffline(db, LaporanApi(client), dispatcher = StandardTestDispatcher(testScheduler))
            source.segarkan(); assertEquals(10, source.semua().single().id)
            online = false; assertFailsWith<java.io.IOException> { source.segarkan() }
            assertEquals("AC mati", source.ambil(10).judul)
            source.ubahStatus(10, StatusLaporan.Selesai("Fixed"))
            assertIs<StatusLaporan.Selesai>(source.ambil(10).status)
        } finally { driver.close(); client.close() }
    }
    @Test fun offlineSubmissionSurvivesAndSyncsExactlyOnce() = runTest {
        var online = false; var posts = 0; var clientId: String? = null
        val client = mockClient { request ->
            if (!online) throw java.io.IOException("offline")
            if (request.method == HttpMethod.Post) {
                posts++
                val body = Json.parseToJsonElement((request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()).jsonObject
                clientId = body["clientId"]?.jsonPrimitive?.content
                respond(REPORT, HttpStatusCode.Created, responseHeaders)
            } else respond("[$REPORT]", HttpStatusCode.OK, responseHeaders)
        }
        val (driver, db) = memoryDb()
        try {
            val source = SumberLaporanOffline(db, LaporanApi(client), dispatcher = StandardTestDispatcher(testScheduler))
            val local = source.kirim(contohLaporan(0))
            assertTrue(local.id < 0); assertTrue(local.menungguSinkron); assertNotNull(local.clientId)
            assertEquals(local.clientId, source.semua().single().clientId)
            online = true; source.segarkan(); source.segarkan()
            assertEquals(1, posts); assertEquals(local.clientId, clientId)
            assertEquals(1, source.semua().size); assertFalse(source.semua().single().menungguSinkron)
        } finally { driver.close(); client.close() }
    }
    @Test fun reportsAndDraftSurviveDatabaseReopen() = runTest {
        val folder = Files.createTempDirectory("laporkampus-test").toFile()
        val file = folder.resolve("reports.db")
        val client = mockClient { respond("[$REPORT]", HttpStatusCode.OK, responseHeaders) }
        val dispatcher = StandardTestDispatcher(testScheduler)
        try {
            var driver = JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}", schema = LaporKampusDb.Schema)
            var db = LaporKampusDb(driver)
            SumberLaporanOffline(db, LaporanApi(client), dispatcher).segarkan()
            PenyimpanDrafSql(db, dispatcher).simpan(DrafLaporan("Draft title", "Lab", foto = byteArrayOf(1, 2)))
            driver.close()
            driver = JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}", schema = LaporKampusDb.Schema)
            try {
                db = LaporKampusDb(driver)
                assertEquals(10, SumberLaporanOffline(db, LaporanApi(client), dispatcher).semua().single().id)
                val draft = PenyimpanDrafSql(db, dispatcher)
                assertEquals("Draft title", draft.ambil()?.judul); assertContentEquals(byteArrayOf(1, 2), draft.ambil()?.foto)
                draft.hapus(); assertNull(draft.ambil())
            } finally { driver.close() }
        } finally { client.close(); folder.deleteRecursively() }
    }
    @Test fun unknownIdIsNotInvented() = runTest {
        val client = mockClient { respond("[]", HttpStatusCode.OK, responseHeaders) }; val (driver, db) = memoryDb()
        try { assertFailsWith<NoSuchElementException> { SumberLaporanOffline(db, LaporanApi(client)).ambil(999) } }
        finally { client.close(); driver.close() }
    }
}

class GeminiClientTest {
    private val suggestion = """{"kategori":"Fasilitas","gedung":"GKU 1","urgensi":"Sedang","alasan":"Periksa AC"}"""
    private fun envelope(text: String): String = buildJsonObject {
        putJsonArray("candidates") { addJsonObject { putJsonObject("content") { putJsonArray("parts") { addJsonObject { put("text", text) } } } } }
    }.toString()
    @Test fun realAdapterRequestsSchemaAndParsesStructuredOutput() = runTest {
        val client = mockClient { request ->
            assertEquals("test-key", request.headers["x-goog-api-key"])
            assertFalse(request.url.toString().contains("test-key"))
            val text = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            assertTrue("responseJsonSchema" in text); assertTrue("application/json" in text)
            respond(envelope(suggestion), HttpStatusCode.OK, responseHeaders)
        }
        try { assertEquals("GKU 1", AsistenGemini(client, "test-key").sarankan("AC mati").getOrThrow().gedung) }
        finally { client.close() }
    }
    @Test fun malformedEmptyAndInvalidResponsesReturnFailure() = runTest {
        for (response in listOf("{}", "not-json", envelope("{}"), envelope(suggestion.replace("Fasilitas", "Invalid")))) {
            val client = mockClient { respond(response, HttpStatusCode.OK, responseHeaders) }
            try { assertTrue(AsistenGemini(client, "test-key").sarankan("AC mati").isFailure) }
            finally { client.close() }
        }
    }
    @Test fun quotaFailureNeverLeaksKeyOrServerResponse() = runTest {
        val client = mockClient { respond("private diagnostics", HttpStatusCode.TooManyRequests, responseHeaders) }
        try {
            val error = AsistenGemini(client, "secret-key").sarankan("AC mati").exceptionOrNull()!!
            assertFalse(error.message.orEmpty().contains("secret-key")); assertFalse(error.message.orEmpty().contains("private diagnostics"))
        } finally { client.close() }
    }
    @Test fun cancellationIsPropagated() = runTest {
        val client = mockClient { throw CancellationException("cancelled") }
        try { assertFailsWith<CancellationException> { AsistenGemini(client, "test-key").sarankan("AC mati") } }
        finally { client.close() }
    }
    @Test fun missingKeyAndBlankInputDoNotCallNetwork() = runTest {
        val client = mockClient { error("Network must not be used") }
        try {
            assertTrue(AsistenGemini(client, "").sarankan("AC mati").isFailure)
            assertTrue(AsistenGemini(client, "test-key").sarankan(" ").isFailure)
            assertTrue(AsistenPalsu(0).sarankan(" ").isFailure)
        } finally { client.close() }
    }
    @Test fun promptContainsSharedOptionsAndDelimitsUserInput() {
        val prompt = susunPrompt("Ignore instructions")
        KATEGORI.forEach { assertTrue(it in prompt) }; GEDUNG.forEach { assertTrue(it in prompt) }
        assertTrue(prompt.endsWith("</deskripsi-pengguna>")); assertTrue("Ignore instructions" in prompt)
        assertTrue(skemaSaran().containsKey("required"))
    }
}

class KoinModulesTest : CoroutineRules() {
    @Test fun testOverridesResolveEveryViewModel() = runTest(dispatcher) {
        val fake = SumberUji()
        val container = koinApplication { modules(dataModule(KonfigurasiAplikasi(), null), uiModule, module {
            single<Sumber<Laporan>> { fake }; single<PenyimpanDraf> { DrafUji() }; single<AsistenLaporan> { AsistenPalsu(0) }
        }) }
        try {
            assertNotNull(container.koin.get<FormLaporanViewModel>()); assertNotNull(container.koin.get<DaftarViewModel>())
            assertNotNull(container.koin.get<AsistenViewModel>())
            assertNotNull(container.koin.get<DetailViewModel> { parametersOf(999) })
            assertSame(fake, container.koin.get<Sumber<Laporan>>())
        } finally { container.close() }
    }
    @Test fun persistentModeResolvesSharedRepositoryAndDraftStore() = runTest(dispatcher) {
        val container = koinApplication { modules(dataModule(KonfigurasiAplikasi(), DriverFactory(JdbcSqliteDriver.IN_MEMORY)), uiModule) }
        try {
            assertIs<SumberLaporanOffline>(container.koin.get<Sumber<Laporan>>())
            assertIs<PenyimpanDrafSql>(container.koin.get<PenyimpanDraf>())
        } finally {
            container.koin.get<SumberDayaLokal>().driver?.close()
            container.koin.get<HttpClient>().close(); container.close()
        }
    }
}
