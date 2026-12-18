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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AccessoryOption
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.EyeColorOption
import com.example.model.GameMode
import com.example.model.HairColorOption
import com.example.model.HairStyle
import com.example.model.MultiverseRun
import com.example.model.OutfitStyle
import com.example.model.TimelineWorld
import com.example.ui.components.AnimeAvatarCanvas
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
import com.example.viewmodel.AiTurnState

@Composable
fun MultiverseStageScreen(
    run: MultiverseRun,
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    aiTurnState: AiTurnState,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onChooseOption: (Int) -> Unit,
    onSubmitCustomAction: (String) -> Unit,
    onJumpTimeline: (TimelineWorld) -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = remember(language) { AppStrings(language) }
    val mode = remember(run.gameMode) { GameMode.fromId(run.gameMode) }
    val currentWorld = remember(run.currentTimeline, mode) {
        TimelineWorld.fromId(run.currentTimeline, mode)
    }
    val modeTimelines = remember(mode) { TimelineWorld.forMode(mode) }
    val isGenerating = aiTurnState is AiTurnState.Generating
    var customActionText by remember { mutableStateOf("") }

    val hudTitle = if (mode == GameMode.NOCHE_MUERTOS) strings.game1Title else strings.game2Title

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = currentWorld)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            TopHudBar(
                title = hudTitle,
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
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chapter & Scene Status Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianCard.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, ObsidianBorder)
                        ) {
                            Text(
                                text = "${strings.chapterLabel} ${run.chapterNumber} • ${strings.sceneLabel} ${run.sceneCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SolarAmber,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        if (run.sceneCount >= 5) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SakuraRose.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, SakuraRose.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = SakuraRose,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.forceEndingHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SakuraRose,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Timeline Jump Strip
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.timelineSwitchTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            modeTimelines.forEach { world ->
                                val isCurrent = world == currentWorld
                                Surface(
                                    onClick = {
                                        if (!isCurrent && !isGenerating) {
                                            onJumpTimeline(world)
                                        }
                                    },
                                    enabled = !isGenerating,
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isCurrent) NeonCyan.copy(alpha = 0.22f) else ObsidianCard.copy(alpha = 0.85f),
                                    border = BorderStroke(
                                        width = if (isCurrent) 1.5.dp else 1.dp,
                                        color = if (isCurrent) NeonCyan else ObsidianBorder
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("timeline_jump_${world.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = strings.timelineName(world),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isCurrent) NeonCyan else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Cast Showcase: Customized Protagonist + Active Love Interests / Trio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Customized Player Avatar Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianCard.copy(alpha = 0.90f),
                            border = BorderStroke(
                                width = if (run.currentSpeakerRole == run.protagonistRole) 2.dp else 1.dp,
                                color = VioletRune.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier.width(126.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AnimeAvatarCanvas(
                                    hairStyle = HairStyle.fromNameSafe(run.hairStyle),
                                    hairColor = HairColorOption.fromNameSafe(run.hairColor),
                                    eyeColor = EyeColorOption.fromNameSafe(run.eyeColor),
                                    outfitStyle = OutfitStyle.fromNameSafe(run.outfitStyle),
                                    accessory = AccessoryOption.fromNameSafe(run.accessory),
                                    size = 96.dp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = run.protagonistName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = VioletRune.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = strings.youBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VioletRune,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // Cast Companions & Love Interests
                        val companionRoles = run.castNames.keys.filter { roleId ->
                            roleId != run.protagonistRole &&
                                (mode == GameMode.NOCHE_MUERTOS || roleId in run.activeLoveInterests)
                        }
                        companionRoles.forEach { roleId ->
                            val roleEnum = CharacterRole.fromId(roleId)
                            val charName = run.castNames[roleId].orEmpty()
                            val aff = (run.affinities[roleId] ?: 20L).toInt()
                            if (roleEnum != null && charName.isNotBlank()) {
                                CharacterPortraitArt(
                                    role = roleEnum,
                                    displayName = charName,
                                    affinity = aff,
                                    isHighlighted = run.currentSpeakerRole == roleId,
                                    modifier = Modifier.width(128.dp)
                                )
                            }
                        }
                    }

                    // Visual Novel Story & Dialogue Box
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = ObsidianNight.copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, CempasuchilGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_dialogue_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = run.currentNarration,
                                style = MaterialTheme.typography.bodyLarge,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CempasuchilGold.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, CempasuchilGold.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = run.currentSpeaker.ifBlank { "Multiverso" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SolarAmber,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                if (run.currentEmotion.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SpiritTeal.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = run.currentEmotion,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SpiritTeal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = run.currentDialogue,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (aiTurnState is AiTurnState.Generating) {
                                Spacer(Modifier.height(4.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = CempasuchilGold,
                                        trackColor = ObsidianCard
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = SolarAmber,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = strings.aiWeaving,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SolarAmber
                                        )
                                    }
                                }
                            }

                            if (aiTurnState is AiTurnState.Error) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = aiTurnState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        if (aiTurnState.retryAction != null) {
                                            OutlinedButton(
                                                onClick = { aiTurnState.retryAction.invoke() },
                                                border = BorderStroke(1.dp, SolarAmber),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("retry_ai_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = null,
                                                    tint = SolarAmber,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(strings.retryButton, color = SolarAmber)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Branching Choice Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        run.choiceLabels.forEachIndexed { index, label ->
                            val targetRoleId = run.choiceTargets.getOrNull(index)
                            val targetName = targetRoleId?.let { run.castNames[it] }
                            val targetTlId = run.choiceTimelines.getOrNull(index)
                            val targetWorld = TimelineWorld.fromId(targetTlId, mode)

                            Surface(
                                onClick = { if (!isGenerating) onChooseOption(index) },
                                enabled = !isGenerating,
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianCard.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, VioletRune.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("choice_button_$index")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        if (!targetName.isNullOrBlank()) {
                                            Text(
                                                text = targetName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SakuraRose,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (targetWorld != currentWorld) {
                                            Text(
                                                text = strings.timelineName(targetWorld),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Custom Player Action Input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customActionText,
                            onValueChange = { if (it.length <= 160) customActionText = it },
                            placeholder = { Text(strings.customReplyHint) },
                            singleLine = true,
                            enabled = !isGenerating,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_action_input")
                        )
                        Button(
                            onClick = {
                                val text = customActionText.trim()
                                if (text.isNotEmpty() && !isGenerating) {
                                    customActionText = ""
                                    onSubmitCustomAction(text)
                                }
                            },
                            enabled = !isGenerating && customActionText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CempasuchilGold,
                                contentColor = ObsidianNight
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("custom_action_send")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = strings.sendAction
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}
