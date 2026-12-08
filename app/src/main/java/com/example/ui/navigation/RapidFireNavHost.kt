package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.model.GameMode
import com.example.data.model.QuestionDifficulty
import com.example.ui.components.CreateCustomCategoryDialog
import com.example.ui.components.SessionSetupBottomSheet
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InterviewScreen
import com.example.ui.screens.SessionSummaryScreen
import com.example.ui.screens.SettingsPrivacyScreen
import com.example.ui.viewmodel.RapidFireViewModel
import com.example.ui.viewmodel.SessionConfig

object Routes {
    const val HOME = "home"
    const val INTERVIEW = "interview"
    const val SUMMARY = "summary"
    const val HISTORY = "history"
    const val FAVOURITES = "favourites"
    const val SETTINGS = "settings"
}

@Composable
fun RapidFireNavHost(
    viewModel: RapidFireViewModel = viewModel()
) {
    val navController = rememberNavController()

    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val summarySession by viewModel.selectedSummarySession.collectAsStateWithLifecycle()

    var setupSheetMode by remember { mutableStateOf<GameMode?>(null) }
    var setupSheetCategoryId by remember { mutableStateOf<String?>(null) }
    var showCreateCustomCategoryDialog by remember { mutableStateOf(false) }

    val favouriteTexts = remember(favourites) {
        favourites.map { it.questionText }.toSet()
    }

    if (showCreateCustomCategoryDialog) {
        CreateCustomCategoryDialog(
            onDismiss = { showCreateCustomCategoryDialog = false },
            onCreate = { name, subtitle, colorHex, starterQuestions ->
                viewModel.createCustomCategory(name, subtitle, colorHex, starterQuestions)
                showCreateCustomCategoryDialog = false
            }
        )
    }

    if (setupSheetMode != null) {
        SessionSetupBottomSheet(
            initialMode = setupSheetMode!!,
            initialCategoryId = setupSheetCategoryId,
            categories = categories,
            preferences = preferences,
            onToggleFavouriteCategory = { viewModel.toggleFavouriteCategory(it) },
            onOpenCreateCustomCategory = { showCreateCustomCategoryDialog = true },
            onStartSession = { config ->
                setupSheetMode = null
                setupSheetCategoryId = null
                viewModel.startSession(config)
                navController.navigate(Routes.INTERVIEW)
            },
            onDismiss = {
                setupSheetMode = null
                setupSheetCategoryId = null
            }
        )
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                categories = categories,
                preferences = preferences,
                sessionCount = sessions.size,
                favouriteCount = favourites.size,
                onStartRapidFire = {
                    val favCat = categories.firstOrNull { it.id in preferences.favouriteCategoryIds }
                        ?: categories.firstOrNull()
                    viewModel.startSession(
                        SessionConfig(
                            mode = GameMode.QUICK_FIRE,
                            selectedCategoryIds = if (favCat != null) setOf(favCat.id) else emptySet(),
                            questionCount = preferences.defaultQuestionCount,
                            difficulty = QuestionDifficulty.QUICK_FIRE,
                            language = preferences.preferredLanguage,
                            timerEnabled = preferences.timerEnabled,
                            timerSeconds = preferences.timerSecondsPerQuestion,
                            useAiQuestions = preferences.useAiQuestions,
                            isIncognito = preferences.incognitoMode
                        )
                    )
                    navController.navigate(Routes.INTERVIEW)
                },
                onOpenModeSetup = { mode ->
                    setupSheetCategoryId = null
                    setupSheetMode = mode
                },
                onSelectCategory = { category ->
                    setupSheetCategoryId = category.id
                    setupSheetMode = GameMode.QUICK_FIRE
                },
                onToggleFavouriteCategory = { viewModel.toggleFavouriteCategory(it) },
                onDeleteCustomCategory = { viewModel.deleteCustomCategory(it) },
                onOpenCreateCustomCategory = { showCreateCustomCategoryDialog = true },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenFavourites = { navController.navigate(Routes.FAVOURITES) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.INTERVIEW) {
            InterviewScreen(
                state = sessionState,
                voiceState = voiceState,
                favouriteQuestionTexts = favouriteTexts,
                onUpdateDraft = viewModel::updateDraftAnswer,
                onUpdateFollowUpDraft = viewModel::updateFollowUpDraft,
                onStartVoiceForMain = {
                    viewModel.voiceController.startListening(sessionState.config.language.bcp47Tag) { spoken ->
                        viewModel.appendSpokenTextToMain(spoken)
                    }
                },
                onStartVoiceForFollowUp = {
                    viewModel.voiceController.startListening(sessionState.config.language.bcp47Tag) { spoken ->
                        viewModel.appendSpokenTextToFollowUp(spoken)
                    }
                },
                onStopVoice = { viewModel.voiceController.stopListening() },
                onClearVoiceError = { viewModel.voiceController.clearError() },
                onRequestFollowUp = viewModel::requestAiFollowUp,
                onToggleFavouriteQuestion = viewModel::toggleFavouriteQuestion,
                onSkipQuestion = {
                    viewModel.skipCurrentAndAdvance { completedId ->
                        if (completedId.isNotEmpty()) {
                            navController.navigate(Routes.SUMMARY) {
                                popUpTo(Routes.INTERVIEW) { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                },
                onNextQuestion = {
                    viewModel.submitCurrentAndAdvance { completedId ->
                        if (completedId.isNotEmpty()) {
                            navController.navigate(Routes.SUMMARY) {
                                popUpTo(Routes.INTERVIEW) { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                },
                onDismissPodcastIntro = viewModel::dismissPodcastIntro,
                onRetryAi = viewModel::retryAiSession,
                onFallbackOffline = viewModel::fallbackToCuratedSession,
                onSpeakQuestion = { text ->
                    viewModel.speakText(text, sessionState.config.language.bcp47Tag)
                },
                onExitSession = {
                    viewModel.endSessionEarly { completedId ->
                        if (completedId.isNotEmpty()) {
                            navController.navigate(Routes.SUMMARY) {
                                popUpTo(Routes.INTERVIEW) { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                }
            )
        }

        composable(Routes.SUMMARY) {
            SessionSummaryScreen(
                session = summarySession,
                isIncognitoSession = sessionState.config.isIncognito &&
                    summarySession?.id == sessionState.completedSession?.id,
                onPickFavouriteAnswer = viewModel::setFavouriteAnswer,
                onBack = { navController.popBackStack() },
                onGoHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                sessions = sessions,
                maskAnswers = preferences.maskHistoryAnswers,
                onToggleMaskAnswers = viewModel::setMaskHistoryAnswers,
                onOpenSession = { record ->
                    viewModel.selectSummarySession(record)
                    navController.navigate(Routes.SUMMARY)
                },
                onDeleteSession = viewModel::deleteSession,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                favourites = favourites,
                onAnswerNow = { fav ->
                    viewModel.startSingleFavouriteQuestion(fav)
                    navController.navigate(Routes.INTERVIEW)
                },
                onRemoveFavourite = viewModel::removeFavouriteById,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsPrivacyScreen(
                preferences = preferences,
                onSetLanguage = viewModel::setLanguage,
                onSetDefaultCount = viewModel::setDefaultQuestionCount,
                onSetTimerEnabled = viewModel::setTimerEnabled,
                onSetTimerSeconds = viewModel::setTimerSeconds,
                onSetUseAiQuestions = viewModel::setUseAiQuestions,
                onSetHostVoice = viewModel::setHostVoiceEnabled,
                onSetIncognito = viewModel::setIncognitoMode,
                onSetMaskHistory = viewModel::setMaskHistoryAnswers,
                onClearHistory = viewModel::clearAllHistory,
                onClearFavourites = viewModel::clearAllFavourites,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
