package com.barakah354.sixqs.features.analysis.data.sources.remote

import com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis
import com.barakah354.sixqs.features.analysis.data.models.RawAnalysisDto
import org.koin.core.module.Module

interface AnalysisEnrichmentDataSource {
    suspend fun enrich(
        analysisId: String,
        raw: RawAnalysisDto,
        lang: String,
        canonicalUrl: String,
        sourceName: String,
    ): EnrichedAnalysis
}

expect fun getAnalysisEnrichmentDataSource(): Module
