package com.barakah354.sixqs.features.app

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    // ViewModels
    viewModelOf(::AppViewModel)
}