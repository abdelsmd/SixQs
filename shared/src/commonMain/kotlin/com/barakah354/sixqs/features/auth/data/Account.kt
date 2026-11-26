package com.barakah354.sixqs.features.auth.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: String,
    val email: String,
    val language: String,
    val createdAt: Long
)
