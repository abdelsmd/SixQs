package com.barakah354.sixqs.features.auth.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.barakah354.sixqs.data.config.RemoteConfigDefaults
import com.barakah354.sixqs.features.auth.data.enums.AuthProvider
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference
import kotlinx.serialization.Serializable

/**
 * Local Room representation of a user account, mirrored to Firestore at `users/{id}`.
 */
@Serializable
@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: String,
    val email: String? = null,
    val displayName: String? = null,
    val authProvider: AuthProvider = AuthProvider.ANONYMOUS,
    val language: String = "en",
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val credits: Int = INITIAL_FREE_CREDITS,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val lastSyncedAt: Long? = null
) {
    companion object {
        const val INITIAL_FREE_CREDITS = RemoteConfigDefaults.INITIAL_FREE_CREDITS
    }
}
