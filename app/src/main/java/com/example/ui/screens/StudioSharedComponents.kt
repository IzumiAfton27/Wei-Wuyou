package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AccessoryOption
import com.example.model.EyeColorOption
import com.example.model.HairColorOption
import com.example.model.HairStyle
import com.example.model.OutfitStyle
import com.example.model.PersonalityTrait
import com.example.model.RelationshipTone
import com.example.ui.components.AnimeAvatarCanvas
import com.example.ui.theme.CempasuchilGold
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SakuraRose
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpiritTeal
import com.example.ui.theme.VioletRune

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarCustomizerCard(
    strings: AppStrings,
    pronouns: String,
    hairStyle: HairStyle,
    hairColor: HairColorOption,
    eyeColor: EyeColorOption,
    outfitStyle: OutfitStyle,
    accessory: AccessoryOption,
    personality: PersonalityTrait,
    selectedInterests: List<String>,
    onPronounsChange: (String) -> Unit,
    onHairStyleChange: (HairStyle) -> Unit,
    onHairColorChange: (HairColorOption) -> Unit,
    onEyeColorChange: (EyeColorOption) -> Unit,
    onOutfitChange: (OutfitStyle) -> Unit,
    onAccessoryChange: (AccessoryOption) -> Unit,
    onPersonalityChange: (PersonalityTrait) -> Unit,
    onInterestsChange: (List<String>) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianCard.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimeAvatarCanvas(
                    hairStyle = hairStyle,
                    hairColor = hairColor,
                    eyeColor = eyeColor,
                    outfitStyle = outfitStyle,
                    accessory = accessory,
                    size = 118.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.pronounsLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        strings.pronounOptions.forEach { p ->
                            FilterChip(
                                selected = pronouns == p,
                                onClick = { onPronounsChange(p) },
                                label = { Text(p, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletRune.copy(alpha = 0.3f),
                                    selectedLabelColor = SolarAmber
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(strings.hairStyleLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HairStyle.entries.forEach { style ->
                    FilterChip(
                        selected = hairStyle == style,
                        onClick = { onHairStyleChange(style) },
                        label = { Text(strings.hairStyleName(style), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(strings.hairColorLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HairColorOption.entries.forEach { hc ->
                    FilterChip(
                        selected = hairColor == hc,
                        onClick = { onHairColorChange(hc) },
                        label = { Text(strings.hairColorName(hc), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(strings.eyeColorLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EyeColorOption.entries.forEach { ec ->
                    FilterChip(
                        selected = eyeColor == ec,
                        onClick = { onEyeColorChange(ec) },
                        label = { Text(strings.eyeColorName(ec), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(strings.outfitLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutfitStyle.entries.forEach { out ->
                    FilterChip(
                        selected = outfitStyle == out,
                        onClick = { onOutfitChange(out) },
                        label = { Text(strings.outfitName(out), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(strings.accessoryLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AccessoryOption.entries.forEach { acc ->
                    FilterChip(
                        selected = accessory == acc,
                        onClick = { onAccessoryChange(acc) },
                        label = { Text(strings.accessoryName(acc), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(strings.personalityLabel, style = MaterialTheme.typography.labelLarge, color = SolarAmber)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PersonalityTrait.entries.forEach { trait ->
                    FilterChip(
                        selected = personality == trait,
                        onClick = { onPersonalityChange(trait) },
                        label = { Text(strings.personalityName(trait), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(strings.myInterestsLabel, style = MaterialTheme.typography.labelLarge, color = SpiritTeal)
            EditableInterestChips(
                strings = strings,
                selected = selectedInterests,
                maxItems = 3,
                accent = SpiritTeal,
                onChanged = onInterestsChange
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditableInterestChips(
    strings: AppStrings,
    selected: List<String>,
    maxItems: Int,
    accent: Color,
    onChanged: (List<String>) -> Unit
) {
    var customInput by remember { mutableStateOf("") }
    val allOptions = remember(selected, strings.interestSuggestions) {
        (selected + strings.interestSuggestions).distinct()
    }

    Column {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            allOptions.forEach { item ->
                val isSelected = item in selected
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) {
                            if (selected.size > 1) onChanged(selected - item)
                        } else if (selected.size < maxItems) {
                            onChanged(selected + item)
                        } else {
                            onChanged(selected.drop(1) + item)
                        }
                    },
                    label = { Text(item, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.25f),
                        selectedLabelColor = accent
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customInput,
                onValueChange = { if (it.length <= 28) customInput = it },
                placeholder = { Text(strings.customInterestHint, style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val clean = customInput.trim()
                    if (clean.isNotEmpty() && clean !in selected) {
                        val next = if (selected.size < maxItems) selected + clean else selected.drop(1) + clean
                        onChanged(next)
                        customInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CempasuchilGold, contentColor = ObsidianNight),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.addButton)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToneSelectorRow(
    strings: AppStrings,
    selected: RelationshipTone,
    onSelect: (RelationshipTone) -> Unit
) {
    Column {
        Text(strings.toneLabel, style = MaterialTheme.typography.labelLarge, color = SakuraRose)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RelationshipTone.entries.forEach { tone ->
                FilterChip(
                    selected = selected == tone,
                    onClick = { onSelect(tone) },
                    label = { Text(strings.toneName(tone), style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SakuraRose.copy(alpha = 0.25f),
                        selectedLabelColor = SakuraRose
                    )
                )
            }
        }
    }
}
