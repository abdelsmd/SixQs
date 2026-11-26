package com.barakah354.sixqs.features.auth.data

import androidx.room.Dao
import androidx.room.Query

@Dao
interface AccountsDao {

    @Query("UPDATE accounts SET language = :language WHERE id = :accountId")
    suspend fun updateLanguage(accountId: String, language: String)

}