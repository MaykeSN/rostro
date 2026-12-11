package app.rostro.core.data.store

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import app.rostro.core.data.contract.ISettingsStore
import app.rostro.core.data.db.RostroDatabase

class SqliteSettingsStore(private val db: RostroDatabase) : ISettingsStore {
    override fun get(key: String): String? =
        db.readableDatabase.rawQuery("SELECT value FROM setting WHERE key = ?", arrayOf(key))
            .use { if (it.moveToFirst()) it.getString(0) else null }

    override fun put(key: String, value: String) {
        db.writableDatabase.insertWithOnConflict(
            "setting",
            null,
            ContentValues().apply {
                put("key", key)
                put("value", value)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    override fun remove(key: String) {
        db.writableDatabase.delete("setting", "key = ?", arrayOf(key))
    }
}
