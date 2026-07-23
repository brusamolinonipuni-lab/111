package com.example.data.db

import androidx.room.*
import com.example.data.model.MistakeConverters
import com.example.data.model.MistakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes ORDER BY createdAt DESC")
    fun getAllMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE subject = :subject ORDER BY createdAt DESC")
    fun getMistakesBySubject(subject: String): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE id = :id LIMIT 1")
    suspend fun getMistakeById(id: Long): MistakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity): Long

    @Query("DELETE FROM mistakes WHERE id = :id")
    suspend fun deleteMistakeById(id: Long)

    @Query("DELETE FROM mistakes WHERE id IN (:ids)")
    suspend fun deleteMistakesByIds(ids: List<Long>)

    @Query("DELETE FROM mistakes")
    suspend fun clearAll()
}

@Database(entities = [MistakeEntity::class], version = 1, exportSchema = false)
@TypeConverters(MistakeConverters::class)
abstract class MistakeDatabase : RoomDatabase() {
    abstract fun mistakeDao(): MistakeDao

    companion object {
        @Volatile
        private var INSTANCE: MistakeDatabase? = null

        fun getDatabase(context: android.content.Context): MistakeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MistakeDatabase::class.java,
                    "mistake_master_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class MistakeRepository(private val mistakeDao: MistakeDao) {
    val allMistakes: Flow<List<MistakeEntity>> = mistakeDao.getAllMistakes()

    fun getMistakesBySubject(subject: String): Flow<List<MistakeEntity>> {
        return if (subject == "全部" || subject.isBlank()) {
            mistakeDao.getAllMistakes()
        } else {
            mistakeDao.getMistakesBySubject(subject)
        }
    }

    suspend fun getMistakeById(id: Long): MistakeEntity? = mistakeDao.getMistakeById(id)

    suspend fun insertMistake(mistake: MistakeEntity): Long = mistakeDao.insertMistake(mistake)

    suspend fun deleteMistake(id: Long) = mistakeDao.deleteMistakeById(id)

    suspend fun deleteMistakes(ids: List<Long>) = mistakeDao.deleteMistakesByIds(ids)
}
