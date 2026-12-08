package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Category
import com.example.data.model.GameMode
import com.example.data.model.UserPreferences
import com.example.ui.components.OnAirBadge
import com.example.ui.components.StudioWaveform
import com.example.ui.components.categoryIconForKey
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

@Composable
fun HomeScreen(
    categories: List<Category>,
    preferences: UserPreferences,
    sessionCount: Int,
    favouriteCount: Int,
    onStartRapidFire: () -> Unit,
    onOpenModeSetup: (GameMode) -> Unit,
    onSelectCategory: (Category) -> Unit,
    onToggleFavouriteCategory: (String) -> Unit,
    onDeleteCustomCategory: (String) -> Unit,
    onOpenCreateCustomCategory: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFavourites: () -> Unit,
    onOpenSettings: () -> Unit
) {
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Hero Podcast Studio Header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(StudioCharcoal)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_hero_1796712911980),
                            contentDescription = "RapidFire podcast studio background",
                            contentScale = ContentScale.Crop,
                            alpha = 0.42f,
                            modifier = Modifier
                                .matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            StudioBlack.copy(alpha = 0.35f),
                                            StudioBlack.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OnAirBadge(
                                    label = "STUDIO LIVE",
                                    accentColor = StudioAmber,
                                    pulsing = true
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = StudioSurfaceElevated.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, StudioBorder),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(onClick = onOpenSettings)
                                            .testTag("home_language_chip")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Translate,
                                                contentDescription = "Language",
                                                tint = BroadcastCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = preferences.preferredLanguage.displayName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .background(StudioSurfaceElevated.copy(alpha = 0.85f))
                                            .testTag("home_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = "Studio Settings and Privacy",
                                            tint = TextPrimary
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_host_mic_1796712913154),
                                    contentDescription = "RapidFire Studio Microphone Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "RAPIDFIRE",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = TextPrimary,
                                        letterSpacing = 1.8.sp
                                    )
                                    Text(
                                        text = "Your Opinion. Your Rules.",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StudioAmber
                                    )
                                    Text(
                                        text = "CONCEPT & DESIGN BY ANANDA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BroadcastCyan,
                                        modifier = Modifier.testTag("home_designer_credit")
                                    )
                                }
                            }

                            Text(
                                text = "No right answers. No multiple choice. Sit in the hot seat and speak or type your honest takes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            StudioWaveform(
                                isActive = true,
                                accentColor = ElectricViolet,
                                barCount = 18
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onStartRapidFire,
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .height(54.dp)
                                        .testTag("start_rapid_fire_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Start Rapid Fire",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onOpenModeSetup(GameMode.QUICK_FIRE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("choose_category_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, StudioBorder)
                                ) {
                                    Icon(
                                        Icons.Rounded.Category,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Categories",
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Game Modes 2x2 Grid
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Studio Formats",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ModeTile(
                                title = "Quick Fire",
                                subtitle = "10–30 fast prompts",
                                icon = Icons.Rounded.Bolt,
                                accent = ElectricViolet,
                                onClick = { onOpenModeSetup(GameMode.QUICK_FIRE) },
                                testTag = "mode_card_quick_fire",
                                modifier = Modifier.weight(1f)
                            )
                            ModeTile(
                                title = "Deep Dive Mode",
                                subtitle = "5–10 rich reflections",
                                icon = Icons.Rounded.Psychology,
                                accent = BroadcastCyan,
                                onClick = { onOpenModeSetup(GameMode.DEEP_DIVE) },
                                testTag = "mode_card_deep_dive",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ModeTile(
                                title = "Random Mix Mode",
                                subtitle = "Cross-category surprises",
                                icon = Icons.Rounded.Shuffle,
                                accent = StudioAmber,
                                onClick = { onOpenModeSetup(GameMode.RANDOM_MIX) },
                                testTag = "mode_card_random_mix",
                                modifier = Modifier.weight(1f)
                            )
                            ModeTile(
                                title = "Podcast Challenge",
                                subtitle = "Host interview & mic",
                                icon = Icons.Rounded.Mic,
                                accent = Color(0xFFEC4899),
                                onClick = { onOpenModeSetup(GameMode.PODCAST_CHALLENGE) },
                                testTag = "mode_card_podcast",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Personal Vault: My Previous Sessions & My Favourite Questions
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VaultButtonCard(
                            title = "My Previous Sessions",
                            countLabel = "$sessionCount saved",
                            icon = Icons.Rounded.History,
                            accent = BroadcastCyan,
                            onClick = onOpenHistory,
                            testTag = "my_previous_sessions_button",
                            modifier = Modifier.weight(1f)
                        )
                        VaultButtonCard(
                            title = "My Favourite Questions",
                            countLabel = "$favouriteCount starred",
                            icon = Icons.Rounded.Bookmark,
                            accent = StudioAmber,
                            onClick = onOpenFavourites,
                            testTag = "my_favourite_questions_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Choose Your Category Explorer
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Choose Your Category",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${categories.size} curated & custom decks • Tap to launch",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ElectricViolet.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenCreateCustomCategory)
                                .testTag("create_custom_category_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Create custom category",
                                    tint = ElectricViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Custom",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricViolet
                                )
                            }
                        }
                    }
                }

                // Featured Horizontal Scroll of Top / Favourite Categories
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(categories, key = { it.id }) { cat ->
                            val isFav = cat.id in preferences.favouriteCategoryIds
                            CategoryCard(
                                category = cat,
                                isFavourite = isFav,
                                onClick = { onSelectCategory(cat) },
                                onToggleFavourite = { onToggleFavouriteCategory(cat.id) },
                                onDeleteCustom = if (cat.isCustom) {
                                    { onDeleteCustomCategory(cat.id) }
                                } else null
                            )
                        }
                    }
                }

                // Studio Colophon Credit
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "RAPIDFIRE STUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = "Original Idea & Designed by Ananda",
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
private fun ModeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VaultButtonCard(
    title: String,
    countLabel: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .width(204.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(22.dp),
        color = StudioSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFavourite) category.accentColor.copy(alpha = 0.7f) else StudioBorder
        )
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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(category.accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIconForKey(category.iconKey),
                        contentDescription = null,
                        tint = category.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDeleteCustom != null) {
                        IconButton(
                            onClick = onDeleteCustom,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete custom category",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleFavourite,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Favourite category",
                            tint = if (isFavourite) StudioAmber else TextMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (category.isCustom) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = category.accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "CUSTOM DECK",
                            style = MaterialTheme.typography.labelSmall,
                            color = category.accentColor
                        )
                    }
                }
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
