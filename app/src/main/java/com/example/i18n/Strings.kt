package com.example.i18n

import com.example.model.AccessoryOption
import com.example.model.AppLanguage
import com.example.model.CharacterRole
import com.example.model.EndingCategory
import com.example.model.EyeColorOption
import com.example.model.HairColorOption
import com.example.model.HairStyle
import com.example.model.OutfitStyle
import com.example.model.PersonalityTrait
import com.example.model.RelationshipTone
import com.example.model.TimelineWorld

class AppStrings(val lang: AppLanguage) {
    private val isEs: Boolean get() = lang == AppLanguage.ES

    val game1Title get() = "El sello de la Noche de Muertos"
    val game1Subtitle get() = if (isEs) "2 chicas y su mejor amigo en un multiverso escolar y ancestral" else "2 girls & their best friend across a school & Spirit Night multiverse"
    val game2Title get() = "KokoroVerse: Sakura & Neón"
    val game2Subtitle get() = if (isEs) "Segundo juego • Avatar original y 4 intereses editables" else "Second game • Original avatar & 4 editable love interests"

    val signInTitle get() = if (isEs) "Cruza el Umbral del Multiverso" else "Cross the Multiverse Threshold"
    val signInBody get() = if (isEs) "Inicia sesión con Google para guardar tus avatares, nombres personalizados, partidas activas y finales desbloqueados." else "Sign in with Google to sync your custom avatars, character names, active runs, and unlocked endings."
    val signInButton get() = if (isEs) "Iniciar sesión con Google" else "Sign in with Google"
    val signOutLabel get() = if (isEs) "Salir" else "Sign out"

    val hubGreeting get() = if (isEs) "Elige tu Historia del Multiverso" else "Choose Your Multiverse Story"
    val continueRun get() = if (isEs) "Continuar partida" else "Continue run"
    val newRun get() = if (isEs) "Nueva partida" else "New game"
    val openCodex get() = if (isEs) "Códice de Finales" else "Endings Codex"
    val endingsCountLabel get() = if (isEs) "finales desbloqueados" else "unlocked endings"
    val musicLabel get() = if (isEs) "Música" else "Music"

    // Studio 1: Noche de Muertos
    val studio1Title get() = if (isEs) "Estudio: El sello de la Noche de Muertos" else "Studio: Seal of the Night of the Dead"
    val chooseProtagonistTitle get() = if (isEs) "1. Elige a cuál de las 2 chicas encarnas" else "1. Choose which of the 2 girls you play"
    val obsidianGirlTitle get() = if (isEs) "Portadora Obsidiana" else "Obsidian Bearer"
    val obsidianGirlDesc get() = if (isEs) "Fragmentos de obsidiana violeta, mirada intensa y secretos antiguos." else "Violet obsidian shards, fierce gaze & ancient secrets."
    val solarGirlTitle get() = if (isEs) "Portadora Solar" else "Solar Bearer"
    val solarGirlDesc get() = if (isEs) "Cintas trenzadas rojas, magia solar dorada y corazón valiente." else "Braided red ribbons, golden sun magic & brave heart."
    val customizeLookTitle get() = if (isEs) "Personaliza su estilo anime" else "Customize her anime style"
    val nameTrioTitle get() = if (isEs) "2. Nombra desde cero al trío" else "2. Name the trio from scratch"
    val nameTrioHint get() = if (isEs) "Escribe los nombres de las 2 chicas y su mejor amigo en común." else "Type the names for both girls and their mutual best friend."
    val obsidianNameLabel get() = if (isEs) "Nombre de Chica 1 (Obsidiana)" else "Girl 1 Name (Obsidian)"
    val solarNameLabel get() = if (isEs) "Nombre de Chica 2 (Solar)" else "Girl 2 Name (Solar)"
    val friendNameLabel get() = if (isEs) "Nombre de su Mejor Amigo de ambas" else "Their Mutual Best Friend's Name"
    val namePlaceholder get() = if (isEs) "Escribe un nombre..." else "Type a name..."
    val inspireNames get() = if (isEs) "Sugerir inspiración" else "Inspire names"
    val validationNamesError get() = if (isEs) "Escribe los 3 nombres y elige al menos 1 interés por personaje." else "Enter all 3 names and pick at least 1 interest per character."

    // Studio 2: KokoroVerse
    val studio2Title get() = if (isEs) "Estudio: KokoroVerse" else "Studio: KokoroVerse"
    val kokoroAvatarLabel get() = if (isEs) "Nombre de tu Avatar" else "Your Avatar's Name"
    val kokoroCastTitle get() = if (isEs) "2. Elige intereses amorosos y sus gustos" else "2. Pick love interests & edit their passions"
    val kokoroValidationError get() = if (isEs) "Escribe el nombre de tu avatar y activa al menos 1 interés amoroso." else "Enter your avatar name and enable at least 1 love interest."

