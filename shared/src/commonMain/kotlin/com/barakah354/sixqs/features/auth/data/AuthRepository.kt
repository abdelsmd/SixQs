package com.barakah354.sixqs.features.auth.data

import com.barakah354.sixqs.common.runSuspendCatching
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.features.app.exceptions.InsufficientCreditsException
import com.barakah354.sixqs.features.app.exceptions.ValidationException
import com.barakah354.sixqs.features.auth.data.entities.Account
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference
import com.barakah354.sixqs.features.auth.data.sources.local.AccountsDao
import com.barakah354.sixqs.features.auth.data.sources.local.UserPrefDataSource
import com.barakah354.sixqs.features.auth.data.sources.remote.AuthRemoteDataSource
import com.barakah354.sixqs.features.auth.data.sources.remote.AuthRemoteUser
import com.barakah354.sixqs.features.auth.exceptions.UnauthenticatedException
import com.barakah354.sixqs.features.auth.utils.AuthEventBus
import com.barakah354.sixqs.features.auth.utils.SessionEndReason
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

class AuthRepository(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val userPrefDataSource: UserPrefDataSource,
    private val accountsLocalDataSource: AccountsDao,
    private val authEventBus: AuthEventBus,
    private val appRemoteConfig: AppRemoteConfig = DefaultAppRemoteConfig(),
) {

    private val sessionMutex = Mutex()

    // ----------------------------- Getters & Observation

    fun getPreferredLanguage(): String? = userPrefDataSource.getPreferredLanguage()

    fun getUserId(): String? = userPrefDataSource.getUserId()

    suspend fun isLoggedIn(): Boolean = sessionMutex.withLock {
        val remoteUser = authRemoteDataSource.getCurrentUser()
        val userId = getUserId()
        if (userId.isNullOrBlank() || remoteUser == null) {
            return@withLock false
        }
        // Ensure local Room Account exists and stays in sync with Firestore (e.g. after DB migration)
        runCatching {
            persistAuthenticatedSession(remoteUser)
        }
        accountsLocalDataSource.getAccountById(userId) != null || true
    }

    fun observeCurrentAccount(): Flow<Account?> {
        val userId = getUserId() ?: return flowOf(null)
        return accountsLocalDataSource.observeAccount(userId)
    }

    suspend fun getCurrentAccount(): Account? {
        val userId = getUserId() ?: return null
        return accountsLocalDataSource.getAccountById(userId)
    }

    suspend fun getCredits(): Int = getCurrentAccount()?.credits ?: 0

    suspend fun deductCredit(): Result<Unit> = runSuspendCatching {
        val userId = getUserId() ?: throw UnauthenticatedException()
        val updatedRows = accountsLocalDataSource.deductCredit(
            accountId = userId,
            updatedAt = nowMillis(),
        )
        if (updatedRows == 0) {
            throw InsufficientCreditsException()
        }
        if (authRemoteDataSource.getCurrentUser() != null) {
            runCatching { authRemoteDataSource.deductCredit() }
        }
    }

    suspend fun isEmailVerified(): Result<Boolean> = runSuspendCatching {
        authRemoteDataSource.isEmailVerified()
    }

    suspend fun getIdToken(forceRefresh: Boolean = false): Result<String?> = runSuspendCatching {
        authRemoteDataSource.getIdToken(forceRefresh)
    }

    // ----------------------------- Email Authentication

    suspend fun signInWithEmail(email: String, password: String): Result<Account> = runSuspendCatching {
        validateEmailAndPassword(email = email, password = password)
        sessionMutex.withLock {
            val remoteUser = authRemoteDataSource.signInWithEmail(email = email, password = password)
            persistAuthenticatedSession(remoteUser)
        }
    }

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String? = null,
        sendVerificationEmail: Boolean = true,
    ): Result<Account> = runSuspendCatching {
        validateEmailAndPassword(email = email, password = password)
        sessionMutex.withLock {
            val remoteUser = authRemoteDataSource.signUpWithEmail(
                email = email,
                password = password,
                displayName = displayName,
            )
            if (sendVerificationEmail) {
                authRemoteDataSource.sendEmailVerification()
            }
            persistAuthenticatedSession(remoteUser)
        }
    }

    // ----------------------------- Verification & Password Management

    suspend fun sendEmailVerification(): Result<Unit> = runSuspendCatching {
        authRemoteDataSource.sendEmailVerification()
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = runSuspendCatching {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            throw ValidationException(errors = mapOf("email" to "Email is required"))
        }
        authRemoteDataSource.sendPasswordResetEmail(cleanEmail)
    }

    suspend fun updatePassword(
        currentPassword: String,
        newPassword: String,
        endSessionOnSuccess: Boolean = false,
    ): Result<Unit> = runSuspendCatching {
        if (currentPassword.isBlank()) {
            throw ValidationException(errors = mapOf("currentPassword" to "Current password is required"))
        }
        if (newPassword.length < MIN_PASSWORD_LENGTH) {
            throw ValidationException(
                errors = mapOf("newPassword" to "Password must be at least $MIN_PASSWORD_LENGTH characters")
            )
        }
        authRemoteDataSource.updatePassword(
            currentPassword = currentPassword,
            newPassword = newPassword,
        )
        if (endSessionOnSuccess) {
            clearLocalSessionAndNotify(SessionEndReason.PasswordChanged)
        }
    }

    suspend fun reloadUser(): Result<Account?> = runSuspendCatching {
        sessionMutex.withLock {
            val remoteUser = authRemoteDataSource.reloadCurrentUser() ?: return@withLock null
            persistAuthenticatedSession(remoteUser)
        }
    }

    // ----------------------------- Profile & Preferences

    suspend fun updateDisplayName(displayName: String): Result<Unit> = runSuspendCatching {
        val cleanName = displayName.trim()
        if (cleanName.isEmpty()) {
            throw ValidationException(errors = mapOf("displayName" to "Display name cannot be empty"))
        }
        val userId = getUserId() ?: throw UnauthenticatedException()
        authRemoteDataSource.updateDisplayName(cleanName)
        accountsLocalDataSource.updateDisplayName(
            accountId = userId,
            displayName = cleanName,
            updatedAt = nowMillis(),
        )
    }

    suspend fun updateLanguage(language: String): Result<Unit> = runSuspendCatching {
        userPrefDataSource.setPreferredLanguage(language)
        val userId = getUserId()
        if (userId != null) {
            accountsLocalDataSource.updateLanguage(
                accountId = userId,
                language = language,
                updatedAt = nowMillis(),
            )
            if (authRemoteDataSource.getCurrentUser() != null) {
                authRemoteDataSource.updateLanguage(language)
            }
        }
    }

    suspend fun updateThemePreference(themePreference: ThemePreference): Result<Unit> = runSuspendCatching {
        val userId = getUserId() ?: throw UnauthenticatedException()
        accountsLocalDataSource.updateThemePreference(
            accountId = userId,
            themePreference = themePreference,
            updatedAt = nowMillis(),
        )
        if (authRemoteDataSource.getCurrentUser() != null) {
            authRemoteDataSource.updateThemePreference(themePreference)
        }
    }

    // ----------------------------- Logout & Account Deletion

    suspend fun logout(reason: SessionEndReason = SessionEndReason.UserInitiated): Result<Unit> =
        runSuspendCatching {
            sessionMutex.withLock {
                authRemoteDataSource.signOut()
                clearLocalSessionAndNotify(reason)
            }
        }

    suspend fun deleteAccount(currentPassword: String? = null): Result<Unit> = runSuspendCatching {
        sessionMutex.withLock {
            val userId = getUserId() ?: authRemoteDataSource.getCurrentUser()?.uid
            authRemoteDataSource.deleteAccount(currentPassword)
            if (userId != null) {
                accountsLocalDataSource.deleteAccount(userId)
            }
            clearLocalSessionAndNotify(SessionEndReason.UserInitiated)
        }
    }

    // ----------------------------- Helpers

    private suspend fun persistAuthenticatedSession(remoteUser: AuthRemoteUser): Account {
        val existingLocal = accountsLocalDataSource.getAccountById(remoteUser.uid)
        val now = nowMillis()
        val baseAccount = Account(
            id = remoteUser.uid,
            email = remoteUser.email,
            displayName = remoteUser.displayName ?: existingLocal?.displayName,
            authProvider = remoteUser.authProvider,
            language = existingLocal?.language ?: getPreferredLanguage() ?: DEFAULT_LANGUAGE,
            themePreference = existingLocal?.themePreference ?: ThemePreference.SYSTEM,
            credits = existingLocal?.credits ?: appRemoteConfig.initialFreeCredits,
            createdAt = existingLocal?.createdAt?.takeIf { it > 0L } ?: remoteUser.createdAt,
            updatedAt = now,
        )

        val syncedAccount = authRemoteDataSource.syncUserProfile(baseAccount)
        accountsLocalDataSource.upsertAccount(syncedAccount)
        userPrefDataSource.setUserId(syncedAccount.id)
        userPrefDataSource.setPreferredLanguage(syncedAccount.language)
        return syncedAccount
    }

    private fun clearLocalSessionAndNotify(reason: SessionEndReason) {
        userPrefDataSource.setUserId(null)
        authEventBus.notifySessionEnd(reason)
    }

    private fun validateEmailAndPassword(email: String, password: String) {
        val errors = buildMap {
            if (email.trim().isEmpty()) put("email", "Email is required")
            if (password.isEmpty()) put("password", "Password is required")
        }
        if (errors.isNotEmpty()) {
            throw ValidationException(errors = errors)
        }
    }

    private fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

    private companion object {
        const val DEFAULT_LANGUAGE = "en"
        const val MIN_PASSWORD_LENGTH = 6
    }
}
