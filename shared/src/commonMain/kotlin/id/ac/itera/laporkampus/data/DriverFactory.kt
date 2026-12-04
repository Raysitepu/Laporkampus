package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory { fun createDriver(): SqlDriver }
