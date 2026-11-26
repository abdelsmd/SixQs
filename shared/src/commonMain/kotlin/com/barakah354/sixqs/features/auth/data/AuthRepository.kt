package com.barakah354.sixqs.features.auth.data

import com.barakah354.sixqs.common.runSuspendCatching
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AuthRepository(
    private val userPrefDataSource: UserPrefDataSource,
    private val accountsLocalDataSource: AccountsDao,
) {

    private val sessionMutex = Mutex()

    // ----------------------------- Getters

    fun getPreferredLanguage(): String? = userPrefDataSource.getPreferredLanguage()

    fun getUserId(): String? = userPrefDataSource.getUserId()

    suspend fun isLoggedIn(): Boolean = sessionMutex.withLock { !getUserId().isNullOrBlank() }

    // ----------------------------- Actions

    suspend fun updateLanguage(language: String): Result<Unit> = runSuspendCatching {
        userPrefDataSource.setPreferredLanguage(language)
        getUserId()?.let { userId -> accountsLocalDataSource.updateLanguage(userId, language) }
        // if (isLoggedIn()) authRemoteDataSource.updateLanguage(language)
    }

}