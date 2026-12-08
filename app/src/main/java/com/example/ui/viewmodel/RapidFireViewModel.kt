package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiInterviewService
import com.example.data.local.PreferencesRepository
import com.example.data.local.RapidFireDatabase
import com.example.data.local.RapidFireRepository
import com.example.data.model.AppLanguage
import com.example.data.model.Category
import com.example.data.model.FavouriteQuestion
import com.example.data.model.GameMode
import com.example.data.model.QuestionDifficulty
import com.example.data.model.QuestionItem
import com.example.data.model.SessionAnswer
import com.example.data.model.SessionRecord
import com.example.data.model.UserPreferences
import com.example.data.seed.CuratedQuestionBank
import com.example.util.HostTtsController
import com.example.util.VoiceInputController
import com.example.util.VoiceInputState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "RapidFireViewModel"

sealed interface AiLoadState {
    data object Idle : AiLoadState
    data object Loading : AiLoadState
    data class Error(val message: String) : AiLoadState
}

sealed interface FollowUpState {
    data object Idle : FollowUpState
    data object Loading : FollowUpState
    data class Ready(val question: String) : FollowUpState
    data class Error(val message: String) : FollowUpState
}

data class SessionConfig(
    val mode: GameMode = GameMode.QUICK_FIRE,
    val selectedCategoryIds: Set<String> = setOf("cricket_sports"),
    val questionCount: Int = 10,
    val difficulty: QuestionDifficulty = QuestionDifficulty.QUICK_FIRE,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val timerEnabled: Boolean = true,
    val timerSeconds: Int = 20,
    val useAiQuestions: Boolean = true,
    val isIncognito: Boolean = false
)

data class ActiveSessionUiState(
    val config: SessionConfig = SessionConfig(),
    val questions: List<QuestionItem> = emptyList(),
    val currentIndex: Int = 0,
    val answers: List<SessionAnswer> = emptyList(),
    val currentAnswerDraft: String = "",
    val followUpAnswerDraft: String = "",
    val followUpState: FollowUpState = FollowUpState.Idle,
    val timerRemainingSeconds: Int = 0,
    val isTimerExpired: Boolean = false,
    val showPodcastIntro: Boolean = false,
    val startedAtMillis: Long = 0L,
    val aiLoadState: AiLoadState = AiLoadState.Idle,
    val completedSession: SessionRecord? = null
) {
    val currentQuestion: QuestionItem?
        get() = questions.getOrNull(currentIndex)
}

class RapidFireViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RapidFireDatabase.getInstance(application)
    private val repository = RapidFireRepository(database)
    private val prefsRepository = PreferencesRepository(application)
    private val aiService = GeminiInterviewService()

    val voiceController = VoiceInputController(application)
    private val ttsController = HostTtsController(application)

    val voiceState: StateFlow<VoiceInputState> = voiceController.state

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val sessions: StateFlow<List<SessionRecord>> = repository.sessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favourites: StateFlow<List<FavouriteQuestion>> = repository.favouritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val customCategoriesWithQuestions = repository.customCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<Category>> = combine(
        customCategoriesWithQuestions,
        preferences
    ) { customPairs, prefs ->
        val combined = customPairs.map { it.first } + CuratedQuestionBank.builtInCategories
        combined.sortedByDescending { it.id in prefs.favouriteCategoryIds }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CuratedQuestionBank.builtInCategories
    )

    private val _sessionState = MutableStateFlow(ActiveSessionUiState())
    val sessionState: StateFlow<ActiveSessionUiState> = _sessionState.asStateFlow()

    private val _selectedSummarySession = MutableStateFlow<SessionRecord?>(null)
    val selectedSummarySession: StateFlow<SessionRecord?> = _selectedSummarySession.asStateFlow()

    private val recentlyAskedTexts = LinkedHashSet<String>()
    private var timerJob: Job? = null
    private var lastAttemptedConfig: SessionConfig? = null

    fun observeSessionById(sessionId: String) = repository.observeSession(sessionId)

    fun startSession(config: SessionConfig) {
        lastAttemptedConfig = config
        timerJob?.cancel()
        voiceController.stopListening()
        ttsController.stop()

        _sessionState.value = ActiveSessionUiState(
            config = config,
            showPodcastIntro = config.mode == GameMode.PODCAST_CHALLENGE,
            startedAtMillis = System.currentTimeMillis(),
            aiLoadState = if (config.useAiQuestions) AiLoadState.Loading else AiLoadState.Idle
        )

        if (config.useAiQuestions) {
            loadAiQuestions(config)
        } else {
            loadCuratedQuestions(config)
        }
    }

    fun retryAiSession() {
        val cfg = lastAttemptedConfig ?: return
        startSession(cfg)
    }

    fun fallbackToCuratedSession() {
        val cfg = (lastAttemptedConfig ?: return).copy(useAiQuestions = false)
        startSession(cfg)
    }

    fun startSingleFavouriteQuestion(fav: FavouriteQuestion) {
        val prefs = preferences.value
        val config = SessionConfig(
            mode = GameMode.QUICK_FIRE,
            selectedCategoryIds = setOf(fav.categoryId),
            questionCount = 1,
            difficulty = fav.difficulty,
            language = prefs.preferredLanguage,
            timerEnabled = false,
            timerSeconds = prefs.timerSecondsPerQuestion,
            useAiQuestions = false,
            isIncognito = prefs.incognitoMode
        )
        val item = QuestionItem(
            id = "fav_${fav.id}",
            categoryId = fav.categoryId,
            categoryName = fav.categoryName,
            text = fav.questionText,
            difficulty = fav.difficulty,
            isAiGenerated = false,
            language = prefs.preferredLanguage
        )
        timerJob?.cancel()
        _sessionState.value = ActiveSessionUiState(
            config = config,
            questions = listOf(item),
            currentIndex = 0,
            startedAtMillis = System.currentTimeMillis(),
            aiLoadState = AiLoadState.Idle
        )
    }

    private fun loadAiQuestions(config: SessionConfig) {
        viewModelScope.launch {
            _sessionState.value = _sessionState.value.copy(aiLoadState = AiLoadState.Loading)
            try {
                val availableCats = allCategories.value
                val targetCats = if (config.mode == GameMode.RANDOM_MIX || config.selectedCategoryIds.isEmpty()) {
                    val favCats = availableCats.filter { it.id in preferences.value.favouriteCategoryIds }
                    (favCats + availableCats).distinctBy { it.id }.take(6)
                } else {
                    availableCats.filter { it.id in config.selectedCategoryIds }
                        .ifEmpty { listOf(availableCats.first()) }
                }

                val generated = aiService.generateQuestions(
                    categories = targetCats,
                    count = config.questionCount,
                    difficulty = config.difficulty,
                    language = config.language,
                    avoidQuestions = recentlyAskedTexts.toList()
                )
                generated.forEach { recentlyAskedTexts.add(it.text) }

                _sessionState.value = _sessionState.value.copy(
                    questions = generated,
                    currentIndex = 0,
                    aiLoadState = AiLoadState.Idle,
                    startedAtMillis = System.currentTimeMillis()
                )
                onQuestionPresented(generated.firstOrNull())
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI question generation timed out", e)
                _sessionState.value = _sessionState.value.copy(
                    aiLoadState = AiLoadState.Error("Gemini Studio took too long to respond. Retry or play the curated deck.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI question generation failed", e)
                _sessionState.value = _sessionState.value.copy(
                    aiLoadState = AiLoadState.Error(
                        e.localizedMessage ?: "Couldn't reach Gemini AI Studio. Check connection or play offline."
                    )
                )
            }
        }
    }

    private fun loadCuratedQuestions(config: SessionConfig) {
        val customPool = customCategoriesWithQuestions.value
            .filter { (cat, _) ->
                config.selectedCategoryIds.isEmpty() || cat.id in config.selectedCategoryIds
            }
            .flatMap { it.second }

        val builtInPool = repository.getBuiltInQuestions(
            categoryIds = if (config.mode == GameMode.RANDOM_MIX) emptySet() else config.selectedCategoryIds,
            difficulty = config.difficulty
        )

        val combined = (customPool + builtInPool)
            .distinctBy { it.text }
            .filterNot { it.text in recentlyAskedTexts }
            .ifEmpty { (customPool + builtInPool).distinctBy { it.text } }
            .shuffled()
            .take(config.questionCount)

        combined.forEach { recentlyAskedTexts.add(it.text) }

        _sessionState.value = _sessionState.value.copy(
            questions = combined,
            currentIndex = 0,
            aiLoadState = AiLoadState.Idle,
            startedAtMillis = System.currentTimeMillis()
        )
        onQuestionPresented(combined.firstOrNull())
    }

    fun dismissPodcastIntro() {
        _sessionState.value = _sessionState.value.copy(showPodcastIntro = false)
        onQuestionPresented(_sessionState.value.currentQuestion)
    }

    private fun onQuestionPresented(question: QuestionItem?) {
        if (question == null) return
        val state = _sessionState.value
        if (state.showPodcastIntro) return

        startTimerIfNeeded(state.config)

        if (preferences.value.hostVoiceEnabled || state.config.mode == GameMode.PODCAST_CHALLENGE) {
            if (preferences.value.hostVoiceEnabled) {
                ttsController.speak(question.text, state.config.language.bcp47Tag)
            }
        }
    }

    private fun startTimerIfNeeded(config: SessionConfig) {
        timerJob?.cancel()
        if (!config.timerEnabled || !config.mode.supportsTimer) {
            _sessionState.value = _sessionState.value.copy(
                timerRemainingSeconds = 0,
                isTimerExpired = false
            )
            return
        }
        val duration = config.timerSeconds
        _sessionState.value = _sessionState.value.copy(
            timerRemainingSeconds = duration,
            isTimerExpired = false
        )
        timerJob = viewModelScope.launch {
            for (remaining in duration downTo 1) {
                _sessionState.value = _sessionState.value.copy(timerRemainingSeconds = remaining)
                delay(1000L)
            }
            _sessionState.value = _sessionState.value.copy(
                timerRemainingSeconds = 0,
                isTimerExpired = true
            )
        }
    }

    fun updateDraftAnswer(text: String) {
        _sessionState.value = _sessionState.value.copy(currentAnswerDraft = text)
    }

    fun updateFollowUpDraft(text: String) {
        _sessionState.value = _sessionState.value.copy(followUpAnswerDraft = text)
    }

    fun appendSpokenTextToMain(spoken: String) {
        val current = _sessionState.value.currentAnswerDraft.trim()
        val updated = if (current.isEmpty()) spoken else "$current $spoken"
        _sessionState.value = _sessionState.value.copy(currentAnswerDraft = updated)
    }

    fun appendSpokenTextToFollowUp(spoken: String) {
        val current = _sessionState.value.followUpAnswerDraft.trim()
        val updated = if (current.isEmpty()) spoken else "$current $spoken"
        _sessionState.value = _sessionState.value.copy(followUpAnswerDraft = updated)
    }

    fun requestAiFollowUp() {
        val state = _sessionState.value
        val question = state.currentQuestion ?: return
        val draft = state.currentAnswerDraft.trim()
        if (draft.isBlank()) return

        viewModelScope.launch {
            _sessionState.value = _sessionState.value.copy(followUpState = FollowUpState.Loading)
            try {
                val followUp = aiService.generateFollowUp(
                    questionText = question.text,
                    userAnswer = draft,
                    categoryName = question.categoryName,
                    language = state.config.language
                )
                _sessionState.value = _sessionState.value.copy(
                    followUpState = FollowUpState.Ready(followUp)
                )
                if (preferences.value.hostVoiceEnabled) {
                    ttsController.speak(followUp, state.config.language.bcp47Tag)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Follow-up timed out", e)
                _sessionState.value = _sessionState.value.copy(
                    followUpState = FollowUpState.Error("Host follow-up timed out. You can still move on!")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Follow-up failed", e)
                _sessionState.value = _sessionState.value.copy(
                    followUpState = FollowUpState.Error(
                        e.localizedMessage ?: "Couldn't generate follow-up right now."
                    )
                )
            }
        }
    }

    fun submitCurrentAndAdvance(onSessionComplete: (String) -> Unit) {
        val state = _sessionState.value
        val question = state.currentQuestion ?: return
        val mainText = state.currentAnswerDraft.trim()
        val followUpQ = (state.followUpState as? FollowUpState.Ready)?.question
        val followUpA = state.followUpAnswerDraft.trim().takeIf { it.isNotBlank() }

        val record = SessionAnswer(
            id = UUID.randomUUID().toString(),
            questionId = question.id,
            categoryName = question.categoryName,
            questionText = question.text,
            difficulty = question.difficulty,
            answerText = mainText,
            isSkipped = mainText.isBlank(),
            followUpQuestion = followUpQ,
            followUpAnswer = followUpA,
            answeredAtMillis = System.currentTimeMillis()
        )
        advanceWithAnswer(record, onSessionComplete)
    }

    fun skipCurrentAndAdvance(onSessionComplete: (String) -> Unit) {
        val state = _sessionState.value
        val question = state.currentQuestion ?: return
        val record = SessionAnswer(
            id = UUID.randomUUID().toString(),
            questionId = question.id,
            categoryName = question.categoryName,
            questionText = question.text,
            difficulty = question.difficulty,
            answerText = "",
            isSkipped = true,
            answeredAtMillis = System.currentTimeMillis()
        )
        advanceWithAnswer(record, onSessionComplete)
    }

    private fun advanceWithAnswer(
        answer: SessionAnswer,
        onSessionComplete: (String) -> Unit
    ) {
        timerJob?.cancel()
        voiceController.stopListening()
        ttsController.stop()

        val state = _sessionState.value
        val updatedAnswers = state.answers + answer
        val nextIndex = state.currentIndex + 1

        if (nextIndex < state.questions.size) {
            _sessionState.value = state.copy(
                answers = updatedAnswers,
                currentIndex = nextIndex,
                currentAnswerDraft = "",
                followUpAnswerDraft = "",
                followUpState = FollowUpState.Idle,
                isTimerExpired = false
            )
            onQuestionPresented(state.questions[nextIndex])
        } else {
            finalizeSession(state, updatedAnswers, onSessionComplete)
        }
    }

    fun endSessionEarly(onSessionComplete: (String) -> Unit) {
        val state = _sessionState.value
        timerJob?.cancel()
        voiceController.stopListening()
        ttsController.stop()
        if (state.answers.isEmpty() && state.currentAnswerDraft.isBlank()) {
            onSessionComplete("")
            return
        }
        val finalAnswers = if (state.currentAnswerDraft.isNotBlank() && state.currentQuestion != null) {
            val q = state.currentQuestion!!
            state.answers + SessionAnswer(
                id = UUID.randomUUID().toString(),
                questionId = q.id,
                categoryName = q.categoryName,
                questionText = q.text,
                difficulty = q.difficulty,
                answerText = state.currentAnswerDraft.trim(),
                isSkipped = false,
                followUpQuestion = (state.followUpState as? FollowUpState.Ready)?.question,
                followUpAnswer = state.followUpAnswerDraft.trim().takeIf { it.isNotBlank() }
            )
        } else {
            state.answers
        }
        finalizeSession(state, finalAnswers, onSessionComplete)
    }

    private fun finalizeSession(
        state: ActiveSessionUiState,
        finalAnswers: List<SessionAnswer>,
        onSessionComplete: (String) -> Unit
    ) {
        val durationSec = ((System.currentTimeMillis() - state.startedAtMillis) / 1000L).coerceAtLeast(1L)
        val answered = finalAnswers.count { !it.isSkipped && it.answerText.isNotBlank() }
        val skipped = finalAnswers.count { it.isSkipped }
        val categoriesSummary = finalAnswers.map { it.categoryName }.distinct().let { cats ->
            when {
                cats.isEmpty() -> "RapidFire Mix"
                cats.size == 1 -> cats.first()
                else -> "${cats.first()} +${cats.size - 1} more"
            }
        }
        val defaultFavAnswer = finalAnswers.firstOrNull { !it.isSkipped && it.answerText.isNotBlank() }?.id

        val sessionRecord = SessionRecord(
            id = UUID.randomUUID().toString(),
            mode = state.config.mode,
            categorySummary = categoriesSummary,
            language = state.config.language,
            totalQuestions = finalAnswers.size,
            answeredCount = answered,
            skippedCount = skipped,
            durationSeconds = durationSec,
            favouriteAnswerId = defaultFavAnswer,
            createdAtMillis = System.currentTimeMillis(),
            answers = finalAnswers
        )

        _selectedSummarySession.value = sessionRecord
        _sessionState.value = state.copy(
            answers = finalAnswers,
            completedSession = sessionRecord
        )

        viewModelScope.launch {
            if (!state.config.isIncognito) {
                repository.saveSession(sessionRecord)
            }
            onSessionComplete(sessionRecord.id)
        }
    }

    fun selectSummarySession(record: SessionRecord) {
        _selectedSummarySession.value = record
    }

    fun setFavouriteAnswer(sessionId: String, answerId: String) {
        val current = _selectedSummarySession.value
        if (current != null && current.id == sessionId) {
            _selectedSummarySession.value = current.copy(favouriteAnswerId = answerId)
        }
        viewModelScope.launch {
            repository.setFavouriteAnswer(sessionId, answerId)
        }
    }

    fun toggleFavouriteQuestion(question: QuestionItem, currentlyFavourite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavouriteQuestion(question, currentlyFavourite)
        }
    }

    fun removeFavouriteById(id: String) {
        viewModelScope.launch {
            repository.removeFavouriteById(id)
        }
    }

    fun createCustomCategory(
        name: String,
        subtitle: String,
        accentColorHex: Long,
        starterQuestions: List<String>
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCustomCategory(name, subtitle, accentColorHex, starterQuestions)
        }
    }

    fun deleteCustomCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCustomCategory(categoryId)
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllSessions()
        }
    }

    fun clearAllFavourites() {
        viewModelScope.launch {
            repository.clearAllFavourites()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(language) }
    }

    fun setDefaultQuestionCount(count: Int) {
        viewModelScope.launch { prefsRepository.setDefaultQuestionCount(count) }
    }

    fun setTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setTimerEnabled(enabled) }
    }

    fun setTimerSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepository.setTimerSeconds(seconds) }
    }

    fun setUseAiQuestions(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setUseAiQuestions(enabled) }
    }

    fun setHostVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setHostVoiceEnabled(enabled)
            if (!enabled) ttsController.stop()
        }
    }

    fun setIncognitoMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setIncognitoMode(enabled) }
    }

    fun setMaskHistoryAnswers(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setMaskHistoryAnswers(enabled) }
    }

    fun toggleFavouriteCategory(categoryId: String) {
        viewModelScope.launch { prefsRepository.toggleFavouriteCategory(categoryId) }
    }

    fun speakText(text: String, languageTag: String) {
        ttsController.speak(text, languageTag)
    }

    fun stopSpeaking() {
        ttsController.stop()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        voiceController.destroyRecognizer()
        ttsController.shutdown()
    }
}
