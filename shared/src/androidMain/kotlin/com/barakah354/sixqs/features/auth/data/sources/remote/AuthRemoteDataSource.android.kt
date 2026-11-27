package com.barakah354.sixqs.features.auth.data.sources.remote

import com.barakah354.sixqs.features.auth.data.entities.Account
import com.barakah354.sixqs.features.auth.data.enums.AuthProvider
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference
import com.barakah354.sixqs.features.auth.exceptions.UnauthenticatedException
import com.barakah354.sixqs.utils.firebase.awaitResult
import com.barakah354.sixqs.utils.firebase.safeFirebaseCall
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import org.koin.dsl.module

class AuthRemoteDataSourceImpl(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : AuthRemoteDataSource {

    private val usersCollection
        get() = firestore.collection(USERS_COLLECTION)

    // ----------------------------- Email Authentication

    override suspend fun signInWithEmail(email: String, password: String): AuthRemoteUser =
        safeFirebaseCall {
            val result = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
            val user = result.user ?: throw UnauthenticatedException()
            user.toRemoteUser()
        }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String?,
    ): AuthRemoteUser = safeFirebaseCall {
        val result = firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).awaitResult()
        val user = result.user ?: throw UnauthenticatedException()

        val cleanDisplayName = displayName?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanDisplayName != null) {
            val profileUpdates = userProfileChangeRequest {
                this.displayName = cleanDisplayName
            }
            user.updateProfile(profileUpdates).awaitResult()
        }

        user.toRemoteUser().copy(displayName = cleanDisplayName ?: user.displayName)
    }

    // ----------------------------- Verification & Password Management

    override suspend fun sendEmailVerification(): Unit = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        user.sendEmailVerification().awaitResult()
    }

    override suspend fun sendPasswordResetEmail(email: String): Unit = safeFirebaseCall {
        firebaseAuth.sendPasswordResetEmail(email.trim()).awaitResult()
    }

    override suspend fun updatePassword(currentPassword: String, newPassword: String): Unit =
        safeFirebaseCall {
            val user = requireCurrentFirebaseUser()
            val email = user.email ?: throw UnauthenticatedException("No email associated with this account")
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).awaitResult()
            user.updatePassword(newPassword).awaitResult()
        }

    // ----------------------------- Profile & Preferences (Firestore)

    override suspend fun updateDisplayName(displayName: String): Unit = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        val cleanName = displayName.trim()
        val profileUpdates = userProfileChangeRequest {
            this.displayName = cleanName
        }
        user.updateProfile(profileUpdates).awaitResult()

        val now = System.currentTimeMillis()
        usersCollection.document(user.uid).set(
            mapOf(
                FIELD_DISPLAY_NAME to cleanName,
                FIELD_UPDATED_AT to now,
            ),
            SetOptions.merge(),
        ).awaitResult()
    }

    override suspend fun updateLanguage(language: String): Unit = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        val now = System.currentTimeMillis()
        usersCollection.document(user.uid).set(
            mapOf(
                FIELD_LANGUAGE to language,
                FIELD_UPDATED_AT to now,
            ),
            SetOptions.merge(),
        ).awaitResult()
    }

    override suspend fun updateThemePreference(themePreference: ThemePreference): Unit =
        safeFirebaseCall {
            val user = requireCurrentFirebaseUser()
            val now = System.currentTimeMillis()
            usersCollection.document(user.uid).set(
                mapOf(
                    FIELD_THEME_PREFERENCE to themePreference.value,
                    FIELD_UPDATED_AT to now,
                ),
                SetOptions.merge(),
            ).awaitResult()
        }

    override suspend fun updateCredits(credits: Int): Unit = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        val now = System.currentTimeMillis()
        usersCollection.document(user.uid).set(
            mapOf(
                FIELD_CREDITS to credits,
                FIELD_UPDATED_AT to now,
            ),
            SetOptions.merge(),
        ).awaitResult()
    }

    override suspend fun deductCredit(): Unit = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        val now = System.currentTimeMillis()
        usersCollection.document(user.uid).set(
            mapOf(
                FIELD_CREDITS to FieldValue.increment(-1L),
                FIELD_UPDATED_AT to now,
            ),
            SetOptions.merge(),
        ).awaitResult()
    }

    override suspend fun syncUserProfile(account: Account): Account = safeFirebaseCall {
        val docRef = usersCollection.document(account.id)
        val snapshot = docRef.get().awaitResult()
        val now = System.currentTimeMillis()

        if (snapshot.exists()) {
            val remoteLanguage = snapshot.getString(FIELD_LANGUAGE) ?: account.language
            val remoteTheme = snapshot.getString(FIELD_THEME_PREFERENCE)
                ?.let { ThemePreference.fromValue(it) }
                ?: account.themePreference
            val remoteDisplayName = snapshot.getString(FIELD_DISPLAY_NAME) ?: account.displayName
            val remoteEmail = snapshot.getString(FIELD_EMAIL) ?: account.email
            val remoteCredits = snapshot.getLong(FIELD_CREDITS)?.toInt() ?: account.credits
            val remoteCreatedAt = snapshot.getLong(FIELD_CREATED_AT) ?: account.createdAt
            val remoteUpdatedAt = snapshot.getLong(FIELD_UPDATED_AT) ?: now

            account.copy(
                email = remoteEmail,
                displayName = remoteDisplayName,
                language = remoteLanguage,
                themePreference = remoteTheme,
                credits = remoteCredits,
                createdAt = remoteCreatedAt,
                updatedAt = remoteUpdatedAt,
                lastSyncedAt = now,
            )
        } else {
            val createdAt = account.createdAt.takeIf { it > 0L } ?: now
            val payload = hashMapOf<String, Any?>(
                FIELD_ID to account.id,
                FIELD_EMAIL to account.email,
                FIELD_DISPLAY_NAME to account.displayName,
                FIELD_AUTH_PROVIDER to account.authProvider.value,
                FIELD_LANGUAGE to account.language,
                FIELD_THEME_PREFERENCE to account.themePreference.value,
                FIELD_CREDITS to account.credits,
                FIELD_CREATED_AT to createdAt,
                FIELD_UPDATED_AT to now,
            )
            docRef.set(payload, SetOptions.merge()).awaitResult()
            account.copy(
                createdAt = createdAt,
                updatedAt = now,
                lastSyncedAt = now,
            )
        }
    }

    // ----------------------------- Session & Lifecycle

    override fun getCurrentUser(): AuthRemoteUser? = firebaseAuth.currentUser?.toRemoteUser()

    override suspend fun reloadCurrentUser(): AuthRemoteUser? = safeFirebaseCall {
        val user = firebaseAuth.currentUser ?: return@safeFirebaseCall null
        user.reload().awaitResult()
        firebaseAuth.currentUser?.toRemoteUser()
    }

    override suspend fun isEmailVerified(): Boolean = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        user.reload().awaitResult()
        firebaseAuth.currentUser?.isEmailVerified ?: false
    }

    override suspend fun getIdToken(forceRefresh: Boolean): String? = safeFirebaseCall {
        val user = firebaseAuth.currentUser ?: return@safeFirebaseCall null
        user.getIdToken(forceRefresh).awaitResult().token
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun deleteAccount(currentPassword: String?): Unit = safeFirebaseCall {
        val user = requireCurrentFirebaseUser()
        if (!currentPassword.isNullOrEmpty()) {
            val email = user.email ?: throw UnauthenticatedException("No email associated with this account")
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).awaitResult()
        }

        // Delete user history subcollection in Firestore before deleting parent document & auth user
        val userDoc = usersCollection.document(user.uid)
        val historySnapshot = userDoc.collection(HISTORY_SUBCOLLECTION).get().awaitResult()
        historySnapshot.documents.chunked(FIRESTORE_BATCH_LIMIT).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { doc -> batch.delete(doc.reference) }
            batch.commit().awaitResult()
        }

        userDoc.delete().awaitResult()
        user.delete().awaitResult()
    }

    // ----------------------------- Helpers

    private fun requireCurrentFirebaseUser(): FirebaseUser =
        firebaseAuth.currentUser ?: throw UnauthenticatedException()

    private fun FirebaseUser.toRemoteUser(): AuthRemoteUser {
        val provider = when {
            isAnonymous -> AuthProvider.ANONYMOUS
            providerData.any { it.providerId == "google.com" } -> AuthProvider.GOOGLE
            providerData.any { it.providerId == "apple.com" } -> AuthProvider.APPLE
            else -> AuthProvider.EMAIL_PASSWORD
        }
        return AuthRemoteUser(
            uid = uid,
            email = email,
            displayName = displayName,
            isEmailVerified = isEmailVerified,
            authProvider = provider,
            createdAt = metadata?.creationTimestamp ?: System.currentTimeMillis(),
        )
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val HISTORY_SUBCOLLECTION = "history"
        const val FIRESTORE_BATCH_LIMIT = 450
        const val FIELD_ID = "id"
        const val FIELD_EMAIL = "email"
        const val FIELD_DISPLAY_NAME = "displayName"
        const val FIELD_AUTH_PROVIDER = "authProvider"
        const val FIELD_LANGUAGE = "language"
        const val FIELD_THEME_PREFERENCE = "themePreference"
        const val FIELD_CREDITS = "credits"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_UPDATED_AT = "updatedAt"
    }
}

actual fun getAuthRemoteDataSource() = module {
    single<AuthRemoteDataSource> { AuthRemoteDataSourceImpl() }
}
