package com.example.data

import android.content.Context
import com.example.R
import com.example.model.MultiverseRun
import com.example.model.UnlockedEnding
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRuns(userId: String): Flow<List<MultiverseRun>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/runs"
        emitAll(
            db.collection("users").document(uid).collection("runs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MultiverseRun::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeEndings(userId: String): Flow<List<UnlockedEnding>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/endings"
        emitAll(
            db.collection("users").document(uid).collection("endings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UnlockedEnding::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "language" to profile.language,
                        "protagonistRole" to profile.protagonistRole,
                        "obsidianName" to profile.obsidianName.take(30),
                        "solarName" to profile.solarName.take(30),
                        "friendName" to profile.friendName.take(30),
                        "kokoroAvatarName" to profile.kokoroAvatarName.take(30),
                        "pronouns" to profile.pronouns.take(24).ifBlank { "ella/she" },
                        "hairStyle" to profile.hairStyle.take(32),
                        "hairColor" to profile.hairColor.take(32),
                        "eyeColor" to profile.eyeColor.take(32),
                        "outfitStyle" to profile.outfitStyle.take(32),
                        "accessory" to profile.accessory.take(32),
                        "personality" to profile.personality.take(32),
                        "avatarInterests" to profile.avatarInterests.take(3).ifEmpty { listOf("Música") },
                        "musicEnabled" to profile.musicEnabled,
                        "musicVolumePct" to profile.musicVolumePct.coerceIn(0L, 100L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "language" to profile.language,
                        "protagonistRole" to profile.protagonistRole,
                        "obsidianName" to profile.obsidianName.take(30),
                        "solarName" to profile.solarName.take(30),
                        "friendName" to profile.friendName.take(30),
                        "kokoroAvatarName" to profile.kokoroAvatarName.take(30),
                        "pronouns" to profile.pronouns.take(24).ifBlank { "ella/she" },
                        "hairStyle" to profile.hairStyle.take(32),
                        "hairColor" to profile.hairColor.take(32),
                        "eyeColor" to profile.eyeColor.take(32),
                        "outfitStyle" to profile.outfitStyle.take(32),
                        "accessory" to profile.accessory.take(32),
                        "personality" to profile.personality.take(32),
                        "avatarInterests" to profile.avatarInterests.take(3).ifEmpty { listOf("Música") },
                        "musicEnabled" to profile.musicEnabled,
                        "musicVolumePct" to profile.musicVolumePct.coerceIn(0L, 100L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createRun(run: MultiverseRun): Result<String> {
        val uidOrNull = auth.currentUser?.uid
        var docPath = "users/${uidOrNull ?: "unauthenticated"}/runs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("runs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "gameMode" to run.gameMode,
                "status" to "active",
                "language" to run.language,
                "protagonistRole" to run.protagonistRole,
                "protagonistName" to run.protagonistName.take(30),
                "castNames" to run.castNames,
                "pronouns" to run.pronouns.take(24),
                "hairStyle" to run.hairStyle.take(32),
                "hairColor" to run.hairColor.take(32),
                "eyeColor" to run.eyeColor.take(32),
                "outfitStyle" to run.outfitStyle.take(32),
                "accessory" to run.accessory.take(32),
                "personality" to run.personality.take(32),
                "avatarInterests" to run.avatarInterests.take(3),
                "activeLoveInterests" to run.activeLoveInterests.take(4),
                "characterInterests" to run.characterInterests,
                "characterTones" to run.characterTones,
                "affinities" to run.affinities,
                "currentTimeline" to run.currentTimeline,
                "chapterNumber" to run.chapterNumber.coerceIn(1L, 20L),
                "sceneCount" to run.sceneCount.coerceIn(0L, 100L),
                "currentSpeaker" to run.currentSpeaker.take(50),
                "currentSpeakerRole" to run.currentSpeakerRole,
                "currentEmotion" to run.currentEmotion.take(32),
                "currentDialogue" to run.currentDialogue.take(2000),
                "currentNarration" to run.currentNarration.take(2000),
                "choiceLabels" to run.choiceLabels.take(4),
                "choiceTargets" to run.choiceTargets.take(4),
                "choiceAffinities" to run.choiceAffinities.take(4),
                "choiceTimelines" to run.choiceTimelines.take(4),
                "storyLog" to run.storyLog.takeLast(30),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateRunProgress(run: MultiverseRun): Result<Unit> {
        val uidOrNull = auth.currentUser?.uid
        val docPath = "users/${uidOrNull ?: "unauthenticated"}/runs/${run.id}"
        return try {
            val uid = requireUserId()
            require(run.id.isNotBlank()) { "Run ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("runs").document(run.id)
            val updates = mutableMapOf<String, Any>(
                "status" to run.status,
                "language" to run.language,
                "affinities" to run.affinities,
                "currentTimeline" to run.currentTimeline,
                "chapterNumber" to run.chapterNumber.coerceIn(1L, 20L),
                "sceneCount" to run.sceneCount.coerceIn(0L, 100L),
                "currentSpeaker" to run.currentSpeaker.take(50),
                "currentSpeakerRole" to run.currentSpeakerRole,
                "currentEmotion" to run.currentEmotion.take(32),
                "currentDialogue" to run.currentDialogue.take(2000),
                "currentNarration" to run.currentNarration.take(2000),
                "choiceLabels" to run.choiceLabels.take(4),
                "choiceTargets" to run.choiceTargets.take(4),
                "choiceAffinities" to run.choiceAffinities.take(4),
                "choiceTimelines" to run.choiceTimelines.take(4),
                "storyLog" to run.storyLog.takeLast(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            run.endingId?.let { updates["endingId"] = it }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unlockEndingAndCompleteRun(
        run: MultiverseRun,
        ending: UnlockedEnding
    ): Result<String> {
        val uidOrNull = auth.currentUser?.uid
        var path = "users/${uidOrNull ?: "unauthenticated"}/endings"
        return try {
            val uid = requireUserId()
            require(run.id.isNotBlank()) { "Run ID must not be blank" }
            val endingRef = db.collection("users").document(uid).collection("endings").document()
            path = endingRef.path
            val endingPayload = mapOf(
                "userId" to uid,
                "runId" to run.id,
                "gameMode" to ending.gameMode,
                "title" to ending.title.take(100),
                "category" to ending.category,
                "protagonistRole" to ending.protagonistRole,
                "protagonistName" to ending.protagonistName.take(30),
                "partnerRole" to ending.partnerRole,
                "partnerName" to ending.partnerName.take(40),
                "timeline" to ending.timeline,
                "summary" to ending.summary.take(1500),
                "language" to ending.language,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            endingRef.set(endingPayload).await()

            val runRef = db.collection("users").document(uid).collection("runs").document(run.id)
            runRef.update(
                mapOf(
                    "status" to "completed",
                    "endingId" to endingRef.id,
                    "affinities" to run.affinities,
                    "currentTimeline" to run.currentTimeline,
                    "chapterNumber" to run.chapterNumber.coerceIn(1L, 20L),
                    "sceneCount" to run.sceneCount.coerceIn(0L, 100L),
                    "currentSpeaker" to run.currentSpeaker.take(50),
                    "currentSpeakerRole" to run.currentSpeakerRole,
                    "currentEmotion" to run.currentEmotion.take(32),
                    "currentDialogue" to run.currentDialogue.take(2000),
                    "currentNarration" to run.currentNarration.take(2000),
                    "choiceLabels" to emptyList<String>(),
                    "choiceTargets" to emptyList<String>(),
                    "choiceAffinities" to emptyList<Long>(),
                    "choiceTimelines" to emptyList<String>(),
                    "storyLog" to run.storyLog.takeLast(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(endingRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
