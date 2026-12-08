package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class GameMode(
    val title: String,
    val subtitle: String,
    val defaultCount: Int,
    val supportsTimer: Boolean
) {
    QUICK_FIRE(
        title = "Quick Fire",
        subtitle = "Fast, spontaneous takes in seconds",
        defaultCount = 10,
        supportsTimer = true
    ),
    DEEP_DIVE(
        title = "Deep Dive",
        subtitle = "Unrushed, thoughtful personal reflections",
        defaultCount = 5,
        supportsTimer = false
    ),
    RANDOM_MIX(
        title = "Random Mix",
        subtitle = "Unpredictable blend across categories",
        defaultCount = 10,
        supportsTimer = true
    ),
    PODCAST_CHALLENGE(
        title = "Podcast Challenge",
        subtitle = "Live studio host interview & voice takes",
        defaultCount = 10,
        supportsTimer = false
    )
}

enum class QuestionDifficulty(val label: String) {
    QUICK_FIRE("Quick Fire"),
    DEEP_DIVE("Deep Dive"),
    MIXED("Mixed")
}

enum class AppLanguage(
    val displayName: String,
    val nativeLabel: String,
    val bcp47Tag: String
) {
    ENGLISH("English", "English", "en-IN"),
    HINDI("Hindi", "हिन्दी", "hi-IN"),
    ODIA("Odia", "ଓଡ଼ିଆ", "or-IN"),
    HINGLISH("Hinglish", "Hinglish", "en-IN")
}

enum class ShareCardTheme(
    val label: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val accentHex: Long,
    val badgeText: String
) {
    VIOLET_STUDIO("Violet Studio", 0xFF140D26, 0xFF07060B, 0xFF8B5CF6, "STUDIO CUT"),
    SOLAR_AMBER("Solar Amber", 0xFF24110B, 0xFF08060A, 0xFFFF6B2C, "HOT TAKE"),
    ELECTRIC_CYAN("Midnight Air", 0xFF091B24, 0xFF07060B, 0xFF22D3EE, "ON THE MIC")
}

data class Category(
    val id: String,
    val name: String,
    val subtitle: String,
    val iconKey: String,
    val accentColorHex: Long,
    val isCustom: Boolean = false
) {
    val accentColor: Color
        get() = Color(accentColorHex)
}

data class QuestionItem(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val text: String,
    val difficulty: QuestionDifficulty,
    val isAiGenerated: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH
)

data class SessionAnswer(
    val id: String,
    val questionId: String,
    val categoryName: String,
    val questionText: String,
    val difficulty: QuestionDifficulty,
    val answerText: String,
    val isSkipped: Boolean,
    val followUpQuestion: String? = null,
    val followUpAnswer: String? = null,
    val answeredAtMillis: Long = System.currentTimeMillis()
)

data class SessionRecord(
    val id: String,
    val mode: GameMode,
    val categorySummary: String,
    val language: AppLanguage,
    val totalQuestions: Int,
    val answeredCount: Int,
    val skippedCount: Int,
    val durationSeconds: Long,
    val favouriteAnswerId: String?,
    val createdAtMillis: Long,
    val answers: List<SessionAnswer>
)

data class FavouriteQuestion(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val questionText: String,
    val difficulty: QuestionDifficulty,
    val savedAtMillis: Long
)

data class UserPreferences(
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val defaultQuestionCount: Int = 10,
    val defaultDifficulty: QuestionDifficulty = QuestionDifficulty.QUICK_FIRE,
    val timerEnabled: Boolean = true,
    val timerSecondsPerQuestion: Int = 20,
    val useAiQuestions: Boolean = true,
    val hostVoiceEnabled: Boolean = false,
    val incognitoMode: Boolean = false,
    val maskHistoryAnswers: Boolean = false,
    val favouriteCategoryIds: Set<String> = emptySet()
)
