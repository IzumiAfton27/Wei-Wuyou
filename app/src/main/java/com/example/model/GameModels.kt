package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String) {
    ES("es"),
    EN("en");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code == raw } ?: ES
    }
}

enum class GameMode(val id: String) {
    NOCHE_MUERTOS("noche_muertos"),
    KOKOROVERSE("kokoroverse");

    companion object {
        fun fromId(raw: String?): GameMode =
            entries.firstOrNull { it.id == raw } ?: NOCHE_MUERTOS
    }
}

enum class ProtagonistRole(val id: String) {
    OBSIDIAN_GIRL("obsidian_girl"),
    SOLAR_GIRL("solar_girl"),
    CUSTOM_AVATAR("custom_avatar");

    companion object {
        fun fromId(raw: String?): ProtagonistRole =
            entries.firstOrNull { it.id == raw } ?: OBSIDIAN_GIRL
    }
}

enum class CharacterRole(val id: String) {
    OBSIDIAN_GIRL("obsidian_girl"),
    SOLAR_GIRL("solar_girl"),
    BEST_FRIEND("best_friend"),
    HARU("haru"),
    REN("ren"),
    SORA("sora"),
    MIKA("mika");

    companion object {
        fun fromId(raw: String?): CharacterRole? =
            entries.firstOrNull { it.id == raw }
    }
}

enum class TimelineWorld(val id: String, val mode: GameMode) {
    PREPARATORIA_CEMPASUCHIL("preparatoria_cempasuchil", GameMode.NOCHE_MUERTOS),
    PLAZA_ANIMAS("plaza_animas", GameMode.NOCHE_MUERTOS),
    UMBRAL_CREPUSCULO("umbral_crepusculo", GameMode.NOCHE_MUERTOS),
    SAKURA_ACADEMY("sakura_academy", GameMode.KOKOROVERSE),
    RAINY_SHIBUYA("rainy_shibuya", GameMode.KOKOROVERSE),
    STARLIGHT_FESTIVAL("starlight_festival", GameMode.KOKOROVERSE);

    companion object {
        fun fromId(raw: String?, fallbackMode: GameMode = GameMode.NOCHE_MUERTOS): TimelineWorld =
            entries.firstOrNull { it.id == raw } ?: defaultFor(fallbackMode)

        fun defaultFor(mode: GameMode): TimelineWorld = when (mode) {
            GameMode.NOCHE_MUERTOS -> PREPARATORIA_CEMPASUCHIL
            GameMode.KOKOROVERSE -> SAKURA_ACADEMY
        }

        fun forMode(mode: GameMode): List<TimelineWorld> =
            entries.filter { it.mode == mode }
    }
}

enum class HairStyle {
    LONG_FLOWING,
    HIGH_BRAID_BUN,
    WAVY_BOB,
    SPIKY_LAYERED;

    companion object {
        fun fromNameSafe(raw: String?): HairStyle =
            entries.firstOrNull { it.name == raw } ?: LONG_FLOWING
    }
}

enum class HairColorOption(val hex: Long) {
    OBSIDIAN_VIOLET(0xFF2D194D),
    CHESTNUT_WARM(0xFF5A3324),
    SAKURA_ROSE(0xFFE6709C),
    MIDNIGHT_BLUE(0xFF1E3266),
    SILVER_MOON(0xFFB8B4D9);

    companion object {
        fun fromNameSafe(raw: String?): HairColorOption =
            entries.firstOrNull { it.name == raw } ?: OBSIDIAN_VIOLET
    }
}

enum class EyeColorOption(val hex: Long) {
    AMBER(0xFFE58C24),
    VIOLET(0xFF9C5BFF),
    TEAL(0xFF25C9B0),
    EMERALD(0xFF34B875),
    CRIMSON(0xFFD93E58);

    companion object {
        fun fromNameSafe(raw: String?): EyeColorOption =
            entries.firstOrNull { it.name == raw } ?: AMBER
    }
}

enum class OutfitStyle {
    MYSTIC_OBSIDIAN,
    SOLAR_EMBROIDERED,
    SCHOOL_BLAZER,
    NEON_STREETWEAR;

    companion object {
        fun fromNameSafe(raw: String?): OutfitStyle =
            entries.firstOrNull { it.name == raw } ?: MYSTIC_OBSIDIAN
    }
}

enum class AccessoryOption {
    OBSIDIAN_SHARDS,
    CEMPASUCHIL_RIBBON,
    STAR_HAIRPIN,
    HEADPHONES,
    GLASSES;

    companion object {
        fun fromNameSafe(raw: String?): AccessoryOption =
            entries.firstOrNull { it.name == raw } ?: OBSIDIAN_SHARDS
    }
}

enum class PersonalityTrait {
    FIERCE,
    WARM,
    DREAMER,
    PLAYFUL;

