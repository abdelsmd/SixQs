package com.barakah354.sixqs.di

import com.barakah354.sixqs.data.preferences.AppPrefDataSource
import com.barakah354.sixqs.utils.SyncCallWrapper
import com.barakah354.sixqs.utils.system.SharedUrlHolder
import com.russhwolf.settings.Settings
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

expect fun getNativeAppModule(): Module

val AppScopeQualifier = named("AppScope")
val componentsModule = module {
    // Native Modules (Room, Firestore, RemoteConfig, Functions, Auth)
    includes(getNativeAppModule())

    // Coroutines
    single<CoroutineScope>(AppScopeQualifier) {
        val handler = CoroutineExceptionHandler { _, throwable -> println("AppScope unhandled exception: ${throwable.message}") }
        CoroutineScope(SupervisorJob() + Dispatchers.Default + handler)
    }

    // Preferences
    single { Settings() }
    single { AppPrefDataSource(get()) }

    // Utilities
    single { SyncCallWrapper(get(AppScopeQualifier), get()) }
    single { SharedUrlHolder() }
}