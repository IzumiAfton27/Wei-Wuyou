package com.example.data

import android.util.Log
import com.example.model.AppLanguage
import com.example.model.GameMode
import com.example.model.GeneratedChoice
import com.example.model.GeneratedScene
import com.example.model.MultiverseRun
import com.example.model.TimelineWorld
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MultiverseAiEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class MultiverseAiEngine {
    private val sceneSchema = Schema.obj(
        properties = mapOf(
            "speakerName" to Schema.string(description = "Name of character speaking, or Narrator/Narrador"),
            "speakerRole" to Schema.string(
                description = "One of: obsidian_girl, solar_girl, best_friend, haru, ren, sora, mika, narrator"
            ),
            "emotion" to Schema.string(description = "One of: warm, blush, fierce, surprised, mysterious, tender"),
            "narration" to Schema.string(description = "Atmospheric anime narration in 1-2 sentences"),
            "dialogue" to Schema.string(description = "Expressive character dialogue in 1-3 sentences"),
            "choices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Action choice button text, max 60 chars"),
                        "targetRole" to Schema.string(description = "Character role affected by this choice"),
                        "affinityDelta" to Schema.integer(description = "Affinity gain between 4 and 15"),
                        "nextTimeline" to Schema.string(description = "Timeline id for the next scene")
                    )
                ),
                description = "2 or 3 compelling branching choices"
            ),
            "triggersEnding" to Schema.boolean(description = "True ONLY if the story reaches a climax ending now"),
            "endingTitle" to Schema.string(description = "Poetic ending title if triggersEnding is true, else empty"),
            "endingCategory" to Schema.string(
                description = "One of: true_romance, sweet_bond, dramatic_twist, multiverse_paradox"
            ),
            "endingPartnerRole" to Schema.string(description = "Partner character role or trio_bond / ensemble"),
            "endingPartnerName" to Schema.string(description = "Partner character name"),
            "endingSummary" to Schema.string(description = "Emotional 2-3 sentence epilogue if triggersEnding is true")
        ),
        optionalProperties = listOf("endingTitle", "endingCategory", "endingPartnerRole", "endingPartnerName", "endingSummary")
    )

    private val sharedSystemInstruction: Content = content {
        text(
            """
            You are the narrative director of an interactive PG-13 anime romance multiverse visual novel.
            Rules:
            - Keep all romance, tension, humor, and supernatural mystery strictly PG-13, heartfelt, poetic, and expressive.
            - Always weave the player's customized avatar, character names, and edited character interests directly into dialogue and choices.
            - Write in the exact requested language ('es' = natural Spanish, 'en' = natural English).
            - Never return empty dialogue or narration. Keep each scene vivid, concise, and emotionally engaging.
            - When triggersEnding is true (typically around sceneCount >= 6 or when asked for climax), deliver a satisfying unique ending matching the highest-affinity character or multiverse paradox!
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = sceneSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = sharedSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = sharedSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateNextScene(
        run: MultiverseRun,
        playerAction: String,
        targetTimeline: TimelineWorld,
        language: AppLanguage,
        onStreamingText: (String) -> Unit
    ): GeneratedScene {
        val prompt = buildScenePrompt(run, playerAction, targetTimeline, language)
        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamingText(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }
        return parseSceneJson(rawJson, run, targetTimeline)
    }

    private fun buildScenePrompt(
        run: MultiverseRun,
        playerAction: String,
        targetTimeline: TimelineWorld,
        language: AppLanguage
    ): String {
        val mode = GameMode.fromId(run.gameMode)
        val validTimelines = TimelineWorld.forMode(mode).joinToString(", ") { it.id }
        val castLines = run.castNames.entries.joinToString("\n") { (role, name) ->
            val interests = run.characterInterests[role].orEmpty().joinToString(", ")
            val tone = run.characterTones[role] ?: "warm"
            val affinity = run.affinities[role] ?: 20L
            val activeTag = if (role in run.activeLoveInterests) "LOVE_INTEREST" else if (role == run.protagonistRole) "PROTAGONIST" else "COMPANION"
            "- role=$role, name=$name [$activeTag], tone=$tone, affinity=$affinity/100, interests=[$interests]"
        }
        val shouldConclude = run.sceneCount >= 6
        val historyTail = run.storyLog.takeLast(5).joinToString(" -> ")

        return """
            GameMode: ${run.gameMode}
            OutputLanguage: ${language.code}
            Protagonist: ${run.protagonistName} (role=${run.protagonistRole}, pronouns=${run.pronouns}, personality=${run.personality}, look=${run.hairStyle}/${run.hairColor}, interests=${run.avatarInterests.joinToString(", ")})
            CurrentTimeline: ${targetTimeline.id} (Allowed nextTimeline ids: $validTimelines)
            Chapter: ${run.chapterNumber}, SceneNumber: ${run.sceneCount + 1}
            ShouldReachEndingNow: $shouldConclude (if true, set triggersEnding=true and craft a memorable ending!)
            Cast & Editable Interests:
            $castLines
            RecentStoryBeats: $historyTail
            PlayerActionJustTaken: "$playerAction"

            Generate the next interactive visual novel scene in raw JSON matching the schema.
            In speakerRole, use ONLY one of the cast roles above or "narrator".
            Reference the edited interests naturally in the scene when affinities match!
            Provide 3 distinct choices (at least one offering a timeline jump if not triggersEnding).
        """.trimIndent()
    }

    private fun parseSceneJson(
        jsonText: String,
        run: MultiverseRun,
        targetTimeline: TimelineWorld
    ): GeneratedScene {
        val obj = JSONObject(jsonText)
        val mode = GameMode.fromId(run.gameMode)
        val validTimelines = TimelineWorld.forMode(mode).map { it.id }.toSet()
        val allowedRoles = run.castNames.keys + "narrator"

        val rawRole = obj.optString("speakerRole", "narrator")
        val speakerRole = if (rawRole in allowedRoles) rawRole else "narrator"
        val defaultSpeaker = run.castNames[speakerRole] ?: if (run.language == "en") "Narrator" else "Narrador"
        val speakerName = obj.optString("speakerName", defaultSpeaker).ifBlank { defaultSpeaker }
        val emotion = obj.optString("emotion", "warm").ifBlank { "warm" }
        val narration = obj.optString("narration", "").ifBlank { "..." }
        val dialogue = obj.optString("dialogue", "").ifBlank { "..." }

        val choicesArr = obj.optJSONArray("choices")
        val fallbackTarget = run.activeLoveInterests.firstOrNull() ?: run.castNames.keys.first()
        val choices = mutableListOf<GeneratedChoice>()
        if (choicesArr != null) {
            for (i in 0 until minOf(choicesArr.length(), 3)) {
                val c = choicesArr.optJSONObject(i) ?: continue
                val label = c.optString("label", "").trim()
                if (label.isNotEmpty()) {
                    val target = c.optString("targetRole", fallbackTarget)
                    val safeTarget = if (target in run.castNames.keys) target else fallbackTarget
                    val delta = c.optInt("affinityDelta", 8).coerceIn(2, 18)
                    val nextTl = c.optString("nextTimeline", targetTimeline.id)
                    val safeTl = if (nextTl in validTimelines) nextTl else targetTimeline.id
                    choices.add(GeneratedChoice(label.take(70), safeTarget, delta, safeTl))
                }
            }
        }

        val triggersEnding = obj.optBoolean("triggersEnding", false)
        val endingCategoryRaw = obj.optString("endingCategory", "true_romance")
        val safeCategory = if (endingCategoryRaw in setOf("true_romance", "sweet_bond", "dramatic_twist", "multiverse_paradox")) {
            endingCategoryRaw
        } else {
            "true_romance"
        }
        val partnerRoleRaw = obj.optString("endingPartnerRole", fallbackTarget)
        val safePartnerRole = if (partnerRoleRaw in run.castNames.keys || partnerRoleRaw == "trio_bond" || partnerRoleRaw == "ensemble") {
            partnerRoleRaw
        } else {
            fallbackTarget
        }
        val defaultPartnerName = run.castNames[safePartnerRole] ?: run.castNames.values.firstOrNull() ?: "Multiverso"

        return GeneratedScene(
            speakerName = speakerName.take(50),
            speakerRole = speakerRole,
            emotion = emotion.take(32),
            narration = narration.take(1900),
            dialogue = dialogue.take(1900),
            choices = choices,
            triggersEnding = triggersEnding,
            endingTitle = obj.optString("endingTitle", "").take(95),
            endingCategory = safeCategory,
            endingPartnerRole = safePartnerRole,
            endingPartnerName = obj.optString("endingPartnerName", defaultPartnerName).ifBlank { defaultPartnerName }.take(40),
            endingSummary = obj.optString("endingSummary", narration).take(1400)
        )
    }
}
