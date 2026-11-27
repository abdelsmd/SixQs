package com.barakah354.sixqs.features.auth.data.sources.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.barakah354.sixqs.features.auth.data.entities.Account
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountsDao {

    @Query("SELECT * FROM accounts WHERE id = :accountId LIMIT 1")
    fun observeAccount(accountId: String): Flow<Account?>

    @Query("SELECT * FROM accounts WHERE id = :accountId LIMIT 1")
    suspend fun getAccountById(accountId: String): Account?

    @Upsert
    suspend fun upsertAccount(account: Account)

    @Query("UPDATE accounts SET language = :language WHERE id = :accountId")
    suspend fun updateLanguage(accountId: String, language: String)

    @Query("UPDATE accounts SET language = :language, updatedAt = :updatedAt WHERE id = :accountId")
    suspend fun updateLanguage(accountId: String, language: String, updatedAt: Long)

    @Query("UPDATE accounts SET themePreference = :themePreference, updatedAt = :updatedAt WHERE id = :accountId")
    suspend fun updateThemePreference(accountId: String, themePreference: ThemePreference, updatedAt: Long)

    @Query("UPDATE accounts SET displayName = :displayName, updatedAt = :updatedAt WHERE id = :accountId")
    suspend fun updateDisplayName(accountId: String, displayName: String, updatedAt: Long)

    @Query("UPDATE accounts SET credits = :credits, updatedAt = :updatedAt WHERE id = :accountId")
    suspend fun updateCredits(accountId: String, credits: Int, updatedAt: Long)

    @Query("UPDATE accounts SET credits = credits - 1, updatedAt = :updatedAt WHERE id = :accountId AND credits > 0")
    suspend fun deductCredit(accountId: String, updatedAt: Long): Int

    @Query("UPDATE accounts SET lastSyncedAt = :syncedAt WHERE id = :accountId")
    suspend fun updateLastSyncedAt(accountId: String, syncedAt: Long)

    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccount(accountId: String)

}
