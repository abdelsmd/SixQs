package com.barakah354.sixqs.features.analysis

import com.barakah354.sixqs.data.database.AppDatabase
import com.barakah354.sixqs.features.analysis.data.sources.local.AnalysisDao
import com.barakah354.sixqs.features.analysis.data.sources.local.HistoryDao
import com.barakah354.sixqs.features.analysis.viewmodels.AnalysisViewModel
import com.barakah354.sixqs.features.analysis.viewmodels.HistoryViewModel
import com.barakah354.sixqs.features.analysis.viewmodels.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val analysisModule = module {
    single<AnalysisDao> { get<AppDatabase>(AppDatabase::class).getAnalysisDao() }
    single<HistoryDao> { get<AppDatabase>(AppDatabase::class).getHistoryDao() }

    // ViewModels
    viewModelOf(::HomeViewModel)
    viewModelOf(::AnalysisViewModel)
    viewModelOf(::HistoryViewModel)
}
