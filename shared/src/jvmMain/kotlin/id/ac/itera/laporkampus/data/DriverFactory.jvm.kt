package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb
import java.io.File

actual class DriverFactory(private val url: String? = null) {
    actual fun createDriver(): SqlDriver {
        val folder = File(System.getProperty("user.home"), ".laporkampus").apply { mkdirs() }
        return JdbcSqliteDriver(url ?: "jdbc:sqlite:${File(folder, "laporkampus.db").absolutePath}", schema = LaporKampusDb.Schema)
    }
}
