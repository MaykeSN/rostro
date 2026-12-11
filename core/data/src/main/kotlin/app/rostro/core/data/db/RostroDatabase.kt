package app.rostro.core.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Banco local único do app (SQLite). Tudo que precisa persistir mora aqui. */
class RostroDatabase(context: Context) : SQLiteOpenHelper(context, NAME, null, VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE person (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                note TEXT,
                created_at INTEGER NOT NULL,
                avatar BLOB
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE face (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                person_id INTEGER NOT NULL REFERENCES person(id) ON DELETE CASCADE,
                space TEXT NOT NULL,
                vector BLOB NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX face_space ON face(space)")
        db.execSQL("CREATE INDEX face_person ON face(person_id)")
        db.execSQL(
            """
            CREATE TABLE recognition (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                person_id INTEGER REFERENCES person(id) ON DELETE SET NULL,
                name TEXT,
                confidence INTEGER,
                distance REAL,
                at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX recognition_at ON recognition(at)")
        db.execSQL("CREATE TABLE setting (key TEXT PRIMARY KEY, value TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    companion object {
        const val NAME = "rostro.db"
        const val VERSION = 1
    }
}
