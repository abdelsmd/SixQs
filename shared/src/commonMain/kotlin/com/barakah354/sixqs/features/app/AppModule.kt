package com.barakah354.sixqs.features.app

import com.barakah354.sixqs.features.app.viewmodels.LoadingViewModel
import com.barakah354.sixqs.features.app.viewmodels.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    // ViewModels
    viewModelOf(::AppViewModel)
    viewModelOf(::LoadingViewModel)
    viewModelOf(::SettingsViewModel)
}
