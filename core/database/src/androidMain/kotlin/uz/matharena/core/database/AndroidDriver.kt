package uz.matharena.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

fun createAndroidDriver(context: Context): SqlDriver =
    AndroidSqliteDriver(MathArenaDatabase.Schema, context, "matharena.db")
