package mathspractice.app.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import mathspractice.core.DEFAULT_NAME
import mathspractice.core.ProblemType

@Entity(tableName = "session")
data class SessionRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** The local day the session started, as days since 1970. */
    val epochDay: Long,
    val startedAt: Long,
    /** Empty until the last problem is answered. */
    val finishedAt: Long? = null,
    val level: Int,
    val size: Int,
    val fingerprint: String,
)

/** One problem in a session. All rows are written when the session starts, then filled in. */
@Entity(
    tableName = "attempt",
    foreignKeys = [
        ForeignKey(
            entity = SessionRow::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId")],
)
data class AttemptRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val position: Int,
    val type: ProblemType,
    val question: String,
    val answer: Int,
    val working: String?,
    val typed: Int? = null,
    val timeMs: Long? = null,
)

@Entity(tableName = "settings")
data class SettingsRow(
    @PrimaryKey val id: Int = 1,
    val setSize: Int = 20,
    val level: Int = 1,
    val goodSessions: Int = 0,
    val name: String = DEFAULT_NAME,
    val pinHash: String? = null,
    val pinSalt: String? = null,
)

data class FinishedAnswer(
    val epochDay: Long,
    val type: ProblemType,
    @ColumnInfo(name = "correct") val correct: Boolean,
    val timeMs: Long,
)

@Dao
interface PracticeDao {
    @Insert
    suspend fun insert(session: SessionRow): Long

    @Insert
    suspend fun insert(attempts: List<AttemptRow>)

    @Upsert
    suspend fun save(settings: SettingsRow)

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun settings(): SettingsRow?

    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun session(id: Long): SessionRow

    @Query("SELECT * FROM session WHERE finishedAt IS NULL AND epochDay = :epochDay ORDER BY id DESC LIMIT 1")
    suspend fun unfinishedSession(epochDay: Long): SessionRow?

    @Query("DELETE FROM session WHERE finishedAt IS NULL AND epochDay != :today")
    suspend fun dropUnfinishedFromOtherDays(today: Long)

    @Query("SELECT * FROM attempt WHERE sessionId = :sessionId ORDER BY position")
    suspend fun attempts(sessionId: Long): List<AttemptRow>

    /** Only fills in a problem that has no answer yet, so a double tap changes nothing. */
    @Query("UPDATE attempt SET typed = :typed, timeMs = :timeMs WHERE id = :id AND typed IS NULL")
    suspend fun answer(id: Long, typed: Int, timeMs: Long): Int

    @Query("UPDATE session SET finishedAt = :finishedAt WHERE id = :id")
    suspend fun finish(id: Long, finishedAt: Long)

    @Query("SELECT DISTINCT epochDay FROM session WHERE finishedAt IS NOT NULL")
    suspend fun practiceDays(): List<Long>

    @Query("SELECT fingerprint FROM session")
    suspend fun fingerprints(): List<String>

    @Query(
        "SELECT DISTINCT type FROM attempt WHERE typed != answer AND sessionId IN " +
            "(SELECT id FROM session WHERE finishedAt IS NOT NULL ORDER BY finishedAt DESC, id DESC LIMIT 3)",
    )
    suspend fun recentlyMissed(): List<ProblemType>

    @Query(
        "SELECT s.epochDay AS epochDay, a.type AS type, (a.typed = a.answer) AS correct, a.timeMs AS timeMs " +
            "FROM attempt a JOIN session s ON a.sessionId = s.id " +
            "WHERE s.finishedAt IS NOT NULL AND s.epochDay >= :fromDay",
    )
    suspend fun finishedAnswers(fromDay: Long): List<FinishedAnswer>
}

@Database(entities = [SessionRow::class, AttemptRow::class, SettingsRow::class], version = 1, exportSchema = false)
abstract class PracticeDatabase : RoomDatabase() {
    abstract fun dao(): PracticeDao

    companion object {
        const val FILE_NAME = "practice.db"
    }
}
