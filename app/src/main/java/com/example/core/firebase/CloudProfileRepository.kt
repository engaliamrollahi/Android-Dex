package com.example.core.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.core.model.AccentColor
import com.example.core.model.AppLanguage
import com.example.core.model.DesktopDensity
import com.example.core.model.DexThemeMode
import com.example.core.model.DockPosition
import com.example.core.model.WallpaperPreset
import com.example.core.model.WorkspaceProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val themeMode: String = DexThemeMode.DARK.id,
    val accentColor: String = AccentColor.ELECTRIC_CYAN.id,
    val density: String = DesktopDensity.BALANCED.id,
    val dockPosition: String = DockPosition.BOTTOM.id,
    val wallpaperPreset: String = WallpaperPreset.COCKPIT.id,
    val drivingSafe: Boolean = false,
    val language: String = AppLanguage.ENGLISH.id,
    val pinnedAppIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toWorkspaceProfile(): WorkspaceProfile = WorkspaceProfile(
        id = id.ifBlank { "cloud_${name.hashCode()}" },
        name = name.ifBlank { "Cloud Profile" },
        themeMode = DexThemeMode.fromId(themeMode),
        accentColor = AccentColor.fromId(accentColor),
        density = DesktopDensity.fromId(density),
        dockPosition = DockPosition.fromId(dockPosition),
        wallpaperPreset = WallpaperPreset.fromId(wallpaperPreset),
        drivingSafeMode = drivingSafe,
        pinnedAppIds = pinnedAppIds,
    )
}

class CloudProfileRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to sync profiles.")
    }

    fun observeProfiles(userId: String): Flow<List<CloudProfile>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/profiles"
        emitAll(
            db.collection("users").document(userId).collection("profiles")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun uploadProfile(profile: WorkspaceProfile, language: AppLanguage): Result<Unit> {
        val safeDocId = profile.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { "profile_custom" }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profiles/$safeDocId"
        return try {
            val uid = requireUserId()
            val cleanName = profile.name.trim().take(40).ifBlank { "Android Dex Profile" }
            val boundedPins = profile.pinnedAppIds.take(12)
            val docRef = db.collection("users").document(uid).collection("profiles").document(safeDocId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updatePayload = mapOf(
                    "name" to cleanName,
                    "themeMode" to profile.themeMode.id,
                    "accentColor" to profile.accentColor.id,
                    "density" to profile.density.id,
                    "dockPosition" to profile.dockPosition.id,
                    "wallpaperPreset" to profile.wallpaperPreset.id,
                    "drivingSafe" to profile.drivingSafeMode,
                    "language" to language.id,
                    "pinnedAppIds" to boundedPins,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "themeMode" to profile.themeMode.id,
                    "accentColor" to profile.accentColor.id,
                    "density" to profile.density.id,
                    "dockPosition" to profile.dockPosition.id,
                    "wallpaperPreset" to profile.wallpaperPreset.id,
                    "drivingSafe" to profile.drivingSafeMode,
                    "language" to language.id,
                    "pinnedAppIds" to boundedPins,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProfile(profileId: String): Result<Unit> {
        val safeDocId = profileId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profiles/$safeDocId"
        return try {
            val uid = requireUserId()
            require(safeDocId.isNotBlank()) { "Profile ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("profiles").document(safeDocId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
