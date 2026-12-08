package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class SessionWithAnswers(
    @Embedded val session: SessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val answers: List<AnswerEntity>
)

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM sessions ORDER BY createdAtMillis DESC")
    fun observeAllSessions(): Flow<List<SessionWithAnswers>>

    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :sessionId LIMIT 1")
    fun observeSession(sessionId: String): Flow<SessionWithAnswers?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<AnswerEntity>)

    @Query("UPDATE sessions SET favouriteAnswerId = :answerId WHERE id = :sessionId")
    suspend fun updateFavouriteAnswer(sessionId: String, answerId: String?)

    @Query("DELETE FROM sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM sessions")
    suspend fun deleteAllSessions()
}

@Dao
interface FavouriteQuestionDao {
    @Query("SELECT * FROM favourite_questions ORDER BY savedAtMillis DESC")
    fun observeFavourites(): Flow<List<FavouriteQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavourite(item: FavouriteQuestionEntity)

    @Query("DELETE FROM favourite_questions WHERE questionText = :questionText")
    suspend fun deleteByQuestionText(questionText: String)

    @Query("DELETE FROM favourite_questions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM favourite_questions")
    suspend fun deleteAll()
}

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY createdAtMillis DESC")
    fun observeCustomCategories(): Flow<List<CustomCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomCategory(category: CustomCategoryEntity)

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteCustomCategory(id: String)
}
