package com.example.counter

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class CounterSession(val id: Long, val name: String, val count: Int)

/** Local SQLite database holding the active counter session. */
class CounterDb(context: Context) : SQLiteOpenHelper(context, "counter.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "count INTEGER NOT NULL DEFAULT 0, " +
                "created_at INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    /** The current session, if one was started and not cleared yet. */
    fun currentSession(): CounterSession? =
        readableDatabase.rawQuery(
            "SELECT id, name, count FROM sessions ORDER BY id DESC LIMIT 1", null
        ).use { c ->
            if (c.moveToFirst()) CounterSession(c.getLong(0), c.getString(1), c.getInt(2)) else null
        }

    fun createSession(name: String): CounterSession {
        val values = ContentValues().apply {
            put("name", name)
            put("count", 0)
            put("created_at", System.currentTimeMillis())
        }
        val id = writableDatabase.insert("sessions", null, values)
        return CounterSession(id, name, 0)
    }

    fun saveCount(id: Long, count: Int) {
        val values = ContentValues().apply { put("count", count) }
        writableDatabase.update("sessions", values, "id = ?", arrayOf(id.toString()))
    }

    fun clearSession(id: Long) {
        writableDatabase.delete("sessions", "id = ?", arrayOf(id.toString()))
    }
}
