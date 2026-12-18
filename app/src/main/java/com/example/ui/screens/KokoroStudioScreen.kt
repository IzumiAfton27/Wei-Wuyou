package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.RelationshipTone
import com.example.model.TimelineWorld
import com.example.ui.components.CharacterPortraitArt
import com.example.ui.components.TimelineBackdropCanvas
import com.example.ui.components.TopHudBar
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SakuraRose
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpiritTeal
import com.example.viewmodel.AiTurnState
import com.example.viewmodel.KokoroDraft

@Composable
fun KokoroStudioScreen(
    draft: KokoroDraft,
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    aiTurnState: AiTurnState,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onInspireName: () -> Unit,
    onUpdateDraft: ((KokoroDraft) -> KokoroDraft) -> Unit,
    onStartGame: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = remember(language) { AppStrings(language) }
    val isStarting = aiTurnState is AiTurnState.Generating
    val kokoroCast = remember {
        listOf(CharacterRole.HARU, CharacterRole.REN, CharacterRole.SORA, CharacterRole.MIKA)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = TimelineWorld.SAKURA_ACADEMY)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            TopHudBar(
                title = strings.studio2Title,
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
                    modifier = Modifier.widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = draft.avatarName,
                            onValueChange = { v -> if (v.length <= 30) onUpdateDraft { it.copy(avatarName = v) } },
                            label = { Text(strings.kokoroAvatarLabel) },
                            placeholder = { Text(strings.namePlaceholder) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_kokoro_avatar_name")
                        )
                        OutlinedButton(
                            onClick = onInspireName,
                            border = BorderStroke(1.dp, SakuraRose),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text(strings.inspireNames, color = SakuraRose)
                        }
                    }

                    AvatarCustomizerCard(
                        strings = strings,
                        pronouns = draft.pronouns,
                        hairStyle = draft.hairStyle,
                        hairColor = draft.hairColor,
                        eyeColor = draft.eyeColor,
                        outfitStyle = draft.outfitStyle,
                        accessory = draft.accessory,
                        personality = draft.personality,
                        selectedInterests = draft.avatarInterests,
                        onPronounsChange = { p -> onUpdateDraft { it.copy(pronouns = p) } },
                        onHairStyleChange = { hs -> onUpdateDraft { it.copy(hairStyle = hs) } },
                        onHairColorChange = { hc -> onUpdateDraft { it.copy(hairColor = hc) } },
                        onEyeColorChange = { ec -> onUpdateDraft { it.copy(eyeColor = ec) } },
                        onOutfitChange = { out -> onUpdateDraft { it.copy(outfitStyle = out) } },
                        onAccessoryChange = { acc -> onUpdateDraft { it.copy(accessory = acc) } },
                        onPersonalityChange = { tr -> onUpdateDraft { it.copy(personality = tr) } },
                        onInterestsChange = { list -> onUpdateDraft { it.copy(avatarInterests = list) } }
                    )

                    Text(
                        text = strings.kokoroCastTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = SolarAmber
                    )

                    kokoroCast.forEach { role ->
                        val isSelected = role in draft.activeLoveInterests
                        val displayName = role.id.replaceFirstChar { it.uppercase() }
                        val interests = draft.characterInterests[role].orEmpty()
                        val tone = draft.characterTones[role] ?: RelationshipTone.WARM_DEVOTION

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianCard.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, if (isSelected) SakuraRose.copy(alpha = 0.6f) else ObsidianBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CharacterPortraitArt(
                                        role = role,
                                        displayName = displayName,
                                        isHighlighted = isSelected,
                                        modifier = Modifier.width(102.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(displayName, style = MaterialTheme.typography.titleLarge, color = SolarAmber)
                                        Text(strings.kokoroBio(role), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(strings.loveInterestToggle, style = MaterialTheme.typography.bodyMedium, color = SakuraRose)
                                            Switch(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    onUpdateDraft { d ->
                                                        val next = if (checked) d.activeLoveInterests + role
                                                        else (d.activeLoveInterests - role).ifEmpty { setOf(role) }
                                                        d.copy(activeLoveInterests = next)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                                if (isSelected) {
                                    Spacer(Modifier.height(10.dp))
                                    ToneSelectorRow(
                                        strings = strings,
                                        selected = tone,
                                        onSelect = { t ->
                                            onUpdateDraft { d -> d.copy(characterTones = d.characterTones + (role to t)) }
                                        }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(strings.characterInterestsLabel, style = MaterialTheme.typography.labelLarge, color = SpiritTeal)
                                    EditableInterestChips(
                                        strings = strings,
                                        selected = interests,
                                        maxItems = 4,
                                        accent = SpiritTeal,
                                        onChanged = { list ->
                                            onUpdateDraft { d -> d.copy(characterInterests = d.characterInterests + (role to list)) }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (draft.validationError != null) {
                        Text(draft.validationError, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                    if (aiTurnState is AiTurnState.Error) {
                        Text(aiTurnState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = { onStartGame(strings.kokoroValidationError) },
                        enabled = !isStarting,
                        colors = ButtonDefaults.buttonColors(containerColor = SakuraRose, contentColor = ObsidianNight),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_kokoroverse_button")
                    ) {
                        if (isStarting) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianNight, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.startAdventure, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
