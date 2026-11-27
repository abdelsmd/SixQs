package com.barakah354.sixqs.features.auth.data.sources.remote

import com.barakah354.sixqs.features.auth.data.entities.Account
import com.barakah354.sixqs.features.auth.data.enums.AuthProvider
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference
import org.koin.core.module.Module

data class AuthRemoteUser(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val isEmailVerified: Boolean = false,
    val authProvider: AuthProvider = AuthProvider.EMAIL_PASSWORD,
    val createdAt: Long = 0L,
)

interface AuthRemoteDataSource {

    // ----------------------------- Email Authentication

    suspend fun signInWithEmail(email: String, password: String): AuthRemoteUser

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String? = null,
    ): AuthRemoteUser

    // ----------------------------- Verification & Password Management

    suspend fun sendEmailVerification()

    suspend fun sendPasswordResetEmail(email: String)

    suspend fun updatePassword(currentPassword: String, newPassword: String)

    // ----------------------------- Profile & Preferences (Firestore)

    suspend fun updateDisplayName(displayName: String)

    suspend fun updateLanguage(language: String)

    suspend fun updateThemePreference(themePreference: ThemePreference)

    suspend fun updateCredits(credits: Int)

    suspend fun deductCredit()

    suspend fun syncUserProfile(account: Account): Account

    // ----------------------------- Session & Lifecycle

    fun getCurrentUser(): AuthRemoteUser?

    suspend fun reloadCurrentUser(): AuthRemoteUser?

    suspend fun isEmailVerified(): Boolean

    suspend fun getIdToken(forceRefresh: Boolean = false): String?

    suspend fun signOut()

    suspend fun deleteAccount(currentPassword: String? = null)
}

expect fun getAuthRemoteDataSource(): Module
