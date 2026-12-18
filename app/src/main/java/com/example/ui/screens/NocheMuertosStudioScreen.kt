package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.ProtagonistRole
import com.example.model.RelationshipTone
import com.example.model.TimelineWorld
import com.example.ui.components.CharacterPortraitArt
import com.example.ui.components.TimelineBackdropCanvas
import com.example.ui.components.TopHudBar
import com.example.ui.theme.CempasuchilGold
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SakuraRose
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpiritTeal
import com.example.ui.theme.VioletRune
import com.example.viewmodel.AiTurnState
import com.example.viewmodel.NocheMuertosDraft

@Composable
fun NocheMuertosStudioScreen(
    draft: NocheMuertosDraft,
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    aiTurnState: AiTurnState,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSelectGirlRole: (ProtagonistRole) -> Unit,
    onInspireNames: () -> Unit,
    onUpdateDraft: ((NocheMuertosDraft) -> NocheMuertosDraft) -> Unit,
    onStartGame: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = remember(language) { AppStrings(language) }
    val isStarting = aiTurnState is AiTurnState.Generating

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = TimelineWorld.PLAZA_ANIMAS)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            TopHudBar(
                title = strings.studio1Title,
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
                    // STEP 1: Choose which of the 2 girls is your protagonist
                    Text(
                        text = strings.chooseProtagonistTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = SolarAmber
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProtagonistChoiceCard(
                            title = strings.obsidianGirlTitle,
                            desc = strings.obsidianGirlDesc,
                            imageRes = R.drawable.img_girl_obsidian,
                            selected = draft.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL,
                            accent = VioletRune,
                            youBadge = strings.youBadge,
                            onClick = { onSelectGirlRole(ProtagonistRole.OBSIDIAN_GIRL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_obsidian_girl")
                        )
                        ProtagonistChoiceCard(
                            title = strings.solarGirlTitle,
                            desc = strings.solarGirlDesc,
                            imageRes = R.drawable.img_girl_solar,
                            selected = draft.protagonistRole == ProtagonistRole.SOLAR_GIRL,
                            accent = CempasuchilGold,
                            youBadge = strings.youBadge,
                            onClick = { onSelectGirlRole(ProtagonistRole.SOLAR_GIRL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_solar_girl")
                        )
                    }

                    Text(
                        text = strings.customizeLookTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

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

                    // STEP 2: Name the 2 girls and their best friend from scratch + edit interests
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.nameTrioTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = SolarAmber
                            )
                            Text(
                                text = strings.nameTrioHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onInspireNames,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CempasuchilGold),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("inspire_trio_names")
                        ) {
                            Text(strings.inspireNames, color = CempasuchilGold, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Girl 1 (Obsidian)
                    TrioCharacterConfigCard(
                        role = CharacterRole.OBSIDIAN_GIRL,
                        roleHeading = strings.obsidianNameLabel,
                        nameValue = draft.obsidianName,
                        isProtagonist = draft.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL,
                        isLoveInterest = CharacterRole.OBSIDIAN_GIRL in draft.activeLoveInterests,
                        interests = if (draft.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) draft.avatarInterests else draft.characterInterests[CharacterRole.OBSIDIAN_GIRL].orEmpty(),
                        tone = draft.characterTones[CharacterRole.OBSIDIAN_GIRL] ?: RelationshipTone.MYSTERIOUS_FATE,
                        strings = strings,
                        nameTestTag = "input_obsidian_name",
                        onNameChange = { v -> if (v.length <= 30) onUpdateDraft { it.copy(obsidianName = v) } },
                        onToggleLoveInterest = { enabled ->
                            onUpdateDraft { d ->
                                val updated = if (enabled) d.activeLoveInterests + CharacterRole.OBSIDIAN_GIRL
                                else (d.activeLoveInterests - CharacterRole.OBSIDIAN_GIRL).ifEmpty { setOf(CharacterRole.BEST_FRIEND) }
                                d.copy(activeLoveInterests = updated)
                            }
                        },
                        onInterestsChange = { list ->
                            onUpdateDraft { d ->
                                d.copy(characterInterests = d.characterInterests + (CharacterRole.OBSIDIAN_GIRL to list))
                            }
                        },
                        onToneChange = { tone ->
                            onUpdateDraft { d ->
                                d.copy(characterTones = d.characterTones + (CharacterRole.OBSIDIAN_GIRL to tone))
                            }
                        }
                    )

                    // Girl 2 (Solar)
                    TrioCharacterConfigCard(
                        role = CharacterRole.SOLAR_GIRL,
                        roleHeading = strings.solarNameLabel,
                        nameValue = draft.solarName,
                        isProtagonist = draft.protagonistRole == ProtagonistRole.SOLAR_GIRL,
                        isLoveInterest = CharacterRole.SOLAR_GIRL in draft.activeLoveInterests,
                        interests = if (draft.protagonistRole == ProtagonistRole.SOLAR_GIRL) draft.avatarInterests else draft.characterInterests[CharacterRole.SOLAR_GIRL].orEmpty(),
                        tone = draft.characterTones[CharacterRole.SOLAR_GIRL] ?: RelationshipTone.WARM_DEVOTION,
                        strings = strings,
                        nameTestTag = "input_solar_name",
                        onNameChange = { v -> if (v.length <= 30) onUpdateDraft { it.copy(solarName = v) } },
                        onToggleLoveInterest = { enabled ->
                            onUpdateDraft { d ->
                                val updated = if (enabled) d.activeLoveInterests + CharacterRole.SOLAR_GIRL
                                else (d.activeLoveInterests - CharacterRole.SOLAR_GIRL).ifEmpty { setOf(CharacterRole.BEST_FRIEND) }
                                d.copy(activeLoveInterests = updated)
                            }
                        },
                        onInterestsChange = { list ->
                            onUpdateDraft { d ->
                                d.copy(characterInterests = d.characterInterests + (CharacterRole.SOLAR_GIRL to list))
                            }
                        },
                        onToneChange = { tone ->
                            onUpdateDraft { d ->
                                d.copy(characterTones = d.characterTones + (CharacterRole.SOLAR_GIRL to tone))
                            }
                        }
                    )

                    // Best Friend of Both Girls
                    TrioCharacterConfigCard(
                        role = CharacterRole.BEST_FRIEND,
                        roleHeading = strings.friendNameLabel,
                        nameValue = draft.friendName,
                        isProtagonist = false,
                        isLoveInterest = CharacterRole.BEST_FRIEND in draft.activeLoveInterests,
                        interests = draft.characterInterests[CharacterRole.BEST_FRIEND].orEmpty(),
                        tone = draft.characterTones[CharacterRole.BEST_FRIEND] ?: RelationshipTone.ROMANTIC_TENSION,
                        strings = strings,
                        nameTestTag = "input_friend_name",
                        onNameChange = { v -> if (v.length <= 30) onUpdateDraft { it.copy(friendName = v) } },
                        onToggleLoveInterest = { enabled ->
                            val otherGirl = if (draft.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) CharacterRole.SOLAR_GIRL else CharacterRole.OBSIDIAN_GIRL
                            onUpdateDraft { d ->
                                val updated = if (enabled) d.activeLoveInterests + CharacterRole.BEST_FRIEND
                                else (d.activeLoveInterests - CharacterRole.BEST_FRIEND).ifEmpty { setOf(otherGirl) }
                                d.copy(activeLoveInterests = updated)
                            }
                        },
                        onInterestsChange = { list ->
                            onUpdateDraft { d ->
                                d.copy(characterInterests = d.characterInterests + (CharacterRole.BEST_FRIEND to list))
                            }
                        },
                        onToneChange = { tone ->
                            onUpdateDraft { d ->
                                d.copy(characterTones = d.characterTones + (CharacterRole.BEST_FRIEND to tone))
                            }
                        }
                    )

                    if (draft.validationError != null) {
                        Text(
                            text = draft.validationError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (aiTurnState is AiTurnState.Error) {
                        Text(
                            text = aiTurnState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = { onStartGame(strings.validationNamesError) },
                        enabled = !isStarting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CempasuchilGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_noche_muertos_button")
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

@Composable
private fun ProtagonistChoiceCard(
    title: String,
    desc: String,
    imageRes: Int,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    youBadge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard.copy(alpha = 0.92f),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) accent else ObsidianBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (selected) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = youBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianNight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) accent else MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
        }
    }
}

@Composable
private fun TrioCharacterConfigCard(
    role: CharacterRole,
    roleHeading: String,
    nameValue: String,
    isProtagonist: Boolean,
    isLoveInterest: Boolean,
    interests: List<String>,
    tone: RelationshipTone,
    strings: AppStrings,
    nameTestTag: String,
    onNameChange: (String) -> Unit,
    onToggleLoveInterest: (Boolean) -> Unit,
    onInterestsChange: (List<String>) -> Unit,
    onToneChange: (RelationshipTone) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CharacterPortraitArt(
                    role = role,
                    displayName = nameValue.ifBlank { roleHeading },
                    isHighlighted = isLoveInterest || isProtagonist,
                    modifier = Modifier.width(104.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = roleHeading,
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarAmber,
                            modifier = Modifier.weight(1f)
                        )
                        if (isProtagonist) {
                            Surface(shape = RoundedCornerShape(8.dp), color = VioletRune.copy(alpha = 0.25f)) {
                                Text(
                                    text = strings.youBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VioletRune,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nameValue,
                        onValueChange = onNameChange,
                        placeholder = { Text(strings.namePlaceholder) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(nameTestTag)
                    )
                    if (!isProtagonist) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.loveInterestToggle, style = MaterialTheme.typography.bodyMedium, color = SakuraRose)
                            Switch(checked = isLoveInterest, onCheckedChange = onToggleLoveInterest)
                        }
                    }
                }
            }

            if (!isProtagonist) {
                Spacer(Modifier.height(10.dp))
                ToneSelectorRow(strings = strings, selected = tone, onSelect = onToneChange)
                Spacer(Modifier.height(10.dp))
                Text(strings.characterInterestsLabel, style = MaterialTheme.typography.labelLarge, color = SpiritTeal)
                EditableInterestChips(
                    strings = strings,
                    selected = interests,
                    maxItems = 4,
                    accent = SpiritTeal,
                    onChanged = onInterestsChange
                )
            }
        }
    }
}
