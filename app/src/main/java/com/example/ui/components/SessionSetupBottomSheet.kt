package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Category
import com.example.data.model.GameMode
import com.example.data.model.QuestionDifficulty
import com.example.data.model.UserPreferences
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCharcoal
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SessionConfig

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SessionSetupBottomSheet(
    initialMode: GameMode,
    initialCategoryId: String?,
    categories: List<Category>,
    preferences: UserPreferences,
    onToggleFavouriteCategory: (String) -> Unit,
    onOpenCreateCustomCategory: () -> Unit,
    onStartSession: (SessionConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedMode by remember { mutableStateOf(initialMode) }
    var selectedCategoryIds by remember {
        mutableStateOf(
            when {
                initialCategoryId != null -> setOf(initialCategoryId)
                initialMode == GameMode.RANDOM_MIX -> emptySet()
                else -> setOf(categories.firstOrNull()?.id ?: "cricket_sports")
            }
        )
    }
    var questionCount by remember(initialMode) {
        mutableIntStateOf(
            when (initialMode) {
                GameMode.DEEP_DIVE -> 5
                else -> preferences.defaultQuestionCount.coerceIn(5, 30)
            }
        )
    }
    var difficulty by remember(initialMode) {
        mutableStateOf(
            when (initialMode) {
                GameMode.QUICK_FIRE -> QuestionDifficulty.QUICK_FIRE
                GameMode.DEEP_DIVE -> QuestionDifficulty.DEEP_DIVE
                else -> QuestionDifficulty.MIXED
            }
        )
    }
    var language by remember { mutableStateOf(preferences.preferredLanguage) }
    var timerEnabled by remember(initialMode) {
        mutableStateOf(initialMode.supportsTimer && preferences.timerEnabled)
    }
    var useAiQuestions by remember { mutableStateOf(preferences.useAiQuestions) }
    var isIncognito by remember { mutableStateOf(preferences.incognitoMode) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioCharcoal
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Studio Session Setup",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "No wrong answers. Pick your vibe & go live.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                OnAirBadge(label = "SETUP", accentColor = ElectricViolet, pulsing = false)
            }

            // Mode selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Game Mode", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        val selected = selectedMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedMode = mode
                                difficulty = when (mode) {
                                    GameMode.QUICK_FIRE -> QuestionDifficulty.QUICK_FIRE
                                    GameMode.DEEP_DIVE -> QuestionDifficulty.DEEP_DIVE
                                    else -> QuestionDifficulty.MIXED
                                }
                                questionCount = when (mode) {
                                    GameMode.DEEP_DIVE -> 5
                                    else -> 10
                                }
                                timerEnabled = mode.supportsTimer && preferences.timerEnabled
                            },
                            label = { Text(mode.title) },
                            modifier = Modifier.testTag("setup_mode_${mode.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }
            }

            // Category picker (unless Random Mix where multi/all is optional)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedMode == GameMode.RANDOM_MIX) {
                            "Categories (Leave empty for All)"
                        } else {
                            "Choose Categories"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    TextButtonOrPill(
                        text = "+ Custom",
                        onClick = onOpenCreateCustomCategory,
                        testTag = "setup_add_custom_category"
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = cat.id in selectedCategoryIds
                        val isFav = cat.id in preferences.favouriteCategoryIds
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) cat.accentColor.copy(alpha = 0.22f) else StudioSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) cat.accentColor else StudioBorder
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedCategoryIds = if (isSelected) {
                                        if (selectedMode == GameMode.RANDOM_MIX || selectedCategoryIds.size > 1) {
                                            selectedCategoryIds - cat.id
                                        } else {
                                            selectedCategoryIds
                                        }
                                    } else {
                                        selectedCategoryIds + cat.id
                                    }
                                }
                                .testTag("setup_category_${cat.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIconForKey(cat.iconKey),
                                    contentDescription = null,
                                    tint = cat.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Pin favourite category",
                                    tint = if (isFav) StudioAmber else TextMuted.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onToggleFavouriteCategory(cat.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Question count & Difficulty
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Question Count", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                val counts = if (selectedMode == GameMode.DEEP_DIVE) listOf(5, 10) else listOf(10, 20, 30)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    counts.forEach { count ->
                        FilterChip(
                            selected = questionCount == count,
                            onClick = { questionCount = count },
                            label = { Text("$count Questions") },
                            modifier = Modifier.testTag("setup_count_$count")
                        )
                    }
                }
            }

            if (selectedMode != GameMode.DEEP_DIVE) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Question Depth", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuestionDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = difficulty == diff,
                                onClick = { difficulty = diff },
                                label = { Text(diff.label) },
                                modifier = Modifier.testTag("setup_diff_${diff.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Language selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Question Language", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text("${lang.displayName} (${lang.nativeLabel})") },
                            modifier = Modifier.testTag("setup_lang_${lang.name.lowercase()}")
                        )
                    }
                }
            }

            // Studio toggles
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SetupToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = ElectricViolet,
                        title = "Fresh Gemini AI Questions",
                        subtitle = if (language != AppLanguage.ENGLISH) {
                            "Recommended for ${language.displayName} questions & follow-ups"
                        } else {
                            "Dynamic unscripted prompts & host follow-ups"
                        },
                        checked = useAiQuestions,
                        onCheckedChange = { useAiQuestions = it },
                        testTag = "setup_ai_toggle"
                    )
                    if (selectedMode.supportsTimer) {
                        SetupToggleRow(
                            icon = Icons.Rounded.Timer,
                            iconTint = StudioAmber,
                            title = "Countdown Studio Cue (${preferences.timerSecondsPerQuestion}s)",
                            subtitle = "Gentle pace cue without judging or locking you out",
                            checked = timerEnabled,
                            onCheckedChange = { timerEnabled = it },
                            testTag = "setup_timer_toggle"
                        )
                    }
                    SetupToggleRow(
                        icon = Icons.Rounded.Lock,
                        iconTint = BroadcastCyan,
                        title = "Private / Incognito Session",
                        subtitle = "Don't save this session's answers to local history",
                        checked = isIncognito,
                        onCheckedChange = { isIncognito = it },
                        testTag = "setup_incognito_toggle"
                    )
                }
            }

            Button(
                onClick = {
                    val effectiveCats = if (selectedMode == GameMode.RANDOM_MIX && selectedCategoryIds.isEmpty()) {
                        emptySet()
                    } else {
                        selectedCategoryIds.ifEmpty { setOf(categories.first().id) }
                    }
                    onStartSession(
                        SessionConfig(
                            mode = selectedMode,
                            selectedCategoryIds = effectiveCats,
                            questionCount = questionCount,
                            difficulty = difficulty,
                            language = language,
                            timerEnabled = timerEnabled && selectedMode.supportsTimer,
                            timerSeconds = preferences.timerSecondsPerQuestion,
                            useAiQuestions = useAiQuestions || language != AppLanguage.ENGLISH || effectiveCats.any { it.startsWith("custom_") },
                            isIncognito = isIncognito
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("launch_studio_session_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Enter Studio & Go Live",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun TextButtonOrPill(
    text: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElectricViolet.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.45f)),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = ElectricViolet,
                modifier = Modifier.size(16.dp)
            )
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = ElectricViolet)
        }
    }
}

@Composable
private fun SetupToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = iconTint
            )
        )
    }
}
