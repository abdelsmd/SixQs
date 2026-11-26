package com.barakah354.sixqs.features.auth

import com.barakah354.sixqs.data.database.AppDatabase
import com.barakah354.sixqs.features.auth.data.AccountsDao
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.features.auth.data.UserPrefDataSource
import org.koin.dsl.module

val authModule = module {
    single<AccountsDao> { get<AppDatabase>(AppDatabase::class).getAccountsDao() }
    single { UserPrefDataSource(get()) }
    single {
        AuthRepository(
            accountsLocalDataSource = get(),
            userPrefDataSource = get(),
        )
    }

    // ViewModels
}