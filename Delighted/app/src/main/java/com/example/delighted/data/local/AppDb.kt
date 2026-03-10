package com.example.delighted.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.delight.TodoDb

object AppDb {

    private fun getDbDriver(context: Context, dbName: String ="todos.db"): SqlDriver {
        val sqliteDriver = AndroidSqliteDriver(
            schema = TodoDb.Schema,
            context = context,
            name = dbName
        )

        return sqliteDriver
    }

    fun getDb(context: Context, dbName: String ="todos.db"): TodoDb {
        val sqliteDriver = getDbDriver(context, dbName)
        return TodoDb.invoke(sqliteDriver)
    }




}