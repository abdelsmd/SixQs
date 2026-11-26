package com.barakah354.sixqs.di

import com.barakah354.sixqs.features.analysis.analysisModule
import com.barakah354.sixqs.features.app.appModule
import com.barakah354.sixqs.features.auth.authModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(
        componentsModule,
        appModule,
        authModule,
        analysisModule
    )
}

// Helper overload for Swift / iOS
fun initKoin() = initKoin {}