package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientMusicEngine
import com.example.data.GameRepository
import com.example.data.MultiverseAiEngine
import com.example.model.AccessoryOption
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.EyeColorOption
import com.example.model.GameMode
import com.example.model.HairColorOption
import com.example.model.HairStyle
import com.example.model.MultiverseRun
import com.example.model.OutfitStyle
import com.example.model.PersonalityTrait
import com.example.model.ProtagonistRole
import com.example.model.RelationshipTone
import com.example.model.TimelineWorld
import com.example.model.UiState
import com.example.model.UnlockedEnding
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Hub : AppScreen
    data object NocheMuertosStudio : AppScreen
    data object KokoroStudio : AppScreen
    data object MultiverseStage : AppScreen
    data class EndingReveal(val ending: UnlockedEnding) : AppScreen
    data object Codex : AppScreen
}

sealed interface AiTurnState {
    data object Idle : AiTurnState
    data class Generating(val partialChars: Int = 0) : AiTurnState
    data class Error(val message: String, val retryAction: (() -> Unit)? = null) : AiTurnState
}

data class NocheMuertosDraft(
    val protagonistRole: ProtagonistRole = ProtagonistRole.OBSIDIAN_GIRL,
    val obsidianName: String = "",
    val solarName: String = "",
    val friendName: String = "",
    val pronouns: String = "ella/she",
    val hairStyle: HairStyle = HairStyle.LONG_FLOWING,
    val hairColor: HairColorOption = HairColorOption.OBSIDIAN_VIOLET,
    val eyeColor: EyeColorOption = EyeColorOption.AMBER,
    val outfitStyle: OutfitStyle = OutfitStyle.MYSTIC_OBSIDIAN,
    val accessory: AccessoryOption = AccessoryOption.OBSIDIAN_SHARDS,
    val personality: PersonalityTrait = PersonalityTrait.FIERCE,
    val avatarInterests: List<String> = listOf("Música indie", "Leyendas ancestrales"),
    val activeLoveInterests: Set<CharacterRole> = setOf(CharacterRole.SOLAR_GIRL, CharacterRole.BEST_FRIEND),
    val characterInterests: Map<CharacterRole, List<String>> = mapOf(
        CharacterRole.OBSIDIAN_GIRL to listOf("Leyendas ancestrales", "Música indie"),
        CharacterRole.SOLAR_GIRL to listOf("Arte floral", "Astronomía"),
        CharacterRole.BEST_FRIEND to listOf("Kendo", "Fotografía nocturna")
    ),
    val characterTones: Map<CharacterRole, RelationshipTone> = mapOf(
        CharacterRole.OBSIDIAN_GIRL to RelationshipTone.MYSTERIOUS_FATE,
        CharacterRole.SOLAR_GIRL to RelationshipTone.WARM_DEVOTION,
        CharacterRole.BEST_FRIEND to RelationshipTone.ROMANTIC_TENSION
    ),
    val validationError: String? = null
)

data class KokoroDraft(
    val avatarName: String = "",
    val pronouns: String = "elle/they",
    val hairStyle: HairStyle = HairStyle.WAVY_BOB,
    val hairColor: HairColorOption = HairColorOption.SAKURA_ROSE,
    val eyeColor: EyeColorOption = EyeColorOption.TEAL,
    val outfitStyle: OutfitStyle = OutfitStyle.SCHOOL_BLAZER,
    val accessory: AccessoryOption = AccessoryOption.STAR_HAIRPIN,
    val personality: PersonalityTrait = PersonalityTrait.DREAMER,
    val avatarInterests: List<String> = listOf("Música indie", "Astronomía"),
    val activeLoveInterests: Set<CharacterRole> = setOf(
        CharacterRole.HARU,
        CharacterRole.REN,
        CharacterRole.SORA,
        CharacterRole.MIKA
    ),
    val characterInterests: Map<CharacterRole, List<String>> = mapOf(
        CharacterRole.HARU to listOf("Guitarra acústica", "Composición"),
        CharacterRole.REN to listOf("Bocetos manga", "Café de lluvia"),
        CharacterRole.SORA to listOf("Astronomía", "Té de jazmín"),
        CharacterRole.MIKA to listOf("Synthwave", "Repostería")
    ),
    val characterTones: Map<CharacterRole, RelationshipTone> = mapOf(
        CharacterRole.HARU to RelationshipTone.WARM_DEVOTION,
        CharacterRole.REN to RelationshipTone.MYSTERIOUS_FATE,
        CharacterRole.SORA to RelationshipTone.ROMANTIC_TENSION,
        CharacterRole.MIKA to RelationshipTone.PLAYFUL_RIVALRY
    ),
    val validationError: String? = null
)

