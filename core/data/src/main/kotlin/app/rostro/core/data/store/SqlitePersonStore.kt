package app.rostro.core.data.store

import android.content.ContentValues
import app.rostro.core.data.codec.VectorCodec
import app.rostro.core.data.contract.IPersonStore
import app.rostro.core.data.db.RostroDatabase
import app.rostro.core.data.model.GalleryEntry
import app.rostro.core.data.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SqlitePersonStore(private val db: RostroDatabase) : IPersonStore {
    private val _revision = MutableStateFlow(0)
    override val revision: StateFlow<Int> = _revision.asStateFlow()

    override fun list(): List<Person> = query(null, emptyArray())

    override fun get(id: Long): Person? = query("p.id = ?", arrayOf(id.toString())).firstOrNull()

    override fun count(): Int =
        db.readableDatabase.rawQuery("SELECT COUNT(*) FROM person", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    override fun create(name: String, note: String?, avatar: ByteArray?, space: String, vectors: List<FloatArray>): Long {
        val now = System.currentTimeMillis()
        val w = db.writableDatabase
        w.beginTransaction()
        try {
            val id = w.insertOrThrow(
                "person",
                null,
                ContentValues().apply {
                    put("name", name)
                    put("note", note)
                    put("created_at", now)
                    put("avatar", avatar)
                },
            )
            for (vector in vectors) {
                w.insertOrThrow(
                    "face",
                    null,
                    ContentValues().apply {
                        put("person_id", id)
                        put("space", space)
                        put("vector", VectorCodec.encode(vector))
                        put("created_at", now)
                    },
                )
            }
            w.setTransactionSuccessful()
            return id
        } finally {
            w.endTransaction()
            _revision.value++
        }
    }

    override fun update(id: Long, name: String, note: String?) {
        db.writableDatabase.update(
            "person",
            ContentValues().apply {
                put("name", name)
                put("note", note)
            },
            "id = ?",
            arrayOf(id.toString()),
        )
        _revision.value++
    }

    override fun delete(id: Long) {
        db.writableDatabase.delete("person", "id = ?", arrayOf(id.toString()))
        _revision.value++
    }

    override fun gallery(space: String): List<GalleryEntry> {
        val sql = "SELECT f.person_id, p.name, f.vector FROM face f JOIN person p ON p.id = f.person_id WHERE f.space = ?"
        return db.readableDatabase.rawQuery(sql, arrayOf(space)).use { c ->
            buildList {
                while (c.moveToNext()) add(GalleryEntry(c.getLong(0), c.getString(1), VectorCodec.decode(c.getBlob(2))))
            }
        }
    }

    private fun query(where: String?, args: Array<String>): List<Person> {
        val sql = buildString {
            append("SELECT p.id, p.name, p.note, p.created_at, p.avatar, ")
            append("(SELECT COUNT(*) FROM face f WHERE f.person_id = p.id) FROM person p")
            if (where != null) append(" WHERE ").append(where)
            append(" ORDER BY p.name COLLATE NOCASE")
        }
        return db.readableDatabase.rawQuery(sql, args).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        Person(
                            id = c.getLong(0),
                            name = c.getString(1),
                            note = if (c.isNull(2)) null else c.getString(2),
                            createdAt = c.getLong(3),
                            avatar = if (c.isNull(4)) null else c.getBlob(4),
                            faceCount = c.getInt(5),
                        ),
                    )
                }
            }
        }
    }
}