    // Avatar & Interests shared
    val pronounsLabel get() = if (isEs) "Pronombres" else "Pronouns"
    val hairStyleLabel get() = if (isEs) "Peinado" else "Hairstyle"
    val hairColorLabel get() = if (isEs) "Color de cabello" else "Hair color"
    val eyeColorLabel get() = if (isEs) "Ojos" else "Eyes"
    val outfitLabel get() = if (isEs) "Atuendo" else "Outfit"
    val accessoryLabel get() = if (isEs) "Accesorio" else "Accessory"
    val personalityLabel get() = if (isEs) "Personalidad" else "Personality"
    val myInterestsLabel get() = if (isEs) "Tus intereses (hasta 3)" else "Your interests (up to 3)"
    val loveInterestToggle get() = if (isEs) "Interés amoroso activo" else "Active love interest"
    val characterInterestsLabel get() = if (isEs) "Intereses editables (1 a 4)" else "Editable interests (1 to 4)"
    val customInterestHint get() = if (isEs) "Añadir interés propio..." else "Add custom interest..."
    val addButton get() = if (isEs) "Añadir" else "Add"
    val toneLabel get() = if (isEs) "Tono de química" else "Chemistry tone"
    val startAdventure get() = if (isEs) "Abrir el Multiverso" else "Enter the Multiverse"
    val youBadge get() = if (isEs) "TÚ" else "YOU"

    // Stage & Gameplay
    val timelineSwitchTitle get() = if (isEs) "Saltar de línea temporal" else "Jump timeline"
    val affinityLabel get() = if (isEs) "Afinidad" else "Affinity"
    val chapterLabel get() = if (isEs) "Cap." else "Ch."
    val sceneLabel get() = if (isEs) "Escena" else "Scene"
    val customReplyHint get() = if (isEs) "O escribe tu propia acción/diálogo..." else "Or write your own action/line..."
    val sendAction get() = if (isEs) "Enviar" else "Send"
    val aiWeaving get() = if (isEs) "Tejiendo el destino del multiverso..." else "Weaving multiverse fate..."
    val retryButton get() = if (isEs) "Reintentar" else "Retry"
    val forceEndingHint get() = if (isEs) "Clímax cercano" else "Climax near"

    // Endings & Codex
    val endingUnlockedBanner get() = if (isEs) "FINAL DEL MULTIVERSO DESBLOQUEADO" else "MULTIVERSE ENDING UNLOCKED"
    val playAgainSame get() = if (isEs) "Nueva línea temporal" else "Play another timeline"
    val backToHub get() = if (isEs) "Volver al inicio" else "Back to hub"
    val filterAll get() = if (isEs) "Todos" else "All"
    val codexEmpty get() = if (isEs) "Aún no has desbloqueado finales. ¡Explora las líneas temporales para coleccionarlos!" else "No endings unlocked yet. Explore timelines to collect them!"

    val interestSuggestions: List<String> get() = if (isEs) {
        listOf(
            "Música indie", "Leyendas ancestrales", "Arte floral", "Astronomía",
            "Fotografía nocturna", "Kendo", "Repostería", "Bocetos manga",
            "Café de lluvia", "Té de jazmín", "Synthwave", "Guitarra acústica"
        )
    } else {
        listOf(
            "Indie music", "Ancient legends", "Floral art", "Astronomy",
            "Night photography", "Kendo", "Baking", "Manga sketching",
            "Rainy coffee", "Jasmine tea", "Synthwave", "Acoustic guitar"
        )
    }

    val pronounOptions: List<String> get() = if (isEs) {
        listOf("ella/she", "elle/they", "él/he")
    } else {
        listOf("she/her", "they/them", "he/him")
    }

    fun timelineName(world: TimelineWorld): String = when (world) {
        TimelineWorld.PREPARATORIA_CEMPASUCHIL -> if (isEs) "Preparatoria Cempasúchil" else "Cempasúchil High"
        TimelineWorld.PLAZA_ANIMAS -> if (isEs) "Plaza de las Ánimas" else "Plaza of Spirits"
        TimelineWorld.UMBRAL_CREPUSCULO -> if (isEs) "Umbral del Crepúsculo" else "Twilight Threshold"
        TimelineWorld.SAKURA_ACADEMY -> if (isEs) "Academia Sakura" else "Sakura Academy"
        TimelineWorld.RAINY_SHIBUYA -> if (isEs) "Shibuya bajo la Lluvia" else "Rainy Shibuya"
        TimelineWorld.STARLIGHT_FESTIVAL -> if (isEs) "Festival Estelar" else "Starlight Festival"
    }

    fun hairStyleName(style: HairStyle): String = when (style) {
        HairStyle.LONG_FLOWING -> if (isEs) "Largo suelto" else "Long flowing"
        HairStyle.HIGH_BRAID_BUN -> if (isEs) "Moño con trenzas" else "Braided high bun"
        HairStyle.WAVY_BOB -> if (isEs) "Bob ondulado" else "Wavy bob"
        HairStyle.SPIKY_LAYERED -> if (isEs) "Capas anime" else "Layered spiky"
    }

