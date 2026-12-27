package uz.matharena.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.util.Properties

/** `path` bo'sh bo'lsa xotiradagi baza (testlar uchun). */
fun createJvmDriver(path: String? = null): SqlDriver {
    val url = if (path == null) JdbcSqliteDriver.IN_MEMORY else "jdbc:sqlite:$path"
    return JdbcSqliteDriver(url, Properties(), MathArenaDatabase.Schema)
}
