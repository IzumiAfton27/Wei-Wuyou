package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Translate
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.GameMode
import com.example.model.MultiverseRun
import com.example.model.TimelineWorld
import com.example.model.UiState
import com.example.model.UnlockedEnding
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
fun AuthScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = remember(language) { AppStrings(language) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = TimelineWorld.PLAZA_ANIMAS)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, VioletRune.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("auth_language_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = "Language", tint = SolarAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(language.code.uppercase(), style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                    }
                }
            }

            Spacer(Modifier.weight(0.5f))

            // Trio circular showcase
            Row(
                horizontalArrangement = Arrangement.spacedBy((-14).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_girl_obsidian),
                    contentDescription = "Obsidian Girl",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                )
                Image(
                    painter = painterResource(id = R.drawable.img_girl_solar),
                    contentDescription = "Solar Girl",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(106.dp)
                        .clip(CircleShape)
                )
                Image(
                    painter = painterResource(id = R.drawable.img_best_friend),
                    contentDescription = "Best Friend",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = strings.game1Title,
                style = MaterialTheme.typography.displayLarge,
                color = SolarAmber,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.game1Subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ObsidianCard.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.widthIn(max = 480.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.signInTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.signInBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (errorMessage != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CempasuchilGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = ObsidianNight,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = strings.signInButton,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun HubScreen(
    language: AppLanguage,
    musicEnabled: Boolean,
    musicVolumePct: Int,
    runsState: UiState<List<MultiverseRun>>,
    endingsState: UiState<List<UnlockedEnding>>,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSignOut: () -> Unit,
    onStartNocheMuertos: () -> Unit,
    onStartKokoroVerse: () -> Unit,
    onResumeRun: (MultiverseRun) -> Unit,
    onOpenCodex: () -> Unit
) {
    val strings = remember(language) { AppStrings(language) }
    val activeRuns = (runsState as? UiState.Success)?.data?.filter { it.status == "active" }.orEmpty()
    val activeNoche = activeRuns.firstOrNull { it.gameMode == GameMode.NOCHE_MUERTOS.id }
    val activeKokoro = activeRuns.firstOrNull { it.gameMode == GameMode.KOKOROVERSE.id }
    val unlockedCount = (endingsState as? UiState.Success)?.data?.size ?: 0

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineBackdropCanvas(world = TimelineWorld.PLAZA_ANIMAS)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            TopHudBar(
                title = strings.game1Title,
                language = language,
                musicEnabled = musicEnabled,
                musicVolumePct = musicVolumePct,
                strings = strings,
                showBack = false,
                onBack = {},
                onToggleLanguage = onToggleLanguage,
                onToggleMusic = onToggleMusic,
                onVolumeChange = onVolumeChange,
                onSignOut = onSignOut
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = strings.hubGreeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SolarAmber
                    )

                    // JUEGO 1: El sello de la Noche de Muertos
                    GameModeCard(
                        title = strings.game1Title,
                        subtitle = strings.game1Subtitle,
                        accent = CempasuchilGold,
                        badgeText = if (language == AppLanguage.ES) "HISTORIA PRINCIPAL" else "MAIN STORY",
                        activeRun = activeNoche,
                        strings = strings,
                        showTrioPreview = true,
                        onNewGame = onStartNocheMuertos,
                        onContinue = { activeNoche?.let(onResumeRun) },
                        newButtonTag = "hub_start_noche_muertos",
                        continueButtonTag = "hub_continue_noche_muertos"
                    )

                    // JUEGO 2: KokoroVerse (Segundo juego)
                    GameModeCard(
                        title = strings.game2Title,
                        subtitle = strings.game2Subtitle,
                        accent = SakuraRose,
                        badgeText = if (language == AppLanguage.ES) "SEGUNDO JUEGO" else "SECOND GAME",
                        activeRun = activeKokoro,
                        strings = strings,
                        showTrioPreview = false,
                        onNewGame = onStartKokoroVerse,
                        onContinue = { activeKokoro?.let(onResumeRun) },
                        newButtonTag = "hub_start_kokoroverse",
                        continueButtonTag = "hub_continue_kokoroverse"
                    )

                    // Códice de Finales
                    Surface(
                        onClick = onOpenCodex,
                        shape = RoundedCornerShape(22.dp),
                        color = ObsidianCard.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SpiritTeal.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_codex_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SpiritTeal.copy(alpha = 0.18f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CollectionsBookmark,
                                        contentDescription = strings.openCodex,
                                        tint = SpiritTeal
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.openCodex,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$unlockedCount ${strings.endingsCountLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SpiritTeal
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SolarAmber
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun GameModeCard(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    badgeText: String,
    activeRun: MultiverseRun?,
    strings: AppStrings,
    showTrioPreview: Boolean,
    onNewGame: () -> Unit,
    onContinue: () -> Unit,
    newButtonTag: String,
    continueButtonTag: String
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianCard.copy(alpha = 0.90f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.18f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            if (showTrioPreview) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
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
                                Brush.horizontalGradient(
                                    listOf(ObsidianNight.copy(alpha = 0.72f), ObsidianNight.copy(alpha = 0.35f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_girl_obsidian),
                            contentDescription = "Chica Obsidiana",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Image(
                            painter = painterResource(id = R.drawable.img_girl_solar),
                            contentDescription = "Chica Solar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Image(
                            painter = painterResource(id = R.drawable.img_best_friend),
                            contentDescription = "Mejor Amigo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNewGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianNight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(newButtonTag)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.newRun, fontWeight = FontWeight.Bold)
                }

                if (activeRun != null) {
                    OutlinedButton(
                        onClick = onContinue,
                        border = BorderStroke(1.5.dp, NeonCyan),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(continueButtonTag)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.continueRun, color = NeonCyan, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
