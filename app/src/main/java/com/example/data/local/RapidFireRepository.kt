package com.example.data.local

import com.example.data.model.AppLanguage
import com.example.data.model.Category
import com.example.data.model.FavouriteQuestion
import com.example.data.model.GameMode
import com.example.data.model.QuestionDifficulty
import com.example.data.model.QuestionItem
import com.example.data.model.SessionAnswer
import com.example.data.model.SessionRecord
import com.example.data.seed.CuratedQuestionBank
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class RapidFireRepository(
    private val database: RapidFireDatabase
) {
    private val sessionDao = database.sessionDao()
    private val favouriteDao = database.favouriteQuestionDao()
    private val customCategoryDao = database.customCategoryDao()

    val sessionsFlow: Flow<List<SessionRecord>> = sessionDao.observeAllSessions().map { list ->
        list.map { it.toDomain() }
    }

    fun observeSession(sessionId: String): Flow<SessionRecord?> =
        sessionDao.observeSession(sessionId).map { it?.toDomain() }

    val favouritesFlow: Flow<List<FavouriteQuestion>> = favouriteDao.observeFavourites().map { list ->
        list.map {
            FavouriteQuestion(
                id = it.id,
                categoryId = it.categoryId,
                categoryName = it.categoryName,
                questionText = it.questionText,
                difficulty = runCatching { QuestionDifficulty.valueOf(it.difficultyName) }
                    .getOrDefault(QuestionDifficulty.QUICK_FIRE),
                savedAtMillis = it.savedAtMillis
            )
        }
    }

    val customCategoriesFlow: Flow<List<Pair<Category, List<QuestionItem>>>> =
        customCategoryDao.observeCustomCategories().map { list ->
            list.map { entity ->
                val cat = Category(
                    id = entity.id,
                    name = entity.name,
                    subtitle = entity.subtitle,
                    iconKey = "auto_awesome",
                    accentColorHex = entity.accentColorHex,
                    isCustom = true
                )
                val starterQuestions = entity.starterQuestionsCsv
                    .split("\n")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .mapIndexed { idx, text ->
                        QuestionItem(
                            id = "${entity.id}_q_$idx",
                            categoryId = entity.id,
                            categoryName = entity.name,
                            text = text,
                            difficulty = QuestionDifficulty.QUICK_FIRE,
                            isAiGenerated = false
                        )
                    }
                cat to starterQuestions
            }
        }

    suspend fun saveSession(record: SessionRecord) {
        val entity = SessionEntity(
            id = record.id,
            modeName = record.mode.name,
            categorySummary = record.categorySummary,
            languageName = record.language.name,
            totalQuestions = record.totalQuestions,
            answeredCount = record.answeredCount,
            skippedCount = record.skippedCount,
            durationSeconds = record.durationSeconds,
            favouriteAnswerId = record.favouriteAnswerId,
            createdAtMillis = record.createdAtMillis
        )
        val answerEntities = record.answers.map { ans ->
            AnswerEntity(
                id = ans.id,
                sessionId = record.id,
                questionId = ans.questionId,
                categoryName = ans.categoryName,
                questionText = ans.questionText,
                difficultyName = ans.difficulty.name,
                answerText = ans.answerText,
                isSkipped = ans.isSkipped,
                followUpQuestion = ans.followUpQuestion,
                followUpAnswer = ans.followUpAnswer,
                answeredAtMillis = ans.answeredAtMillis
            )
        }
        sessionDao.insertSession(entity)
        sessionDao.insertAnswers(answerEntities)
    }

    suspend fun setFavouriteAnswer(sessionId: String, answerId: String?) {
        sessionDao.updateFavouriteAnswer(sessionId, answerId)
    }

    suspend fun deleteSession(sessionId: String) {
        sessionDao.deleteSession(sessionId)
    }

    suspend fun clearAllSessions() {
        sessionDao.deleteAllSessions()
    }

    suspend fun toggleFavouriteQuestion(question: QuestionItem, currentlyFavourite: Boolean) {
        if (currentlyFavourite) {
            favouriteDao.deleteByQuestionText(question.text)
        } else {
            favouriteDao.insertFavourite(
                FavouriteQuestionEntity(
                    id = UUID.randomUUID().toString(),
                    categoryId = question.categoryId,
                    categoryName = question.categoryName,
                    questionText = question.questionTextOrText(),
                    difficultyName = question.difficulty.name,
                    savedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFavouriteById(id: String) {
        favouriteDao.deleteById(id)
    }

    suspend fun clearAllFavourites() {
        favouriteDao.deleteAll()
    }

    suspend fun createCustomCategory(
        name: String,
        subtitle: String,
        accentColorHex: Long,
        starterQuestions: List<String>
    ): Category {
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val cleanQuestions = starterQuestions.map { it.trim() }.filter { it.isNotBlank() }
        val entity = CustomCategoryEntity(
            id = id,
            name = name.trim(),
            subtitle = subtitle.trim().ifBlank { "Personal custom RapidFire deck" },
            accentColorHex = accentColorHex,
            starterQuestionsCsv = cleanQuestions.joinToString("\n"),
            createdAtMillis = System.currentTimeMillis()
        )
        customCategoryDao.insertCustomCategory(entity)
        return Category(
            id = id,
            name = entity.name,
            subtitle = entity.subtitle,
            iconKey = "auto_awesome",
            accentColorHex = accentColorHex,
            isCustom = true
        )
    }

    suspend fun deleteCustomCategory(categoryId: String) {
        customCategoryDao.deleteCustomCategory(categoryId)
    }

    fun getBuiltInQuestions(
        categoryIds: Set<String>,
        difficulty: QuestionDifficulty
    ): List<QuestionItem> {
        val pool = if (categoryIds.isEmpty()) {
            CuratedQuestionBank.allQuestions
        } else {
            CuratedQuestionBank.allQuestions.filter { it.categoryId in categoryIds }
        }
        return when (difficulty) {
            QuestionDifficulty.MIXED -> pool
            else -> pool.filter { it.difficulty == difficulty }.ifEmpty { pool }
        }
    }

    private fun QuestionItem.questionTextOrText(): String = text

    private fun SessionWithAnswers.toDomain(): SessionRecord {
        return SessionRecord(
            id = session.id,
            mode = runCatching { GameMode.valueOf(session.modeName) }.getOrDefault(GameMode.QUICK_FIRE),
            categorySummary = session.categorySummary,
            language = runCatching { AppLanguage.valueOf(session.languageName) }.getOrDefault(AppLanguage.ENGLISH),
            totalQuestions = session.totalQuestions,
            answeredCount = session.answeredCount,
            skippedCount = session.skippedCount,
            durationSeconds = session.durationSeconds,
            favouriteAnswerId = session.favouriteAnswerId,
            createdAtMillis = session.createdAtMillis,
            answers = answers.sortedBy { it.answeredAtMillis }.map { ans ->
                SessionAnswer(
                    id = ans.id,
                    questionId = ans.questionId,
                    categoryName = ans.categoryName,
                    questionText = ans.questionText,
                    difficulty = runCatching { QuestionDifficulty.valueOf(ans.difficultyName) }
                        .getOrDefault(QuestionDifficulty.QUICK_FIRE),
                    answerText = ans.answerText,
                    isSkipped = ans.isSkipped,
                    followUpQuestion = ans.followUpQuestion,
                    followUpAnswer = ans.followUpAnswer,
                    answeredAtMillis = ans.answeredAtMillis
                )
            }
        )
    }
}
