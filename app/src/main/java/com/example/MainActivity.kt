package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.AmbientMusicEngine
import com.example.data.GameRepository
import com.example.data.MultiverseAiEngine
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.configureAppCheck
import com.example.data.signOutUser
import com.example.model.AppLanguage
import com.example.model.GameMode
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CodexScreen
import com.example.ui.screens.EndingRevealScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.KokoroStudioScreen
import com.example.ui.screens.MultiverseStageScreen
import com.example.ui.screens.NocheMuertosStudioScreen
import com.example.ui.theme.NocheDeMuertosTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.GameViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST be configured before enableEdgeToEdge/setContent or any Firebase SDK calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            NocheDeMuertosTheme {
                MultiverseAppRoot()
            }
        }
    }
}

@Composable
private fun MultiverseAppRoot() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val musicEngine = remember { AmbientMusicEngine() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> musicEngine.start()
                Lifecycle.Event.ON_PAUSE -> musicEngine.release()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            musicEngine.release()
        }
    }

    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )
    var guestLanguage by remember { mutableStateOf(AppLanguage.ES) }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    if (currentUser == null) {
        AuthScreen(
            language = guestLanguage,
            onToggleLanguage = {
                guestLanguage = if (guestLanguage == AppLanguage.ES) AppLanguage.EN else AppLanguage.ES
            },
            onAuthSuccess = {}
        )
    } else {
        val user = currentUser!!
        key(user.uid) {
            val vm: GameViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val appCtx = context.applicationContext
                        val dbId = appCtx.getString(R.string.firestore_database_id)
                        GameViewModel(
                            repository = GameRepository(FirebaseFirestore.getInstance(dbId)),
                            aiEngine = MultiverseAiEngine(),
                            musicEngine = musicEngine,
                            currentUserId = user.uid
                        )
                    }
                }
            )

            // Hydrate profileState listener even on Hub so saved language/music settings apply immediately.
            vm.profileState.collectAsStateWithLifecycle()
            val screen by vm.screen.collectAsStateWithLifecycle()
            val language by vm.language.collectAsStateWithLifecycle()
            val musicEnabled by vm.musicEnabled.collectAsStateWithLifecycle()
            val musicVolumePct by vm.musicVolumePct.collectAsStateWithLifecycle()
            val runsState by vm.runsState.collectAsStateWithLifecycle()
            val endingsState by vm.endingsState.collectAsStateWithLifecycle()
            val nocheDraft by vm.nocheDraft.collectAsStateWithLifecycle()
            val kokoroDraft by vm.kokoroDraft.collectAsStateWithLifecycle()
            val activeRun by vm.activeRun.collectAsStateWithLifecycle()
            val aiTurnState by vm.aiTurnState.collectAsStateWithLifecycle()

            val signOutAction: () -> Unit = {
                signOutUser(credentialManager = credentialManager, scope = scope)
            }

            when (val current = screen) {
                AppScreen.Hub -> HubScreen(
                    language = language,
                    musicEnabled = musicEnabled,
                    musicVolumePct = musicVolumePct,
                    runsState = runsState,
                    endingsState = endingsState,
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleMusic = vm::toggleMusic,
                    onVolumeChange = vm::updateMusicVolume,
                    onSignOut = signOutAction,
                    onStartNocheMuertos = { vm.navigateTo(AppScreen.NocheMuertosStudio) },
                    onStartKokoroVerse = { vm.navigateTo(AppScreen.KokoroStudio) },
                    onResumeRun = vm::resumeRun,
                    onOpenCodex = { vm.navigateTo(AppScreen.Codex) }
                )

                AppScreen.NocheMuertosStudio -> NocheMuertosStudioScreen(
                    draft = nocheDraft,
                    language = language,
                    musicEnabled = musicEnabled,
                    musicVolumePct = musicVolumePct,
                    aiTurnState = aiTurnState,
                    onBack = { vm.navigateTo(AppScreen.Hub) },
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleMusic = vm::toggleMusic,
                    onVolumeChange = vm::updateMusicVolume,
                    onSelectGirlRole = vm::selectNocheGirlRole,
                    onInspireNames = vm::inspireNocheNames,
                    onUpdateDraft = vm::updateNocheDraft,
                    onStartGame = vm::startNocheMuertosRun
                )

                AppScreen.KokoroStudio -> KokoroStudioScreen(
                    draft = kokoroDraft,
                    language = language,
                    musicEnabled = musicEnabled,
                    musicVolumePct = musicVolumePct,
                    aiTurnState = aiTurnState,
                    onBack = { vm.navigateTo(AppScreen.Hub) },
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleMusic = vm::toggleMusic,
                    onVolumeChange = vm::updateMusicVolume,
                    onInspireName = vm::inspireKokoroName,
                    onUpdateDraft = vm::updateKokoroDraft,
                    onStartGame = vm::startKokoroVerseRun
                )

                AppScreen.MultiverseStage -> {
                    val run = activeRun
                    if (run != null) {
                        MultiverseStageScreen(
                            run = run,
                            language = language,
                            musicEnabled = musicEnabled,
                            musicVolumePct = musicVolumePct,
                            aiTurnState = aiTurnState,
                            onBack = { vm.navigateTo(AppScreen.Hub) },
                            onToggleLanguage = vm::toggleLanguage,
                            onToggleMusic = vm::toggleMusic,
                            onVolumeChange = vm::updateMusicVolume,
                            onChooseOption = vm::chooseOption,
                            onSubmitCustomAction = vm::submitCustomAction,
                            onJumpTimeline = vm::jumpToTimeline
                        )
                    } else {
                        vm.navigateTo(AppScreen.Hub)
                    }
                }

                is AppScreen.EndingReveal -> EndingRevealScreen(
                    ending = current.ending,
                    language = language,
                    musicEnabled = musicEnabled,
                    musicVolumePct = musicVolumePct,
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleMusic = vm::toggleMusic,
                    onVolumeChange = vm::updateMusicVolume,
                    onPlayAgainSameMode = { mode ->
                        vm.navigateTo(
                            if (mode == GameMode.NOCHE_MUERTOS) AppScreen.NocheMuertosStudio else AppScreen.KokoroStudio
                        )
                    },
                    onOpenCodex = { vm.navigateTo(AppScreen.Codex) },
                    onBackToHub = { vm.navigateTo(AppScreen.Hub) }
                )

                AppScreen.Codex -> CodexScreen(
                    endingsState = endingsState,
                    language = language,
                    musicEnabled = musicEnabled,
                    musicVolumePct = musicVolumePct,
                    onBack = { vm.navigateTo(AppScreen.Hub) },
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleMusic = vm::toggleMusic,
                    onVolumeChange = vm::updateMusicVolume
                )
            }
        }
    }
}
