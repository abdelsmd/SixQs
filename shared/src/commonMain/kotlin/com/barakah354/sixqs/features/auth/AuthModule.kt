package com.barakah354.sixqs.features.auth

import com.barakah354.sixqs.data.database.AppDatabase
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.features.auth.data.sources.local.AccountsDao
import com.barakah354.sixqs.features.auth.data.sources.local.UserPrefDataSource
import com.barakah354.sixqs.features.auth.data.sources.remote.getAuthRemoteDataSource
import com.barakah354.sixqs.features.auth.utils.AuthEventBus
import com.barakah354.sixqs.features.auth.viewmodels.ForgotPasswordViewModel
import com.barakah354.sixqs.features.auth.viewmodels.LoginViewModel
import com.barakah354.sixqs.features.auth.viewmodels.RegisterViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authModule = module {
    single<AccountsDao> { get<AppDatabase>(AppDatabase::class).getAccountsDao() }
    single { UserPrefDataSource(get()) }
    single { AuthEventBus() }
    includes(getAuthRemoteDataSource())
    single {
        AuthRepository(
            authRemoteDataSource = get(),
            accountsLocalDataSource = get(),
            userPrefDataSource = get(),
            authEventBus = get(),
            appRemoteConfig = get(),
        )
    }

    // ViewModels
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::ForgotPasswordViewModel)
}
