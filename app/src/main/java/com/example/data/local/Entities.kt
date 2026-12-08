package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val modeName: String,
    val categorySummary: String,
    val languageName: String,
    val totalQuestions: Int,
    val answeredCount: Int,
    val skippedCount: Int,
    val durationSeconds: Long,
    val favouriteAnswerId: String?,
    val createdAtMillis: Long
)

@Entity(
    tableName = "session_answers",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class AnswerEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val questionId: String,
    val categoryName: String,
    val questionText: String,
    val difficultyName: String,
    val answerText: String,
    val isSkipped: Boolean,
    val followUpQuestion: String?,
    val followUpAnswer: String?,
    val answeredAtMillis: Long
)

@Entity(tableName = "favourite_questions")
data class FavouriteQuestionEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val categoryName: String,
    val questionText: String,
    val difficultyName: String,
    val savedAtMillis: Long
)

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val accentColorHex: Long,
    val starterQuestionsCsv: String,
    val createdAtMillis: Long
)
