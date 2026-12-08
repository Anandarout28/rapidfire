package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.OnAirRed
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPrivacyScreen(
    preferences: UserPreferences,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDefaultCount: (Int) -> Unit,
    onSetTimerEnabled: (Boolean) -> Unit,
    onSetTimerSeconds: (Int) -> Unit,
    onSetUseAiQuestions: (Boolean) -> Unit,
    onSetHostVoice: (Boolean) -> Unit,
    onSetIncognito: (Boolean) -> Unit,
    onSetMaskHistory: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onClearFavourites: () -> Unit,
    onBack: () -> Unit
) {
    var confirmClearHistory by remember { mutableStateOf(false) }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Delete All Saved Sessions?", color = TextPrimary) },
            text = {
                Text(
                    "This permanently deletes all saved RapidFire session transcripts and answers stored on this device.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        confirmClearHistory = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OnAirRed)
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) {
                    Text("Cancel", color = TextSecondary)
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
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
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
                            .testTag("settings_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text("Studio & Privacy", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("Personalize your interview & protect your takes", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }

                // Language & Format
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Preferred Question Language", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = preferences.preferredLanguage == lang,
                                    onClick = { onSetLanguage(lang) },
                                    label = { Text("${lang.displayName} (${lang.nativeLabel})") },
                                    modifier = Modifier.testTag("settings_lang_${lang.name.lowercase()}")
                                )
                            }
                        }

                        Text("Default Question Count", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30).forEach { count ->
                                FilterChip(
                                    selected = preferences.defaultQuestionCount == count,
                                    onClick = { onSetDefaultCount(count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                    }
                }

                // Studio Experience
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Studio Experience", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        SettingsSwitchItem(
                            title = "Gemini AI Fresh Questions",
                            subtitle = "Generate spontaneous questions & tailored host follow-ups",
                            checked = preferences.useAiQuestions,
                            accent = ElectricViolet,
                            onCheckedChange = onSetUseAiQuestions
                        )
                        SettingsSwitchItem(
                            title = "Podcast Host Voice (TTS)",
                            subtitle = "Have the studio host read questions aloud automatically",
                            checked = preferences.hostVoiceEnabled,
                            accent = StudioAmber,
                            onCheckedChange = onSetHostVoice
                        )
                        SettingsSwitchItem(
                            title = "Quick Fire Timer Cue",
                            subtitle = "Show countdown ring during Quick Fire & Random Mix",
                            checked = preferences.timerEnabled,
                            accent = BroadcastCyan,
                            onCheckedChange = onSetTimerEnabled
                        )
                        if (preferences.timerEnabled) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15, 20, 30).forEach { sec ->
                                    FilterChip(
                                        selected = preferences.timerSecondsPerQuestion == sec,
                                        onClick = { onSetTimerSeconds(sec) },
                                        label = { Text("${sec}s") }
                                    )
                                }
                            }
                        }
                    }
                }

                // Privacy Controls
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, BroadcastCyan.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Privacy Controls", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "All your saved answers stay strictly local on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        SettingsSwitchItem(
                            title = "Incognito Studio Mode",
                            subtitle = "Never save new session answers to local history",
                            checked = preferences.incognitoMode,
                            accent = BroadcastCyan,
                            onCheckedChange = onSetIncognito
                        )
                        SettingsSwitchItem(
                            title = "Mask Answers in History",
                            subtitle = "Hide personal answer previews until you open an episode",
                            checked = preferences.maskHistoryAnswers,
                            accent = StudioAmber,
                            onCheckedChange = onSetMaskHistory
                        )

                        Spacer(Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = { confirmClearHistory = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clear_all_history_button"),
                            border = BorderStroke(1.dp, OnAirRed.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = OnAirRed)
                            Text("  Delete All Saved Sessions", color = OnAirRed)
                        }

                        OutlinedButton(
                            onClick = onClearFavourites,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, StudioBorder)
                        ) {
                            Text("Clear Starred Questions", color = TextSecondary)
                        }
                    }
                }

                // Studio Credits
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("studio_credits_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "STUDIO CREDITS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricViolet
                        )
                        Text(
                            text = "Concept, Idea & Designed by Ananda",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Created as an open, judgment-free podcast rapid-fire space: No Right Answers. Just Your Honest Opinions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}
