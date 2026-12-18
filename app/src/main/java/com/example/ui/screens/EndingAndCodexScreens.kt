package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.EndingCategory
import com.example.model.GameMode
import com.example.model.TimelineWorld
import com.example.model.UiState
import com.example.model.UnlockedEnding
import com.example.ui.components.CharacterPortraitArt
import com.example.ui.components.TimelineBackdropCanvas
import com.example.ui.components.TopHudBar
import com.example.ui.theme.CempasuchilGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SakuraRose
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpiritTeal
import com.example.ui.theme.VioletRune

@Composable
fun EndingRevealScreen(
    ending: UnlockedEnding,
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onPlayAgainSameMode: (GameMode) -> Unit,
    onOpenCodex: () -> Unit,
    onBackToHub: () -> Unit
) {
    BackHandler(onBack = onBackToHub)
    val strings = remember(language) { AppStrings(language) }
    val mode = remember(ending.gameMode) { GameMode.fromId(ending.gameMode) }
    val world = remember(ending.timeline, mode) { TimelineWorld.fromId(ending.timeline, mode) }
    val category = remember(ending.category) { EndingCategory.fromId(ending.category) }
    val partnerRoleEnum = remember(ending.partnerRole) { CharacterRole.fromId(ending.partnerRole) }

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = world)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            TopHudBar(
                title = strings.endingUnlockedBanner,
                language = language,
                musicEnabled = musicEnabled,
                musicVolumePct = musicVolumePct,
                strings = strings,
                showBack = true,
                onBack = onBackToHub,
                onToggleLanguage = onToggleLanguage,
                onToggleMusic = onToggleMusic,
                onVolumeChange = onVolumeChange
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 580.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CempasuchilGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, CempasuchilGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.endingUnlockedBanner,
                                style = MaterialTheme.typography.labelLarge,
                                color = SolarAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = ending.title,
                        style = MaterialTheme.typography.displayLarge,
                        color = SolarAmber,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(10.dp), color = SakuraRose.copy(alpha = 0.22f)) {
                            Text(
                                text = strings.endingCategoryName(category),
                                style = MaterialTheme.typography.labelLarge,
                                color = SakuraRose,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = NeonCyan.copy(alpha = 0.20f)) {
                            Text(
                                text = strings.timelineName(world),
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (partnerRoleEnum != null) {
                        CharacterPortraitArt(
                            role = partnerRoleEnum,
                            displayName = ending.partnerName,
                            isHighlighted = true,
                            modifier = Modifier.width(176.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = ObsidianCard.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, VioletRune.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = SakuraRose, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${ending.protagonistName} & ${ending.partnerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SakuraRose,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = ending.summary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = { onPlayAgainSameMode(mode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CempasuchilGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ending_play_again_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.playAgainSame, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenCodex,
                            border = BorderStroke(1.dp, SpiritTeal),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("ending_codex_button")
                        ) {
                            Icon(Icons.Default.CollectionsBookmark, contentDescription = null, tint = SpiritTeal, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.openCodex, color = SpiritTeal)
                        }

                        OutlinedButton(
                            onClick = onBackToHub,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("ending_hub_button")
                        ) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.backToHub, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun CodexScreen(
    endingsState: UiState<List<UnlockedEnding>>,
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = remember(language) { AppStrings(language) }
    var selectedFilter by remember { mutableStateOf<GameMode?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = TimelineWorld.STARLIGHT_FESTIVAL)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            TopHudBar(
                title = strings.openCodex,
                language = language,
                musicEnabled = musicEnabled,
                musicVolumePct = musicVolumePct,
                strings = strings,
                showBack = true,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage,
                onToggleMusic = onToggleMusic,
                onVolumeChange = onVolumeChange
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 620.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Game Mode Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            null to strings.filterAll,
                            GameMode.NOCHE_MUERTOS to strings.game1Title,
                            GameMode.KOKOROVERSE to strings.game2Title
                        )
                        filters.forEach { (filterMode, label) ->
                            val isSelected = selectedFilter == filterMode
                            Surface(
                                onClick = { selectedFilter = filterMode },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) CempasuchilGold.copy(alpha = 0.22f) else ObsidianCard.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, if (isSelected) CempasuchilGold else ObsidianBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("codex_filter_${filterMode?.id ?: "all"}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) SolarAmber else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    when (endingsState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CempasuchilGold)
                            }
                        }
                        is UiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = endingsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is UiState.Success -> {
                            val filtered = if (selectedFilter == null) {
                                endingsState.data
                            } else {
                                endingsState.data.filter { it.gameMode == selectedFilter?.id }
                            }

                            if (filtered.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = ObsidianCard.copy(alpha = 0.88f),
                                    border = BorderStroke(1.dp, ObsidianBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CollectionsBookmark,
                                            contentDescription = null,
                                            tint = SpiritTeal,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = strings.codexEmpty,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                filtered.forEach { ending ->
                                    val mode = GameMode.fromId(ending.gameMode)
                                    val world = TimelineWorld.fromId(ending.timeline, mode)
                                    val category = EndingCategory.fromId(ending.category)
                                    val modeAccent = if (mode == GameMode.NOCHE_MUERTOS) CempasuchilGold else SakuraRose

                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = ObsidianCard.copy(alpha = 0.90f),
                                        border = BorderStroke(1.dp, modeAccent.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth()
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
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = modeAccent.copy(alpha = 0.18f)
                                                ) {
                                                    Text(
                                                        text = if (mode == GameMode.NOCHE_MUERTOS) strings.game1Title else strings.game2Title,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = modeAccent,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = VioletRune.copy(alpha = 0.22f)
                                                ) {
                                                    Text(
                                                        text = strings.endingCategoryName(category),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = VioletRune,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }

                                            Text(
                                                text = ending.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = SolarAmber
                                            )
                                            Text(
                                                text = "${ending.protagonistName} & ${ending.partnerName} • ${strings.timelineName(world)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SpiritTeal
                                            )
                                            Text(
                                                text = ending.summary,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}