class GameViewModel(
    private val repository: GameRepository,
    private val aiEngine: MultiverseAiEngine,
    private val musicEngine: AmbientMusicEngine,
    private val currentUserId: String
) : ViewModel() {

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Hub)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.ES)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _musicVolumePct = MutableStateFlow(70)
    val musicVolumePct: StateFlow<Int> = _musicVolumePct.asStateFlow()

    private val _nocheDraft = MutableStateFlow(NocheMuertosDraft())
    val nocheDraft: StateFlow<NocheMuertosDraft> = _nocheDraft.asStateFlow()

    private val _kokoroDraft = MutableStateFlow(KokoroDraft())
    val kokoroDraft: StateFlow<KokoroDraft> = _kokoroDraft.asStateFlow()

    private val _activeRun = MutableStateFlow<MultiverseRun?>(null)
    val activeRun: StateFlow<MultiverseRun?> = _activeRun.asStateFlow()

    private val _aiTurnState = MutableStateFlow<AiTurnState>(AiTurnState.Idle)
    val aiTurnState: StateFlow<AiTurnState> = _aiTurnState.asStateFlow()

    private val _operationError = MutableStateFlow<String?>(null)
    val operationError: StateFlow<String?> = _operationError.asStateFlow()

    private var profileHydrated = false

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { profile ->
            if (profile != null && !profileHydrated) {
                profileHydrated = true
                _language.value = AppLanguage.fromCode(profile.language)
                _musicEnabled.value = profile.musicEnabled
                _musicVolumePct.value = profile.musicVolumePct.toInt().coerceIn(0, 100)
                musicEngine.setEnabled(profile.musicEnabled)
                musicEngine.setVolume(profile.musicVolumePct.toInt())
                _nocheDraft.update { d ->
                    d.copy(
                        protagonistRole = ProtagonistRole.fromId(profile.protagonistRole)
                            .takeIf { it == ProtagonistRole.OBSIDIAN_GIRL || it == ProtagonistRole.SOLAR_GIRL }
                            ?: ProtagonistRole.OBSIDIAN_GIRL,
                        obsidianName = profile.obsidianName,
                        solarName = profile.solarName,
                        friendName = profile.friendName,
                        pronouns = profile.pronouns,
                        hairStyle = HairStyle.fromNameSafe(profile.hairStyle),
                        hairColor = HairColorOption.fromNameSafe(profile.hairColor),
                        eyeColor = EyeColorOption.fromNameSafe(profile.eyeColor),
                        outfitStyle = OutfitStyle.fromNameSafe(profile.outfitStyle),
                        accessory = AccessoryOption.fromNameSafe(profile.accessory),
                        personality = PersonalityTrait.fromNameSafe(profile.personality),
                        avatarInterests = profile.avatarInterests.ifEmpty { d.avatarInterests }
                    )
                }
                _kokoroDraft.update { d ->
                    d.copy(
                        avatarName = profile.kokoroAvatarName,
                        pronouns = profile.pronouns,
                        hairStyle = HairStyle.fromNameSafe(profile.hairStyle),
                        hairColor = HairColorOption.fromNameSafe(profile.hairColor),
                        eyeColor = EyeColorOption.fromNameSafe(profile.eyeColor),
                        outfitStyle = OutfitStyle.fromNameSafe(profile.outfitStyle),
                        accessory = AccessoryOption.fromNameSafe(profile.accessory),
                        personality = PersonalityTrait.fromNameSafe(profile.personality),
                        avatarInterests = profile.avatarInterests.ifEmpty { d.avatarInterests }
                    )
                }
            }
            UiState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val runsState: StateFlow<UiState<List<MultiverseRun>>> = repository.observeRuns(currentUserId)
        .map<List<MultiverseRun>, UiState<List<MultiverseRun>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing runs", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load runs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val endingsState: StateFlow<UiState<List<UnlockedEnding>>> = repository.observeEndings(currentUserId)
        .map<List<UnlockedEnding>, UiState<List<UnlockedEnding>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing endings", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load endings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun navigateTo(target: AppScreen) {
        _operationError.value = null
        _aiTurnState.value = AiTurnState.Idle
        _screen.value = target
        when (target) {
            AppScreen.Hub, AppScreen.NocheMuertosStudio, AppScreen.Codex -> {
                musicEngine.setTimeline(TimelineWorld.PLAZA_ANIMAS)
            }
            AppScreen.KokoroStudio -> {
                musicEngine.setTimeline(TimelineWorld.SAKURA_ACADEMY)
            }
            AppScreen.MultiverseStage -> {
                _activeRun.value?.let {
                    musicEngine.setTimeline(TimelineWorld.fromId(it.currentTimeline, GameMode.fromId(it.gameMode)))
                }
            }
            is AppScreen.EndingReveal -> {
                musicEngine.setTimeline(TimelineWorld.fromId(target.ending.timeline, GameMode.fromId(target.ending.gameMode)))
            }
        }
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.ES) AppLanguage.EN else AppLanguage.ES
        _language.value = next
        persistPreferences()
    }

    fun toggleMusic() {
        val next = !_musicEnabled.value
        _musicEnabled.value = next
        musicEngine.setEnabled(next)
        persistPreferences()
    }

    fun updateMusicVolume(pct: Int) {
        val clamped = pct.coerceIn(0, 100)
        _musicVolumePct.value = clamped
        musicEngine.setVolume(clamped)
        persistPreferences()
    }

    private fun persistPreferences() {
        viewModelScope.launch {
            val d = _nocheDraft.value
            val k = _kokoroDraft.value
            repository.saveProfile(
                UserProfile(
                    userId = currentUserId,
                    language = _language.value.code,
                    protagonistRole = d.protagonistRole.id,
                    obsidianName = d.obsidianName.trim(),
                    solarName = d.solarName.trim(),
                    friendName = d.friendName.trim(),
                    kokoroAvatarName = k.avatarName.trim(),
                    pronouns = d.pronouns,
                    hairStyle = d.hairStyle.name,
                    hairColor = d.hairColor.name,
                    eyeColor = d.eyeColor.name,
                    outfitStyle = d.outfitStyle.name,
                    accessory = d.accessory.name,
                    personality = d.personality.name,
                    avatarInterests = d.avatarInterests,
                    musicEnabled = _musicEnabled.value,
                    musicVolumePct = _musicVolumePct.value.toLong()
                )
            )
        }
    }

    fun updateNocheDraft(transform: (NocheMuertosDraft) -> NocheMuertosDraft) {
        _nocheDraft.update { transform(it).copy(validationError = null) }
    }

    fun selectNocheGirlRole(role: ProtagonistRole) {
        _nocheDraft.update { current ->
            val otherGirl = if (role == ProtagonistRole.OBSIDIAN_GIRL) CharacterRole.SOLAR_GIRL else CharacterRole.OBSIDIAN_GIRL
            val lookDefaults = if (role == ProtagonistRole.OBSIDIAN_GIRL) {
                current.copy(
                    protagonistRole = role,
                    hairStyle = HairStyle.LONG_FLOWING,
                    hairColor = HairColorOption.OBSIDIAN_VIOLET,
                    outfitStyle = OutfitStyle.MYSTIC_OBSIDIAN,
                    accessory = AccessoryOption.OBSIDIAN_SHARDS,
                    activeLoveInterests = setOf(otherGirl, CharacterRole.BEST_FRIEND),
                    validationError = null
                )
            } else {
                current.copy(
                    protagonistRole = role,
                    hairStyle = HairStyle.HIGH_BRAID_BUN,
                    hairColor = HairColorOption.CHESTNUT_WARM,
                    outfitStyle = OutfitStyle.SOLAR_EMBROIDERED,
                    accessory = AccessoryOption.CEMPASUCHIL_RIBBON,
                    activeLoveInterests = setOf(otherGirl, CharacterRole.BEST_FRIEND),
                    validationError = null
                )
            }
            lookDefaults
        }
    }

    fun inspireNocheNames() {
        val suggestions = listOf(
            Triple("Valeria", "Ximena", "Mateo"),
            Triple("Luna", "Valentina", "Diego"),
            Triple("Camila", "Renata", "Santiago")
        ).random()
        _nocheDraft.update {
            it.copy(
                obsidianName = suggestions.first,
                solarName = suggestions.second,
                friendName = suggestions.third,
                validationError = null
            )
        }
    }

    fun updateKokoroDraft(transform: (KokoroDraft) -> KokoroDraft) {
        _kokoroDraft.update { transform(it).copy(validationError = null) }
    }

    fun inspireKokoroName() {
        val names = listOf("Akira", "Hana", "Kuro", "Aoi", "Yuki")
        _kokoroDraft.update { it.copy(avatarName = names.random(), validationError = null) }
    }

    fun resumeRun(run: MultiverseRun) {
        _activeRun.value = run
        val mode = GameMode.fromId(run.gameMode)
        musicEngine.setTimeline(TimelineWorld.fromId(run.currentTimeline, mode))
        navigateTo(AppScreen.MultiverseStage)
    }

    fun startNocheMuertosRun(errorMessage: String) {
        val d = _nocheDraft.value
        val obs = d.obsidianName.trim()
        val sol = d.solarName.trim()
        val fri = d.friendName.trim()
        val obsInt = d.characterInterests[CharacterRole.OBSIDIAN_GIRL].orEmpty()
        val solInt = d.characterInterests[CharacterRole.SOLAR_GIRL].orEmpty()
        val friInt = d.characterInterests[CharacterRole.BEST_FRIEND].orEmpty()

        if (obs.isBlank() || sol.isBlank() || fri.isBlank() || obsInt.isEmpty() || solInt.isEmpty() || friInt.isEmpty()) {
            _nocheDraft.update { it.copy(validationError = errorMessage) }
            return
        }

        val otherGirl = if (d.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) CharacterRole.SOLAR_GIRL else CharacterRole.OBSIDIAN_GIRL
        val activeLove = d.activeLoveInterests.filter { it == otherGirl || it == CharacterRole.BEST_FRIEND }
            .ifEmpty { listOf(otherGirl, CharacterRole.BEST_FRIEND) }
            .map { it.id }

        val protagonistName = if (d.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) obs else sol
        val partnerGirlName = if (d.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) sol else obs
        val lang = _language.value
        val isEs = lang == AppLanguage.ES

        val openingNarration = if (isEs) {
            "El patio de la Preparatoria Cempasúchil se tiñe de naranja y violeta. En la mano de $protagonistName vibra una runa antigua mientras $partnerGirlName y $fri se acercan corriendo bajo los primeros pétalos."
        } else {
            "Cempasúchil High's courtyard glows in amber and violet twilight. An ancient seal trembles in $protagonistName's palm as $partnerGirlName and $fri rush over beneath drifting petals."
        }
        val openingDialogue = if (isEs) {
            "\"¿Sentiste eso, $protagonistName? El sello de la Noche de Muertos acaba de abrir una grieta justo detrás de nuestro salón... y parece responder a nosotros tres.\""
        } else {
            "\"Did you feel that, $protagonistName? The Seal of the Night of the Dead just opened a rift right behind our classroom... and it's resonating with the three of us.\""
        }

        val choices = if (isEs) {
            listOf(
                Triple("Tomar la mano de $partnerGirlName y cruzar juntas", otherGirl.id, TimelineWorld.PLAZA_ANIMAS.id),
                Triple("Acercarte a $fri y compartir tu presentimiento", CharacterRole.BEST_FRIEND.id, TimelineWorld.PREPARATORIA_CEMPASUCHIL.id),
                Triple("Unir los dos sellos hacia el Umbral del Crepúsculo", activeLove.first(), TimelineWorld.UMBRAL_CREPUSCULO.id)
            )
        } else {
            listOf(
                Triple("Take $partnerGirlName's hand and step across together", otherGirl.id, TimelineWorld.PLAZA_ANIMAS.id),
                Triple("Lean closer to $fri and share what you felt", CharacterRole.BEST_FRIEND.id, TimelineWorld.PREPARATORIA_CEMPASUCHIL.id),
                Triple("Blend both seals toward the Twilight Threshold", activeLove.first(), TimelineWorld.UMBRAL_CREPUSCULO.id)
            )
        }

        val initialRun = MultiverseRun(
            userId = currentUserId,
            gameMode = GameMode.NOCHE_MUERTOS.id,
            status = "active",
            language = lang.code,
            protagonistRole = d.protagonistRole.id,
            protagonistName = protagonistName,
            castNames = mapOf(
                CharacterRole.OBSIDIAN_GIRL.id to obs,
                CharacterRole.SOLAR_GIRL.id to sol,
                CharacterRole.BEST_FRIEND.id to fri
            ),
            pronouns = d.pronouns,
            hairStyle = d.hairStyle.name,
            hairColor = d.hairColor.name,
            eyeColor = d.eyeColor.name,
            outfitStyle = d.outfitStyle.name,
            accessory = d.accessory.name,
            personality = d.personality.name,
            avatarInterests = d.avatarInterests.take(3).ifEmpty { listOf("Leyendas") },
            activeLoveInterests = activeLove,
            characterInterests = mapOf(
                CharacterRole.OBSIDIAN_GIRL.id to if (d.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) d.avatarInterests else obsInt,
                CharacterRole.SOLAR_GIRL.id to if (d.protagonistRole == ProtagonistRole.SOLAR_GIRL) d.avatarInterests else solInt,
                CharacterRole.BEST_FRIEND.id to friInt
            ),
            characterTones = mapOf(
                CharacterRole.OBSIDIAN_GIRL.id to (d.characterTones[CharacterRole.OBSIDIAN_GIRL]?.id ?: RelationshipTone.MYSTERIOUS_FATE.id),
                CharacterRole.SOLAR_GIRL.id to (d.characterTones[CharacterRole.SOLAR_GIRL]?.id ?: RelationshipTone.WARM_DEVOTION.id),
                CharacterRole.BEST_FRIEND.id to (d.characterTones[CharacterRole.BEST_FRIEND]?.id ?: RelationshipTone.ROMANTIC_TENSION.id)
            ),
            affinities = mapOf(
                CharacterRole.OBSIDIAN_GIRL.id to if (d.protagonistRole == ProtagonistRole.OBSIDIAN_GIRL) 0L else 25L,
                CharacterRole.SOLAR_GIRL.id to if (d.protagonistRole == ProtagonistRole.SOLAR_GIRL) 0L else 25L,
                CharacterRole.BEST_FRIEND.id to 25L
            ),
            currentTimeline = TimelineWorld.PREPARATORIA_CEMPASUCHIL.id,
            chapterNumber = 1L,
            sceneCount = 1L,
            currentSpeaker = fri,
            currentSpeakerRole = CharacterRole.BEST_FRIEND.id,
            currentEmotion = "surprised",
            currentDialogue = openingDialogue,
            currentNarration = openingNarration,
            choiceLabels = choices.map { it.first },
            choiceTargets = choices.map { it.second },
            choiceAffinities = listOf(10L, 10L, 12L),
            choiceTimelines = choices.map { it.third },
            storyLog = listOf("Inicio en Preparatoria Cempasúchil ($obs, $sol, $fri)")
        )

        launchNewRun(initialRun)
    }

    fun startKokoroVerseRun(errorMessage: String) {
        val k = _kokoroDraft.value
        val avatar = k.avatarName.trim()
        if (avatar.isBlank() || k.activeLoveInterests.isEmpty()) {
            _kokoroDraft.update { it.copy(validationError = errorMessage) }
            return
        }
        val lang = _language.value
        val isEs = lang == AppLanguage.ES
        val activeIds = k.activeLoveInterests.map { it.id }
        val leadRole = k.activeLoveInterests.first()
        val leadName = leadRole.id.replaceFirstChar { it.uppercase() }

        val openingNarration = if (isEs) {
            "Pétalos de cerezo cruzan el cielo de Academia Sakura mientras el Reloj del Multiverso despierta en el bolsillo de $avatar."
        } else {
            "Cherry blossom petals drift across Sakura Academy as the Multiverse Watch hums awake in $avatar's pocket."
        }
        val openingDialogue = if (isEs) {
            "\"Sabía que nos volveríamos a encontrar en esta línea temporal, $avatar. ¿Empezamos aquí o saltamos a Shibuya bajo la lluvia?\""
        } else {
            "\"I knew we'd cross paths again in this timeline, $avatar. Should we stay here or leap into Rainy Shibuya?\""
        }

        val choices = if (isEs) {
            listOf(
                Triple("Conversar con $leadName sobre sus pasiones", leadRole.id, TimelineWorld.SAKURA_ACADEMY.id),
                Triple("Saltar a una cafetería en Shibuya bajo la lluvia", activeIds.getOrElse(1) { leadRole.id }, TimelineWorld.RAINY_SHIBUYA.id),
                Triple("Explorar el Festival Estelar nocturno", activeIds.last(), TimelineWorld.STARLIGHT_FESTIVAL.id)
            )
        } else {
            listOf(
                Triple("Talk with $leadName about shared passions", leadRole.id, TimelineWorld.SAKURA_ACADEMY.id),
                Triple("Jump to a rainy Shibuya neon cafe", activeIds.getOrElse(1) { leadRole.id }, TimelineWorld.RAINY_SHIBUYA.id),
                Triple("Explore the Starlight Festival night sky", activeIds.last(), TimelineWorld.STARLIGHT_FESTIVAL.id)
            )
        }

        val initialRun = MultiverseRun(
            userId = currentUserId,
            gameMode = GameMode.KOKOROVERSE.id,
            status = "active",
            language = lang.code,
            protagonistRole = ProtagonistRole.CUSTOM_AVATAR.id,
            protagonistName = avatar,
            castNames = mapOf(
                CharacterRole.HARU.id to "Haru",
                CharacterRole.REN.id to "Ren",
                CharacterRole.SORA.id to "Sora",
                CharacterRole.MIKA.id to "Mika"
            ),
            pronouns = k.pronouns,
            hairStyle = k.hairStyle.name,
            hairColor = k.hairColor.name,
            eyeColor = k.eyeColor.name,
            outfitStyle = k.outfitStyle.name,
            accessory = k.accessory.name,
            personality = k.personality.name,
            avatarInterests = k.avatarInterests.take(3).ifEmpty { listOf("Música indie") },
            activeLoveInterests = activeIds,
            characterInterests = mapOf(
                CharacterRole.HARU.id to k.characterInterests[CharacterRole.HARU].orEmpty().ifEmpty { listOf("Guitarra acústica") },
                CharacterRole.REN.id to k.characterInterests[CharacterRole.REN].orEmpty().ifEmpty { listOf("Bocetos manga") },
                CharacterRole.SORA.id to k.characterInterests[CharacterRole.SORA].orEmpty().ifEmpty { listOf("Astronomía") },
                CharacterRole.MIKA.id to k.characterInterests[CharacterRole.MIKA].orEmpty().ifEmpty { listOf("Synthwave") }
            ),
            characterTones = mapOf(
                CharacterRole.HARU.id to (k.characterTones[CharacterRole.HARU]?.id ?: RelationshipTone.WARM_DEVOTION.id),
                CharacterRole.REN.id to (k.characterTones[CharacterRole.REN]?.id ?: RelationshipTone.MYSTERIOUS_FATE.id),
                CharacterRole.SORA.id to (k.characterTones[CharacterRole.SORA]?.id ?: RelationshipTone.ROMANTIC_TENSION.id),
                CharacterRole.MIKA.id to (k.characterTones[CharacterRole.MIKA]?.id ?: RelationshipTone.PLAYFUL_RIVALRY.id)
            ),
            affinities = mapOf(
                CharacterRole.HARU.id to 25L,
                CharacterRole.REN.id to 20L,
                CharacterRole.SORA.id to 22L,
                CharacterRole.MIKA.id to 20L
            ),
            currentTimeline = TimelineWorld.SAKURA_ACADEMY.id,
            chapterNumber = 1L,
            sceneCount = 1L,
            currentSpeaker = leadName,
            currentSpeakerRole = leadRole.id,
            currentEmotion = "warm",
            currentDialogue = openingDialogue,
            currentNarration = openingNarration,
            choiceLabels = choices.map { it.first },
            choiceTargets = choices.map { it.second },
            choiceAffinities = listOf(10L, 10L, 10L),
            choiceTimelines = choices.map { it.third },
            storyLog = listOf("Inicio en Academia Sakura ($avatar)")
        )

        launchNewRun(initialRun)
    }

    private fun launchNewRun(initialRun: MultiverseRun) {
        viewModelScope.launch {
            _aiTurnState.value = AiTurnState.Generating(0)
            persistPreferences()
            val result = repository.createRun(initialRun)
            result.onSuccess { newId ->
                val savedRun = initialRun.copy(id = newId)
                _activeRun.value = savedRun
                _aiTurnState.value = AiTurnState.Idle
                musicEngine.setTimeline(TimelineWorld.fromId(savedRun.currentTimeline, GameMode.fromId(savedRun.gameMode)))
                _screen.value = AppScreen.MultiverseStage
            }.onFailure { err ->
                _aiTurnState.value = AiTurnState.Error(err.localizedMessage ?: "Could not start game")
                _operationError.value = err.localizedMessage
            }
        }
    }

    fun chooseOption(index: Int) {
        val run = _activeRun.value ?: return
        if (_aiTurnState.value is AiTurnState.Generating) return
        val label = run.choiceLabels.getOrElse(index) { return }
        val target = run.choiceTargets.getOrElse(index) { run.activeLoveInterests.firstOrNull() ?: "best_friend" }
        val delta = run.choiceAffinities.getOrElse(index) { 8L }
        val nextTlId = run.choiceTimelines.getOrElse(index) { run.currentTimeline }
        val mode = GameMode.fromId(run.gameMode)
        val nextTimeline = TimelineWorld.fromId(nextTlId, mode)

        advanceStory(
            run = run,
            playerAction = label,
            targetRole = target,
            affinityGain = delta,
            targetTimeline = nextTimeline
        )
    }

    fun submitCustomAction(actionText: String) {
        val trimmed = actionText.trim()
        val run = _activeRun.value ?: return
        if (trimmed.isBlank() || _aiTurnState.value is AiTurnState.Generating) return
        val mode = GameMode.fromId(run.gameMode)
        val currentTl = TimelineWorld.fromId(run.currentTimeline, mode)
        val target = run.activeLoveInterests.firstOrNull() ?: run.castNames.keys.first()
        advanceStory(
            run = run,
            playerAction = trimmed,
            targetRole = target,
            affinityGain = 9L,
            targetTimeline = currentTl
        )
    }

    fun jumpToTimeline(targetTimeline: TimelineWorld) {
        val run = _activeRun.value ?: return
        if (_aiTurnState.value is AiTurnState.Generating) return
        val isEs = _language.value == AppLanguage.ES
        val action = if (isEs) {
            "Saltar a la línea temporal: ${targetTimeline.id}"
        } else {
            "Leap to timeline: ${targetTimeline.id}"
        }
        val target = run.activeLoveInterests.firstOrNull() ?: run.castNames.keys.first()
        advanceStory(
            run = run,
            playerAction = action,
            targetRole = target,
            affinityGain = 6L,
            targetTimeline = targetTimeline
        )
    }

    private fun advanceStory(
        run: MultiverseRun,
        playerAction: String,
        targetRole: String,
        affinityGain: Long,
        targetTimeline: TimelineWorld
    ) {
        viewModelScope.launch {
            _aiTurnState.value = AiTurnState.Generating(0)
            musicEngine.setTimeline(targetTimeline)

            val updatedAffinities = run.affinities.toMutableMap()
            if (targetRole in updatedAffinities && targetRole != run.protagonistRole) {
                updatedAffinities[targetRole] = ((updatedAffinities[targetRole] ?: 20L) + affinityGain).coerceIn(0L, 100L)
            }

            try {
                val scene = aiEngine.generateNextScene(
                    run = run.copy(affinities = updatedAffinities),
                    playerAction = playerAction,
                    targetTimeline = targetTimeline,
                    language = _language.value,
                    onStreamingText = { partial ->
                        _aiTurnState.value = AiTurnState.Generating(partial.length)
                    }
                )

                val nextSceneCount = run.sceneCount + 1L
                val nextChapter = ((nextSceneCount - 1L) / 3L) + 1L
                val updatedLog = (run.storyLog + playerAction.take(120)).takeLast(28)

                val updatedRun = run.copy(
                    language = _language.value.code,
                    affinities = updatedAffinities,
                    currentTimeline = targetTimeline.id,
                    chapterNumber = nextChapter.coerceIn(1L, 20L),
                    sceneCount = nextSceneCount,
                    currentSpeaker = scene.speakerName,
                    currentSpeakerRole = scene.speakerRole,
                    currentEmotion = scene.emotion,
                    currentDialogue = scene.dialogue,
                    currentNarration = scene.narration,
                    choiceLabels = scene.choices.map { it.label },
                    choiceTargets = scene.choices.map { it.targetRole },
                    choiceAffinities = scene.choices.map { it.affinityDelta.toLong() },
                    choiceTimelines = scene.choices.map { it.nextTimeline },
                    storyLog = updatedLog
                )

                if (scene.triggersEnding || nextSceneCount >= 8L) {
                    val ending = UnlockedEnding(
                        userId = currentUserId,
                        runId = run.id,
                        gameMode = run.gameMode,
                        title = scene.endingTitle.ifBlank {
                            if (_language.value == AppLanguage.ES) "Eco Eterno del Multiverso" else "Eternal Multiverse Echo"
                        },
                        category = scene.endingCategory,
                        protagonistRole = run.protagonistRole,
                        protagonistName = run.protagonistName,
                        partnerRole = scene.endingPartnerRole,
                        partnerName = scene.endingPartnerName,
                        timeline = targetTimeline.id,
                        summary = scene.endingSummary.ifBlank { scene.narration },
                        language = _language.value.code
                    )
                    val endResult = repository.unlockEndingAndCompleteRun(
                        run = updatedRun.copy(status = "completed"),
                        ending = ending
                    )
                    endResult.onSuccess { endingId ->
                        val savedEnding = ending.copy(id = endingId)
                        _activeRun.value = updatedRun.copy(status = "completed", endingId = endingId)
                        _aiTurnState.value = AiTurnState.Idle
                        _screen.value = AppScreen.EndingReveal(savedEnding)
                    }.onFailure { err ->
                        _aiTurnState.value = AiTurnState.Error(
                            message = err.localizedMessage ?: "Failed to save ending",
                            retryAction = { advanceStory(run, playerAction, targetRole, affinityGain, targetTimeline) }
                        )
                    }
                } else {
                    val saveRes = repository.updateRunProgress(updatedRun)
                    saveRes.onSuccess {
                        _activeRun.value = updatedRun
                        _aiTurnState.value = AiTurnState.Idle
                    }.onFailure { err ->
                        _aiTurnState.value = AiTurnState.Error(
                            message = err.localizedMessage ?: "Failed to save scene",
                            retryAction = { advanceStory(run, playerAction, targetRole, affinityGain, targetTimeline) }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiTurnState.value = AiTurnState.Error(
                    message = if (_language.value == AppLanguage.ES) {
                        "La conexión con el multiverso tardó demasiado. Intenta de nuevo."
                    } else {
                        "Multiverse generation timed out. Please try again."
                    },
                    retryAction = { advanceStory(run, playerAction, targetRole, affinityGain, targetTimeline) }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiTurnState.value = AiTurnState.Error(
                    message = e.localizedMessage ?: "Generation failed.",
                    retryAction = { advanceStory(run, playerAction, targetRole, affinityGain, targetTimeline) }
                )
            }
        }
    }

    private companion object {
        const val TAG = "GameViewModel"
    }
}
