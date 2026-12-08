package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.QuestionDifficulty
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rapidfire_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("preferred_language")
        val DEFAULT_COUNT = intPreferencesKey("default_question_count")
        val DEFAULT_DIFFICULTY = stringPreferencesKey("default_difficulty")
        val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val USE_AI_QUESTIONS = booleanPreferencesKey("use_ai_questions")
        val HOST_VOICE_ENABLED = booleanPreferencesKey("host_voice_enabled")
        val INCOGNITO_MODE = booleanPreferencesKey("incognito_mode")
        val MASK_HISTORY_ANSWERS = booleanPreferencesKey("mask_history_answers")
        val FAVOURITE_CATEGORY_IDS = stringSetPreferencesKey("favourite_category_ids")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            preferredLanguage = prefs[Keys.LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ENGLISH,
            defaultQuestionCount = prefs[Keys.DEFAULT_COUNT] ?: 10,
            defaultDifficulty = prefs[Keys.DEFAULT_DIFFICULTY]
                ?.let { runCatching { QuestionDifficulty.valueOf(it) }.getOrNull() }
                ?: QuestionDifficulty.QUICK_FIRE,
            timerEnabled = prefs[Keys.TIMER_ENABLED] ?: true,
            timerSecondsPerQuestion = prefs[Keys.TIMER_SECONDS] ?: 20,
            useAiQuestions = prefs[Keys.USE_AI_QUESTIONS] ?: true,
            hostVoiceEnabled = prefs[Keys.HOST_VOICE_ENABLED] ?: false,
            incognitoMode = prefs[Keys.INCOGNITO_MODE] ?: false,
            maskHistoryAnswers = prefs[Keys.MASK_HISTORY_ANSWERS] ?: false,
            favouriteCategoryIds = prefs[Keys.FAVOURITE_CATEGORY_IDS] ?: emptySet()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setDefaultQuestionCount(count: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_COUNT] = count }
    }

    suspend fun setDefaultDifficulty(difficulty: QuestionDifficulty) {
        context.dataStore.edit { it[Keys.DEFAULT_DIFFICULTY] = difficulty.name }
    }

    suspend fun setTimerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TIMER_ENABLED] = enabled }
    }

    suspend fun setTimerSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.TIMER_SECONDS] = seconds }
    }

    suspend fun setUseAiQuestions(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_AI_QUESTIONS] = enabled }
    }

    suspend fun setHostVoiceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HOST_VOICE_ENABLED] = enabled }
    }

    suspend fun setIncognitoMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INCOGNITO_MODE] = enabled }
    }

    suspend fun setMaskHistoryAnswers(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASK_HISTORY_ANSWERS] = enabled }
    }

    suspend fun toggleFavouriteCategory(categoryId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVOURITE_CATEGORY_IDS] ?: emptySet()
            prefs[Keys.FAVOURITE_CATEGORY_IDS] = if (categoryId in current) {
                current - categoryId
            } else {
                current + categoryId
            }
        }
    }
}