    companion object {
        fun fromNameSafe(raw: String?): PersonalityTrait =
            entries.firstOrNull { it.name == raw } ?: FIERCE
    }
}

enum class RelationshipTone(val id: String) {
    ROMANTIC_TENSION("romantic_tension"),
    WARM_DEVOTION("warm_devotion"),
    PLAYFUL_RIVALRY("playful_rivalry"),
    MYSTERIOUS_FATE("mysterious_fate");

    companion object {
        fun fromId(raw: String?): RelationshipTone =
            entries.firstOrNull { it.id == raw } ?: ROMANTIC_TENSION
    }
}

enum class EndingCategory(val id: String) {
    TRUE_ROMANCE("true_romance"),
    SWEET_BOND("sweet_bond"),
    DRAMATIC_TWIST("dramatic_twist"),
    MULTIVERSE_PARADOX("multiverse_paradox");

    companion object {
        fun fromId(raw: String?): EndingCategory =
            entries.firstOrNull { it.id == raw } ?: TRUE_ROMANCE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val language: String = AppLanguage.ES.code,
    val protagonistRole: String = ProtagonistRole.OBSIDIAN_GIRL.id,
    val obsidianName: String = "",
    val solarName: String = "",
    val friendName: String = "",
    val kokoroAvatarName: String = "",
    val pronouns: String = "ella/she",
    val hairStyle: String = HairStyle.LONG_FLOWING.name,
    val hairColor: String = HairColorOption.OBSIDIAN_VIOLET.name,
    val eyeColor: String = EyeColorOption.AMBER.name,
    val outfitStyle: String = OutfitStyle.MYSTIC_OBSIDIAN.name,
    val accessory: String = AccessoryOption.OBSIDIAN_SHARDS.name,
    val personality: String = PersonalityTrait.FIERCE.name,
    val avatarInterests: List<String> = listOf("Música indie", "Leyendas"),
    val musicEnabled: Boolean = true,
    val musicVolumePct: Long = 70L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MultiverseRun(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameMode: String = GameMode.NOCHE_MUERTOS.id,
    val status: String = "active",
    val language: String = AppLanguage.ES.code,
    val protagonistRole: String = ProtagonistRole.OBSIDIAN_GIRL.id,
    val protagonistName: String = "",
    val castNames: Map<String, String> = emptyMap(),
    val pronouns: String = "ella/she",
    val hairStyle: String = HairStyle.LONG_FLOWING.name,
    val hairColor: String = HairColorOption.OBSIDIAN_VIOLET.name,
    val eyeColor: String = EyeColorOption.AMBER.name,
    val outfitStyle: String = OutfitStyle.MYSTIC_OBSIDIAN.name,
    val accessory: String = AccessoryOption.OBSIDIAN_SHARDS.name,
    val personality: String = PersonalityTrait.FIERCE.name,
    val avatarInterests: List<String> = emptyList(),
    val activeLoveInterests: List<String> = emptyList(),
    val characterInterests: Map<String, List<String>> = emptyMap(),
    val characterTones: Map<String, String> = emptyMap(),
    val affinities: Map<String, Long> = emptyMap(),
    val currentTimeline: String = TimelineWorld.PREPARATORIA_CEMPASUCHIL.id,
    val chapterNumber: Long = 1L,
    val sceneCount: Long = 1L,
    val currentSpeaker: String = "",
    val currentSpeakerRole: String = "narrator",
    val currentEmotion: String = "warm",
    val currentDialogue: String = "",
    val currentNarration: String = "",
    val choiceLabels: List<String> = emptyList(),
    val choiceTargets: List<String> = emptyList(),
    val choiceAffinities: List<Long> = emptyList(),
    val choiceTimelines: List<String> = emptyList(),
    val storyLog: List<String> = emptyList(),
    val endingId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UnlockedEnding(
    @DocumentId val id: String = "",
    val userId: String = "",
    val runId: String = "",
    val gameMode: String = GameMode.NOCHE_MUERTOS.id,
    val title: String = "",
    val category: String = EndingCategory.TRUE_ROMANCE.id,
    val protagonistRole: String = ProtagonistRole.OBSIDIAN_GIRL.id,
    val protagonistName: String = "",
    val partnerRole: String = "best_friend",
    val partnerName: String = "",
    val timeline: String = TimelineWorld.PLAZA_ANIMAS.id,
    val summary: String = "",
    val language: String = AppLanguage.ES.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GeneratedChoice(
    val label: String,
    val targetRole: String,
    val affinityDelta: Int,
    val nextTimeline: String
)

data class GeneratedScene(
    val speakerName: String,
    val speakerRole: String,
    val emotion: String,
    val narration: String,
    val dialogue: String,
    val choices: List<GeneratedChoice>,
    val triggersEnding: Boolean,
    val endingTitle: String,
    val endingCategory: String,
    val endingPartnerRole: String,
    val endingPartnerName: String,
    val endingSummary: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