    fun hairColorName(color: HairColorOption): String = when (color) {
        HairColorOption.OBSIDIAN_VIOLET -> if (isEs) "Obsidiana violeta" else "Obsidian violet"
        HairColorOption.CHESTNUT_WARM -> if (isEs) "Castaño cálido" else "Warm chestnut"
        HairColorOption.SAKURA_ROSE -> if (isEs) "Rosa sakura" else "Sakura pink"
        HairColorOption.MIDNIGHT_BLUE -> if (isEs) "Azul noche" else "Midnight blue"
        HairColorOption.SILVER_MOON -> if (isEs) "Plata lunar" else "Moon silver"
    }

    fun eyeColorName(eye: EyeColorOption): String = when (eye) {
        EyeColorOption.AMBER -> if (isEs) "Ámbar" else "Amber"
        EyeColorOption.VIOLET -> if (isEs) "Violeta" else "Violet"
        EyeColorOption.TEAL -> if (isEs) "Turquesa" else "Teal"
        EyeColorOption.EMERALD -> if (isEs) "Esmeralda" else "Emerald"
        EyeColorOption.CRIMSON -> if (isEs) "Carmesí" else "Crimson"
    }

    fun outfitName(outfit: OutfitStyle): String = when (outfit) {
        OutfitStyle.MYSTIC_OBSIDIAN -> if (isEs) "Sello Obsidiana" else "Obsidian Seal"
        OutfitStyle.SOLAR_EMBROIDERED -> if (isEs) "Bordado Solar" else "Solar Embroidered"
        OutfitStyle.SCHOOL_BLAZER -> if (isEs) "Uniforme Escolar" else "School Blazer"
        OutfitStyle.NEON_STREETWEAR -> if (isEs) "Urbano Neón" else "Neon Street"
    }

    fun accessoryName(acc: AccessoryOption): String = when (acc) {
        AccessoryOption.OBSIDIAN_SHARDS -> if (isEs) "Runas Obsidiana" else "Obsidian Shards"
        AccessoryOption.CEMPASUCHIL_RIBBON -> if (isEs) "Cempasúchil y lazo" else "Marigold Ribbon"
        AccessoryOption.STAR_HAIRPIN -> if (isEs) "Broche Estelar" else "Star Hairpin"
        AccessoryOption.HEADPHONES -> if (isEs) "Audífonos" else "Headphones"
        AccessoryOption.GLASSES -> if (isEs) "Lentes" else "Glasses"
    }

    fun personalityName(trait: PersonalityTrait): String = when (trait) {
        PersonalityTrait.FIERCE -> if (isEs) "Decidida e intensa" else "Fierce & bold"
        PersonalityTrait.WARM -> if (isEs) "Cálida y protectora" else "Warm & caring"
        PersonalityTrait.DREAMER -> if (isEs) "Soñadora" else "Dreamer"
        PersonalityTrait.PLAYFUL -> if (isEs) "Ingeniosa y alegre" else "Playful & witty"
    }

    fun toneName(tone: RelationshipTone): String = when (tone) {
        RelationshipTone.ROMANTIC_TENSION -> if (isEs) "Tensión romántica" else "Romantic tension"
        RelationshipTone.WARM_DEVOTION -> if (isEs) "Devoción cálida" else "Warm devotion"
        RelationshipTone.PLAYFUL_RIVALRY -> if (isEs) "Rivalidad coqueta" else "Playful rivalry"
        RelationshipTone.MYSTERIOUS_FATE -> if (isEs) "Destino místico" else "Mystic fate"
    }

    fun endingCategoryName(cat: EndingCategory): String = when (cat) {
        EndingCategory.TRUE_ROMANCE -> if (isEs) "Romance Verdadero" else "True Romance"
        EndingCategory.SWEET_BOND -> if (isEs) "Vínculo Dulce" else "Sweet Bond"
        EndingCategory.DRAMATIC_TWIST -> if (isEs) "Giro Dramático" else "Dramatic Twist"
        EndingCategory.MULTIVERSE_PARADOX -> if (isEs) "Paradoja del Multiverso" else "Multiverse Paradox"
    }

    fun kokoroBio(role: CharacterRole): String = when (role) {
        CharacterRole.HARU -> if (isEs) "Músico cálido de la azotea escolar" else "Warm rooftop acoustic musician"
        CharacterRole.REN -> if (isEs) "Artista enigmático del consejo estudiantil" else "Enigmatic student council artist"
        CharacterRole.SORA -> if (isEs) "Fotógrafa luminosa de estrellas y festivales" else "Radiant stargazer & festival photographer"
        CharacterRole.MIKA -> if (isEs) "Productora synthwave de cafeterías bajo la lluvia" else "Rainy cafe synthwave producer"
        else -> ""
    }
}
