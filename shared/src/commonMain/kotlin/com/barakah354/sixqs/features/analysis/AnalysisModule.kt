package com.barakah354.sixqs.features.analysis

import com.barakah354.sixqs.features.analysis.viewmodels.AnalysisViewModel
import com.barakah354.sixqs.features.analysis.viewmodels.HistoryViewModel
import com.barakah354.sixqs.features.analysis.viewmodels.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val analysisModule = module {
    // ViewModels
    viewModelOf(::HomeViewModel)
    viewModelOf(::AnalysisViewModel)
    viewModelOf(::HistoryViewModel)
}