package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SessionAnswer
import com.example.data.model.SessionRecord
import com.example.ui.components.OnAirBadge
import com.example.ui.components.ShareQuoteCardBottomSheet
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCharcoal
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.QuoteCardRenderer

@Composable
fun SessionSummaryScreen(
    session: SessionRecord?,
    isIncognitoSession: Boolean = false,
    onPickFavouriteAnswer: (sessionId: String, answerId: String) -> Unit,
    onBack: () -> Unit,
    onGoHome: () -> Unit
) {
    val context = LocalContext.current
    var cardShareAnswer by remember { mutableStateOf<SessionAnswer?>(null) }

    if (cardShareAnswer != null) {
        ShareQuoteCardBottomSheet(
            answer = cardShareAnswer!!,
            onDismiss = { cardShareAnswer = null }
        )
    }

    Scaffold(
        containerColor = StudioBlack,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (session == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Episode not found", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onGoHome) { Text("Back to Studio") }
                }
            } else {
                val favAnswer = session.answers.firstOrNull { it.id == session.favouriteAnswerId }
                    ?: session.answers.firstOrNull { !it.isSkipped && it.answerText.isNotBlank() }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header bar
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(StudioSurface)
                                    .testTag("summary_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                            }
                            OnAirBadge(
                                label = if (isIncognitoSession) "PRIVATE CUT" else "EPISODE CUT",
                                accentColor = StudioAmber,
                                pulsing = false
                            )
                            IconButton(
                                onClick = onGoHome,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(StudioSurface)
                                    .testTag("summary_home_button")
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = "Home", tint = TextPrimary)
                            }
                        }
                    }

                    // Recap Hero
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "That's a Wrap!",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${session.mode.title} • ${session.categorySummary} • ${session.language.displayName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    // Stats Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                value = "${session.answeredCount}",
                                label = "Answered",
                                accent = ElectricViolet,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = "${session.skippedCount}",
                                label = "Skipped",
                                accent = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = QuoteCardRenderer.formatDuration(session.durationSeconds),
                                label = "Duration",
                                accent = BroadcastCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Featured Mic Drop Quote Card
                    if (favAnswer != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.5.dp, StudioAmber.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF281322), StudioCharcoal)
                                        )
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = StudioAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "FAVOURITE ANSWER • MIC DROP PICK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudioAmber
                                        )
                                    }
                                    Text(
                                        text = favAnswer.questionText,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "“${favAnswer.answerText}”",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TextPrimary
                                    )
                                    Button(
                                        onClick = { cardShareAnswer = favAnswer },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("share_mic_drop_card_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = StudioAmber)
                                    ) {
                                        Icon(Icons.Rounded.Image, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Create Shareable Quote Card")
                                    }
                                }
                            }
                        }
                    }

                    // Share Entire Session Summary CTA
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    QuoteCardRenderer.shareSessionSummaryText(context, session)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("share_session_summary_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, StudioBorder)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = BroadcastCyan)
                                Spacer(Modifier.width(8.dp))
                                Text("Share Summary", color = TextPrimary)
                            }
                            Button(
                                onClick = onGoHome,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("summary_done_home_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                            ) {
                                Text("Back to Studio")
                            }
                        }
                    }

                    // Complete Answers Transcript
                    item {
                        Text(
                            text = "Complete Episode Answers",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }

                    itemsIndexed(session.answers, key = { _, ans -> ans.id }) { index, ans ->
                        val isFav = ans.id == session.favouriteAnswerId
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = StudioSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isFav) StudioAmber.copy(alpha = 0.65f) else StudioBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Q${index + 1} • ${ans.categoryName.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricViolet
                                    )
                                    if (!ans.isSkipped && ans.answerText.isNotBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            IconButton(
                                                onClick = { onPickFavouriteAnswer(session.id, ans.id) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                                    contentDescription = "Mark as favourite answer",
                                                    tint = if (isFav) StudioAmber else TextMuted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { cardShareAnswer = ans },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = "Share answer card",
                                                    tint = BroadcastCyan,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = ans.questionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )

                                if (ans.isSkipped || ans.answerText.isBlank()) {
                                    Text(
                                        text = "Skipped",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic,
                                        color = TextMuted
                                    )
                                } else {
                                    Text(
                                        text = ans.answerText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextSecondary
                                    )
                                }

                                if (!ans.followUpQuestion.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = StudioSurfaceElevated,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = StudioAmber,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Host Follow-Up",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = StudioAmber
                                                )
                                            }
                                            Text(
                                                text = ans.followUpQuestion,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary
                                            )
                                            if (!ans.followUpAnswer.isNullOrBlank()) {
                                                Text(
                                                    text = ans.followUpAnswer,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextSecondary
                                                )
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
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
