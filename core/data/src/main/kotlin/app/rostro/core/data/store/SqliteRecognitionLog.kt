package app.rostro.core.data.store

import android.content.ContentValues
import app.rostro.core.data.contract.IRecognitionLog
import app.rostro.core.data.db.RostroDatabase
import app.rostro.core.data.model.RecognitionEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SqliteRecognitionLog(private val db: RostroDatabase) : IRecognitionLog {
    private val _revision = MutableStateFlow(0)
    override val revision: StateFlow<Int> = _revision.asStateFlow()

    override fun add(personId: Long?, name: String?, confidence: Int?, distance: Float?, at: Long) {
        db.writableDatabase.insert(
            "recognition",
            null,
            ContentValues().apply {
                put("person_id", personId)
                put("name", name)
                put("confidence", confidence)
                put("distance", distance)
                put("at", at)
            },
        )
        db.writableDatabase.execSQL(
            "DELETE FROM recognition WHERE id NOT IN (SELECT id FROM recognition ORDER BY at DESC LIMIT $MAX_ROWS)",
        )
        _revision.value++
    }

    override fun recent(limit: Int): List<RecognitionEntry> {
        val sql = "SELECT r.id, r.person_id, COALESCE(p.name, r.name), r.confidence, r.distance, r.at, p.avatar " +
            "FROM recognition r LEFT JOIN person p ON p.id = r.person_id ORDER BY r.at DESC LIMIT ?"
        return db.readableDatabase.rawQuery(sql, arrayOf(limit.toString())).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        RecognitionEntry(
                            id = c.getLong(0),
                            personId = if (c.isNull(1)) null else c.getLong(1),
                            name = if (c.isNull(2)) null else c.getString(2),
                            confidence = if (c.isNull(3)) null else c.getInt(3),
                            distance = if (c.isNull(4)) null else c.getFloat(4),
                            at = c.getLong(5),
                            avatar = if (c.isNull(6)) null else c.getBlob(6),
                        ),
                    )
                }
            }
        }
    }

    override fun countSince(since: Long): Int =
        db.readableDatabase.rawQuery("SELECT COUNT(*) FROM recognition WHERE at >= ?", arrayOf(since.toString()))
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }

    override fun clear() {
        db.writableDatabase.delete("recognition", null, null)
        _revision.value++
    }

    private companion object {
        const val MAX_ROWS = 5000
    }
}
