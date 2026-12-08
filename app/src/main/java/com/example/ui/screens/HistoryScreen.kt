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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SessionRecord
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.QuoteCardRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    sessions: List<SessionRecord>,
    maskAnswers: Boolean,
    onToggleMaskAnswers: (Boolean) -> Unit,
    onOpenSession: (SessionRecord) -> Unit,
    onDeleteSession: (String) -> Unit,
    onBack: () -> Unit
) {
    val dateFormatter = SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault())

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(StudioSurface)
                                .testTag("history_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Column {
                            Text("My Previous Sessions", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text("Tap any episode to revisit or share", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }

                    IconButton(
                        onClick = { onToggleMaskAnswers(!maskAnswers) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(StudioSurface)
                            .testTag("history_privacy_mask_button")
                    ) {
                        Icon(
                            imageVector = if (maskAnswers) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle privacy answer mask",
                            tint = if (maskAnswers) StudioAmber else BroadcastCyan
                        )
                    }
                }

                if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.History,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "No Recorded Episodes Yet",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Complete a Quick Fire, Deep Dive, or Podcast Challenge session and your personal answers will appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            val previewAnswer = session.answers.firstOrNull { !it.isSkipped && it.answerText.isNotBlank() }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onOpenSession(session) }
                                    .testTag("history_session_${session.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${session.mode.title.uppercase()} • ${session.language.displayName.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricViolet
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = dateFormatter.format(Date(session.createdAtMillis)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                            IconButton(
                                                onClick = { onDeleteSession(session.id) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete session",
                                                    tint = TextMuted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = session.categorySummary,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )

                                    if (previewAnswer != null) {
                                        Text(
                                            text = if (maskAnswers) {
                                                "Answer hidden for privacy — tap episode to reveal"
                                            } else {
                                                "“${previewAnswer.answerText}”"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (maskAnswers) TextMuted else TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(Modifier.height(2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text(
                                            text = "${session.answeredCount}/${session.totalQuestions} answered",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BroadcastCyan
                                        )
                                        Text(
                                            text = QuoteCardRenderer.formatDuration(session.durationSeconds),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StudioAmber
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
