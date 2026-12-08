package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.QuestionDifficulty
import com.example.data.model.QuestionItem
import com.example.ui.components.OnAirBadge
import com.example.ui.components.StudioWaveform
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.OnAirRed
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCharcoal
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ActiveSessionUiState
import com.example.ui.viewmodel.AiLoadState
import com.example.ui.viewmodel.FollowUpState
import com.example.util.VoiceInputState

@Composable
fun InterviewScreen(
    state: ActiveSessionUiState,
    voiceState: VoiceInputState,
    favouriteQuestionTexts: Set<String>,
    onUpdateDraft: (String) -> Unit,
    onUpdateFollowUpDraft: (String) -> Unit,
    onStartVoiceForMain: () -> Unit,
    onStartVoiceForFollowUp: () -> Unit,
    onStopVoice: () -> Unit,
    onClearVoiceError: () -> Unit,
    onRequestFollowUp: () -> Unit,
    onToggleFavouriteQuestion: (QuestionItem, Boolean) -> Unit,
    onSkipQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onDismissPodcastIntro: () -> Unit,
    onRetryAi: () -> Unit,
    onFallbackOffline: () -> Unit,
    onSpeakQuestion: (String) -> Unit,
    onExitSession: () -> Unit
) {
    val context = LocalContext.current
    var showExitConfirm by remember { mutableStateOf(false) }
    var pendingVoiceTarget by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingVoiceTarget == "followup") onStartVoiceForFollowUp()
            else onStartVoiceForMain()
        }
        pendingVoiceTarget = null
    }

    fun triggerVoice(target: String) {
        if (voiceState.isListening) {
            onStopVoice()
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            if (target == "followup") onStartVoiceForFollowUp() else onStartVoiceForMain()
        } else {
            pendingVoiceTarget = target
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    BackHandler {
        showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Leave Studio?", color = TextPrimary) },
            text = {
                Text(
                    if (state.answers.isNotEmpty()) {
                        "Wrap up the episode now and view your summary, or keep answering?"
                    } else {
                        "Exit this RapidFire session and return to the studio home?"
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitSession()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Text(if (state.answers.isNotEmpty()) "Wrap & Summarize" else "Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Stay Live", color = TextSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = StudioBlack,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF120C22),
                            StudioBlack,
                            StudioBlack
                        )
                    )
                )
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Studio Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showExitConfirm = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(StudioSurface)
                            .testTag("interview_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "End session", tint = TextPrimary)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OnAirBadge(
                            label = if (state.config.mode == GameMode.PODCAST_CHALLENGE) "PODCAST ON AIR" else state.config.mode.title.uppercase(),
                            accentColor = if (state.config.mode == GameMode.PODCAST_CHALLENGE) OnAirRed else ElectricViolet,
                            pulsing = true
                        )
                        if (state.questions.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder)
                            ) {
                                Text(
                                    text = "${state.currentIndex + 1} / ${state.questions.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    val currentQ = state.currentQuestion
                    val isFav = currentQ != null && currentQ.text in favouriteQuestionTexts
                    IconButton(
                        onClick = {
                            if (currentQ != null) onToggleFavouriteQuestion(currentQ, isFav)
                        },
                        enabled = currentQ != null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(StudioSurface)
                            .testTag("interview_favourite_button")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save to favourite questions",
                            tint = if (isFav) StudioAmber else TextSecondary
                        )
                    }
                }

                // Body Content
                when (val loadState = state.aiLoadState) {
                    AiLoadState.Loading -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                CircularProgressIndicator(color = ElectricViolet)
                                StudioWaveform(isActive = true, accentColor = ElectricViolet, barCount = 16)
                                Text(
                                    text = "Setting up your studio mic...",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Gemini is crafting fresh, unscripted questions in ${state.config.language.displayName}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    is AiLoadState.Error -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = StudioSurface,
                                border = BorderStroke(1.dp, OnAirRed.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "Studio Signal Interrupted",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = loadState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = onRetryAi,
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("retry_ai_button")
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Retry AI")
                                        }
                                        OutlinedButton(
                                            onClick = onFallbackOffline,
                                            border = BorderStroke(1.dp, StudioBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("play_curated_fallback_button")
                                        ) {
                                            Text("Curated Deck", color = TextPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AiLoadState.Idle -> {
                        if (state.showPodcastIntro) {
                            PodcastChallengeIntro(
                                categoryLabel = state.questions.firstOrNull()?.categoryName ?: "Studio Mix",
                                questionCount = state.questions.size,
                                onStartInterview = onDismissPodcastIntro,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (state.currentQuestion != null) {
                            val question = state.currentQuestion!!
                            val isDeepDive = state.config.mode == GameMode.DEEP_DIVE ||
                                question.difficulty == QuestionDifficulty.DEEP_DIVE

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Optional countdown bar
                                if (state.config.timerEnabled && state.config.mode.supportsTimer) {
                                    val progress by animateFloatAsState(
                                        targetValue = state.timerRemainingSeconds.toFloat() /
                                            state.config.timerSeconds.coerceAtLeast(1),
                                        label = "timer_progress"
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (state.isTimerExpired) {
                                                    "Time's up — take your moment or skip"
                                                } else {
                                                    "Rapid Pace Cue"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (state.isTimerExpired) StudioAmber else TextMuted
                                            )
                                            Text(
                                                text = "${state.timerRemainingSeconds}s",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (state.timerRemainingSeconds <= 5) StudioAmber else BroadcastCyan
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(CircleShape),
                                            color = if (state.timerRemainingSeconds <= 5) StudioAmber else ElectricViolet,
                                            trackColor = StudioSurfaceElevated
                                        )
                                    }
                                }

                                // Animated Question Stage
                                AnimatedContent(
                                    targetState = question,
                                    transitionSpec = {
                                        (slideInHorizontally(
                                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            initialOffsetX = { it / 3 }
                                        ) + fadeIn()).togetherWith(
                                            slideOutHorizontally(
                                                targetOffsetX = { -it / 3 }
                                            ) + fadeOut()
                                        )
                                    },
                                    label = "question_transition"
                                ) { q ->
                                    Surface(
                                        shape = RoundedCornerShape(26.dp),
                                        color = StudioCharcoal,
                                        border = BorderStroke(1.dp, StudioBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(22.dp),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = ElectricViolet.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = q.categoryName.uppercase(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ElectricViolet,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (q.isAiGenerated) {
                                                        Icon(
                                                            Icons.Rounded.AutoAwesome,
                                                            contentDescription = "AI generated question",
                                                            tint = BroadcastCyan,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onSpeakQuestion(q.text) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.VolumeUp,
                                                            contentDescription = "Read question aloud",
                                                            tint = TextSecondary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Text(
                                                text = q.text,
                                                style = if (isDeepDive) {
                                                    MaterialTheme.typography.headlineMedium
                                                } else {
                                                    MaterialTheme.typography.displaySmall
                                                },
                                                color = TextPrimary,
                                                modifier = Modifier.testTag("active_question_text")
                                            )

                                            Text(
                                                text = "No right or wrong answer — share your real opinion.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }

                                // Voice Listening Feedback
                                AnimatedVisibility(visible = voiceState.isListening || voiceState.errorMessage != null) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (voiceState.errorMessage != null) {
                                            OnAirRed.copy(alpha = 0.15f)
                                        } else {
                                            BroadcastCyan.copy(alpha = 0.12f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (voiceState.errorMessage != null) OnAirRed.copy(alpha = 0.4f) else BroadcastCyan.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.GraphicEq,
                                                    contentDescription = null,
                                                    tint = if (voiceState.errorMessage != null) OnAirRed else BroadcastCyan
                                                )
                                                Text(
                                                    text = voiceState.errorMessage
                                                        ?: voiceState.partialText.ifBlank { "Listening to your voice..." },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextPrimary
                                                )
                                            }
                                            if (voiceState.errorMessage != null) {
                                                TextButton(onClick = onClearVoiceError) {
                                                    Text("Dismiss", color = TextSecondary)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Answer Input Field + Mic Button
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = state.currentAnswerDraft,
                                        onValueChange = onUpdateDraft,
                                        placeholder = {
                                            Text(
                                                text = if (isDeepDive) {
                                                    "Take your time... write or speak your full perspective"
                                                } else {
                                                    "Say or type your honest take..."
                                                },
                                                color = TextMuted
                                            )
                                        },
                                        minLines = if (isDeepDive) 6 else 3,
                                        maxLines = if (isDeepDive) 10 else 6,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("answer_input_field"),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = StudioSurface,
                                            unfocusedContainerColor = StudioSurface,
                                            focusedBorderColor = ElectricViolet,
                                            unfocusedBorderColor = StudioBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (voiceState.isListening) OnAirRed.copy(alpha = 0.2f) else StudioSurfaceElevated,
                                            border = BorderStroke(
                                                1.dp,
                                                if (voiceState.isListening) OnAirRed else StudioBorder
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { triggerVoice("main") }
                                                .testTag("voice_mic_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = when {
                                                        voiceState.isListening -> Icons.Rounded.Stop
                                                        !voiceState.isAvailable -> Icons.Rounded.MicOff
                                                        else -> Icons.Rounded.Mic
                                                    },
                                                    contentDescription = "Speak answer",
                                                    tint = if (voiceState.isListening) OnAirRed else BroadcastCyan,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = if (voiceState.isListening) "Stop Mic" else "Speak Answer",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = TextPrimary
                                                )
                                            }
                                        }

                                        if (state.currentAnswerDraft.isNotBlank() && state.followUpState is FollowUpState.Idle) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = StudioAmber.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, StudioAmber.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable(onClick = onRequestFollowUp)
                                                    .testTag("ask_host_followup_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = StudioAmber,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = "Host Follow-Up",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = StudioAmber
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Optional AI Host Follow-up Card
                                when (val fState = state.followUpState) {
                                    FollowUpState.Idle -> Unit
                                    FollowUpState.Loading -> {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = StudioSurfaceElevated,
                                            border = BorderStroke(1.dp, StudioAmber.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = StudioAmber
                                                )
                                                Text(
                                                    text = "Host is thinking of a follow-up...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                    is FollowUpState.Error -> {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = StudioSurfaceElevated,
                                            border = BorderStroke(1.dp, OnAirRed.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = fState.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                    is FollowUpState.Ready -> {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = StudioSurfaceElevated,
                                            border = BorderStroke(1.dp, StudioAmber.copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = StudioAmber,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "OPTIONAL HOST FOLLOW-UP",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = StudioAmber
                                                    )
                                                }
                                                Text(
                                                    text = fState.question,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextPrimary
                                                )
                                                OutlinedTextField(
                                                    value = state.followUpAnswerDraft,
                                                    onValueChange = onUpdateFollowUpDraft,
                                                    placeholder = {
                                                        Text("Reply to host (optional)...", color = TextMuted)
                                                    },
                                                    minLines = 2,
                                                    maxLines = 4,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("followup_answer_input"),
                                                    shape = RoundedCornerShape(14.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = StudioAmber,
                                                        unfocusedBorderColor = StudioBorder,
                                                        focusedTextColor = TextPrimary,
                                                        unfocusedTextColor = TextPrimary
                                                    )
                                                )
                                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                                    TextButton(
                                                        onClick = { triggerVoice("followup") },
                                                        modifier = Modifier.testTag("followup_voice_button")
                                                    ) {
                                                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Speak Follow-Up", color = BroadcastCyan)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Skip & Next Controls (visible when question is active)
                if (state.aiLoadState == AiLoadState.Idle && !state.showPodcastIntro && state.currentQuestion != null) {
                    val isLast = state.currentIndex >= state.questions.size - 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSkipQuestion,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("skip_question_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, StudioBorder)
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = TextSecondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Skip Question", color = TextSecondary)
                        }

                        Button(
                            onClick = onNextQuestion,
                            modifier = Modifier
                                .weight(1.35f)
                                .height(54.dp)
                                .testTag("next_question_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.currentAnswerDraft.isNotBlank()) ElectricViolet else StudioSurfaceElevated
                            )
                        ) {
                            Text(
                                text = when {
                                    isLast && state.currentAnswerDraft.isNotBlank() -> "Finish Episode"
                                    isLast -> "Skip & Finish"
                                    else -> "Next Question"
                                },
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodcastChallengeIntro(
    categoryLabel: String,
    questionCount: Int,
    onStartInterview: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = StudioCharcoal,
            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_host_mic_1796712913154),
                    contentDescription = "Podcast studio microphone",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                )
                OnAirBadge(label = "PODCAST CHALLENGE", accentColor = OnAirRed, pulsing = true)
                Text(
                    text = "Welcome to the Hot Seat",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Text(
                    text = "“Mic check, one two. Today we've got $questionCount rapid-fire prompts around $categoryLabel. Speak from the heart or type your thoughts — there are zero right or wrong answers here.”",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                StudioWaveform(isActive = true, accentColor = StudioAmber, barCount = 16)
                Text(
                    text = "ORIGINAL CONCEPT & DESIGN BY ANANDA",
                    style = MaterialTheme.typography.labelSmall,
                    color = BroadcastCyan
                )
                Button(
                    onClick = onStartInterview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("podcast_intro_begin_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("I'm Ready — Roll Tape")
                }
            }
        }
    }
}
