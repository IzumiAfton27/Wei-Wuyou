package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.AccessoryOption
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.EyeColorOption
import com.example.model.HairColorOption
import com.example.model.HairStyle
import com.example.model.OutfitStyle
import com.example.model.TimelineWorld
import com.example.ui.theme.CempasuchilGold
import com.example.ui.theme.CrimsonRibbon
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SakuraRose
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpiritTeal
import com.example.ui.theme.VioletRune
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TopHudBar(
    title: String,
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    strings: AppStrings,
    showBack: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSignOut: (() -> Unit)? = null
) {
    var showAudioMenu by remember { mutableStateOf(false) }

    Surface(
        color = ObsidianNight.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, ObsidianBorder.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("hud_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CempasuchilGold
                    )
                }
            } else {
                Spacer(Modifier.width(10.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Language Toggle Pill (48dp touch height)
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, VioletRune.copy(alpha = 0.5f)),
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .testTag("hud_language_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = "Switch language",
                        tint = SolarAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = language.code.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = SolarAmber
                    )
                }
            }

            // Music Control Button + Popover
            Box {
                IconButton(
                    onClick = { showAudioMenu = true },
                    modifier = Modifier.testTag("hud_music_button")
                ) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        contentDescription = strings.musicLabel,
                        tint = if (musicEnabled) SpiritTeal else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = showAudioMenu,
                    onDismissRequest = { showAudioMenu = false },
                    containerColor = ObsidianCard
                ) {
                    Column(
                        modifier = Modifier
                            .width(210.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.musicLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                onClick = onToggleMusic,
                                shape = RoundedCornerShape(10.dp),
                                color = if (musicEnabled) SpiritTeal.copy(alpha = 0.2f) else ObsidianNight
                            ) {
                                Text(
                                    text = if (musicEnabled) "ON" else "OFF",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (musicEnabled) SpiritTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Slider(
                            value = musicVolumePct.toFloat(),
                            onValueChange = { onVolumeChange(it.toInt()) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = CempasuchilGold,
                                activeTrackColor = CempasuchilGold
                            )
                        )
                    }
                }
            }

            if (onSignOut != null) {
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("hud_signout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = strings.signOutLabel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineBackdropCanvas(
    world: TimelineWorld,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "timelineParticles")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (world == TimelineWorld.PLAZA_ANIMAS) {
            Image(
                painter = painterResource(id = R.drawable.img_bg_muertos),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianNight.copy(alpha = 0.42f),
                                ObsidianNight.copy(alpha = 0.58f),
                                ObsidianNight.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (world != TimelineWorld.PLAZA_ANIMAS) {
                val skyColors = when (world) {
                    TimelineWorld.PREPARATORIA_CEMPASUCHIL -> listOf(
                        Color(0xFF281845),
                        Color(0xFF6A2E58),
                        Color(0xFFDE7A3C),
                        Color(0xFF140D24)
                    )
                    TimelineWorld.UMBRAL_CREPUSCULO -> listOf(
                        Color(0xFF0B0618),
                        Color(0xFF2D1654),
                        Color(0xFF471C68),
                        Color(0xFF0F091C)
                    )
                    TimelineWorld.SAKURA_ACADEMY -> listOf(
                        Color(0xFF1E173C),
                        Color(0xFF65356B),
                        Color(0xFFE07A9E),
                        Color(0xFF170F29)
                    )
                    TimelineWorld.RAINY_SHIBUYA -> listOf(
                        Color(0xFF080D1F),
                        Color(0xFF132245),
                        Color(0xFF211642),
                        Color(0xFF0B0917)
                    )
                    TimelineWorld.STARLIGHT_FESTIVAL -> listOf(
                        Color(0xFF070A1E),
                        Color(0xFF1A164A),
                        Color(0xFF311A5A),
                        Color(0xFF0D0819)
                    )
                    TimelineWorld.PLAZA_ANIMAS -> listOf(ObsidianNight, ObsidianNight)
                }
                drawRect(brush = Brush.verticalGradient(skyColors))

                // Atmospheric celestial moon or twilight sun glow
                val orbColor = when (world) {
                    TimelineWorld.PREPARATORIA_CEMPASUCHIL -> CempasuchilGold
                    TimelineWorld.SAKURA_ACADEMY -> SakuraRose
                    TimelineWorld.RAINY_SHIBUYA -> NeonCyan
                    else -> VioletRune
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbColor.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(w * 0.78f, h * 0.22f),
                        radius = w * 0.45f
                    ),
                    center = Offset(w * 0.78f, h * 0.22f),
                    radius = w * 0.45f
                )

                // Stylized school / city silhouette at horizon
                if (world == TimelineWorld.PREPARATORIA_CEMPASUCHIL || world == TimelineWorld.SAKURA_ACADEMY) {
                    val buildingTop = h * 0.48f
                    drawRect(
                        color = Color(0xFF150E26).copy(alpha = 0.72f),
                        topLeft = Offset(0f, buildingTop),
                        size = Size(w * 0.65f, h * 0.25f)
                    )
                    // Warm lit classroom windows
                    for (row in 0..1) {
                        for (col in 0..4) {
                            drawRoundRect(
                                color = SolarAmber.copy(alpha = 0.35f),
                                topLeft = Offset(w * 0.06f + col * (w * 0.11f), buildingTop + 26f + row * 52f),
                                size = Size(w * 0.07f, 34f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                }
            }

            // Animated particles: petals, neon rain, or starlight embers
            val particleColor = when (world) {
                TimelineWorld.PREPARATORIA_CEMPASUCHIL, TimelineWorld.PLAZA_ANIMAS -> CempasuchilGold
                TimelineWorld.SAKURA_ACADEMY -> SakuraRose
                TimelineWorld.RAINY_SHIBUYA -> NeonCyan
                else -> VioletRune
            }

            for (i in 0 until 22) {
                val seed = (i * 73 % 100) / 100f
                if (world == TimelineWorld.RAINY_SHIBUYA) {
                    val px = ((seed * w + drift * w * 0.12f) % w)
                    val py = (((i * 0.09f + drift * 2.2f) % 1.0f) * h)
                    drawLine(
                        color = particleColor.copy(alpha = 0.32f),
                        start = Offset(px, py),
                        end = Offset(px - 8f, py + 32f),
                        strokeWidth = 2f
                    )
                } else {
                    val px = ((seed * w + sin((drift * 2 * PI + i).toDouble()).toFloat() * 28f + w) % w)
                    val py = (((i * 0.07f + drift) % 1.0f) * h)
                    val r = 4f + (i % 4) * 2.2f
                    drawCircle(
                        color = particleColor.copy(alpha = 0.52f),
                        radius = r,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimeAvatarCanvas(
    hairStyle: HairStyle,
    hairColor: HairColorOption,
    eyeColor: EyeColorOption,
    outfitStyle: OutfitStyle,
    accessory: AccessoryOption,
    size: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    val bgGlow = when (outfitStyle) {
        OutfitStyle.MYSTIC_OBSIDIAN -> VioletRune
        OutfitStyle.SOLAR_EMBROIDERED -> CempasuchilGold
        OutfitStyle.SCHOOL_BLAZER -> SakuraRose
        OutfitStyle.NEON_STREETWEAR -> NeonCyan
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(bgGlow.copy(alpha = 0.28f), ObsidianCard)
                )
            )
            .border(2.dp, bgGlow.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val hair = Color(hairColor.hex)
            val hairTip = if (hairColor == HairColorOption.OBSIDIAN_VIOLET) VioletRune else hair.copy(alpha = 0.85f)
            val eye = Color(eyeColor.hex)
            val skin = Color(0xFFF6D6C4)

            // Back hair silhouette
            when (hairStyle) {
                HairStyle.LONG_FLOWING -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(hair, hairTip)),
                        topLeft = Offset(cx - w * 0.28f, h * 0.19f),
                        size = Size(w * 0.56f, h * 0.62f),
                        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                    )
                }
                HairStyle.HIGH_BRAID_BUN -> {
                    drawCircle(
                        color = hair,
                        radius = w * 0.14f,
                        center = Offset(cx, h * 0.17f)
                    )
                    drawCircle(
                        color = CrimsonRibbon,
                        radius = w * 0.14f,
                        center = Offset(cx, h * 0.17f),
                        style = Stroke(width = 5f)
                    )
                    drawRoundRect(
                        color = hair,
                        topLeft = Offset(cx - w * 0.24f, h * 0.22f),
                        size = Size(w * 0.48f, h * 0.36f),
                        cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
                    )
                }
                HairStyle.WAVY_BOB -> {
                    drawRoundRect(
                        color = hair,
                        topLeft = Offset(cx - w * 0.27f, h * 0.20f),
                        size = Size(w * 0.54f, h * 0.42f),
                        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                    )
                }
                HairStyle.SPIKY_LAYERED -> {
                    drawCircle(
                        color = hair,
                        radius = w * 0.26f,
                        center = Offset(cx, h * 0.38f)
                    )
                }
            }

            // Outfit / Shoulders
            val outfitPrimary = when (outfitStyle) {
                OutfitStyle.MYSTIC_OBSIDIAN -> Color(0xFF1D172B)
                OutfitStyle.SOLAR_EMBROIDERED -> Color(0xFFF6ECE8)
                OutfitStyle.SCHOOL_BLAZER -> Color(0xFF232C4B)
                OutfitStyle.NEON_STREETWEAR -> Color(0xFF251D3D)
            }
            val outfitAccent = when (outfitStyle) {
                OutfitStyle.MYSTIC_OBSIDIAN -> VioletRune
                OutfitStyle.SOLAR_EMBROIDERED -> CrimsonRibbon
                OutfitStyle.SCHOOL_BLAZER -> SakuraRose
                OutfitStyle.NEON_STREETWEAR -> NeonCyan
            }
            val torso = Path().apply {
                moveTo(cx - w * 0.34f, h * 0.96f)
                quadraticTo(cx - w * 0.26f, h * 0.67f, cx, h * 0.66f)
                quadraticTo(cx + w * 0.26f, h * 0.67f, cx + w * 0.34f, h * 0.96f)
                close()
            }
            drawPath(torso, color = outfitPrimary)
            drawLine(
                color = outfitAccent,
                start = Offset(cx - w * 0.10f, h * 0.72f),
                end = Offset(cx, h * 0.85f),
                strokeWidth = 5f
            )
            drawLine(
                color = outfitAccent,
                start = Offset(cx + w * 0.10f, h * 0.72f),
                end = Offset(cx, h * 0.85f),
                strokeWidth = 5f
            )

            // Neck & Anime Face
            drawRoundRect(
                color = skin,
                topLeft = Offset(cx - w * 0.06f, h * 0.56f),
                size = Size(w * 0.12f, h * 0.14f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawOval(
                color = skin,
                topLeft = Offset(cx - w * 0.19f, h * 0.24f),
                size = Size(w * 0.38f, h * 0.36f)
            )

            // Soft blush
            drawOval(
                color = SakuraRose.copy(alpha = 0.28f),
                topLeft = Offset(cx - w * 0.15f, h * 0.45f),
                size = Size(w * 0.09f, h * 0.04f)
            )
            drawOval(
                color = SakuraRose.copy(alpha = 0.28f),
                topLeft = Offset(cx + w * 0.06f, h * 0.45f),
                size = Size(w * 0.09f, h * 0.04f)
            )

            // Expressive Anime Eyes
            val eyeY = h * 0.42f
            for (dir in listOf(-1f, 1f)) {
                val ex = cx + dir * w * 0.085f
                drawOval(
                    color = Color.White,
                    topLeft = Offset(ex - w * 0.048f, eyeY - h * 0.036f),
                    size = Size(w * 0.096f, h * 0.072f)
                )
                drawCircle(
                    color = eye,
                    radius = w * 0.033f,
                    center = Offset(ex, eyeY)
                )
                drawCircle(
                    color = Color(0xFF1A1024),
                    radius = w * 0.015f,
                    center = Offset(ex, eyeY)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.011f,
                    center = Offset(ex - w * 0.012f, eyeY - h * 0.012f)
                )
            }

            // Smile
            drawArc(
                color = Color(0xFF9E5656),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.045f, h * 0.50f),
                size = Size(w * 0.09f, h * 0.04f),
                style = Stroke(width = 3.5f)
            )

            // Front anime bangs
            val bangs = Path().apply {
                moveTo(cx - w * 0.21f, h * 0.36f)
                quadraticTo(cx - w * 0.14f, h * 0.20f, cx, h * 0.22f)
                quadraticTo(cx + w * 0.14f, h * 0.20f, cx + w * 0.21f, h * 0.36f)
                lineTo(cx + w * 0.09f, h * 0.31f)
                lineTo(cx, h * 0.37f)
                lineTo(cx - w * 0.09f, h * 0.31f)
                close()
            }
            drawPath(bangs, color = hair)

            // Accessories
            when (accessory) {
                AccessoryOption.OBSIDIAN_SHARDS -> {
                    for (i in 0..2) {
                        val angle = (i * 45f - 20f) * (PI / 180.0)
                        val sx = cx + cos(angle).toFloat() * w * 0.34f
                        val sy = h * 0.42f + sin(angle).toFloat() * h * 0.16f
                        drawCircle(color = VioletRune, radius = 7f, center = Offset(sx, sy))
                    }
                }
                AccessoryOption.CEMPASUCHIL_RIBBON -> {
                    drawCircle(color = CempasuchilGold, radius = 11f, center = Offset(cx + w * 0.13f, h * 0.23f))
                    drawCircle(color = CrimsonRibbon, radius = 6f, center = Offset(cx + w * 0.13f, h * 0.23f))
                }
                AccessoryOption.STAR_HAIRPIN -> {
                    drawCircle(color = SolarAmber, radius = 9f, center = Offset(cx - w * 0.14f, h * 0.29f))
                }
                AccessoryOption.HEADPHONES -> {
                    drawArc(
                        color = NeonCyan,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.23f, h * 0.19f),
                        size = Size(w * 0.46f, h * 0.30f),
                        style = Stroke(width = 7f)
                    )
                }
                AccessoryOption.GLASSES -> {
                    drawCircle(color = SolarAmber, radius = w * 0.052f, center = Offset(cx - w * 0.085f, eyeY), style = Stroke(width = 3.5f))
                    drawCircle(color = SolarAmber, radius = w * 0.052f, center = Offset(cx + w * 0.085f, eyeY), style = Stroke(width = 3.5f))
                }
            }
        }
    }
}

@Composable
fun CharacterPortraitArt(
    role: CharacterRole,
    displayName: String,
    affinity: Int? = null,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = when (role) {
        CharacterRole.OBSIDIAN_GIRL -> VioletRune
        CharacterRole.SOLAR_GIRL -> CempasuchilGold
        CharacterRole.BEST_FRIEND -> SpiritTeal
        CharacterRole.HARU -> CempasuchilGold
        CharacterRole.REN -> VioletRune
        CharacterRole.SORA -> NeonCyan
        CharacterRole.MIKA -> SakuraRose
    }

    val drawableId = when (role) {
        CharacterRole.OBSIDIAN_GIRL -> R.drawable.img_girl_obsidian
        CharacterRole.SOLAR_GIRL -> R.drawable.img_girl_solar
        CharacterRole.BEST_FRIEND -> R.drawable.img_best_friend
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = if (isHighlighted) accent else ObsidianBorder
        ),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (drawableId != null) {
                    Image(
                        painter = painterResource(id = drawableId),
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Stylized KokoroVerse Anime Avatar Portrait
                    val (hs, hc, ec, out, acc) = when (role) {
                        CharacterRole.HARU -> Tuple5(HairStyle.SPIKY_LAYERED, HairColorOption.CHESTNUT_WARM, EyeColorOption.AMBER, OutfitStyle.SCHOOL_BLAZER, AccessoryOption.STAR_HAIRPIN)
                        CharacterRole.REN -> Tuple5(HairStyle.LONG_FLOWING, HairColorOption.SILVER_MOON, EyeColorOption.VIOLET, OutfitStyle.MYSTIC_OBSIDIAN, AccessoryOption.GLASSES)
                        CharacterRole.SORA -> Tuple5(HairStyle.LONG_FLOWING, HairColorOption.MIDNIGHT_BLUE, EyeColorOption.TEAL, OutfitStyle.SCHOOL_BLAZER, AccessoryOption.STAR_HAIRPIN)
                        else -> Tuple5(HairStyle.WAVY_BOB, HairColorOption.SAKURA_ROSE, EyeColorOption.EMERALD, OutfitStyle.NEON_STREETWEAR, AccessoryOption.HEADPHONES)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(accent.copy(alpha = 0.25f), ObsidianNight)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimeAvatarCanvas(
                            hairStyle = hs,
                            hairColor = hc,
                            eyeColor = ec,
                            outfitStyle = out,
                            accessory = acc,
                            size = 112.dp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (affinity != null) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = SakuraRose,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$affinity%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
