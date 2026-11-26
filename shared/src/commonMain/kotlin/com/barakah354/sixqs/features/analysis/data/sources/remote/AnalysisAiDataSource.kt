package com.barakah354.sixqs.features.analysis.data.sources.remote

import com.barakah354.sixqs.features.analysis.data.models.RawAnalysisDto
import org.koin.core.module.Module

/**
 * Controls how Firebase AI Logic routes inference between on-device (Gemini Nano)
 * and cloud-hosted Gemini models.
 */
enum class InferenceStrategy {
    /** Try on-device Gemini Nano first; fall back to cloud Gemini if unavailable or unsupported. */
    PREFER_ON_DEVICE,

    /** Try cloud Gemini first; fall back to on-device Gemini Nano if offline. */
    PREFER_IN_CLOUD,

    /** Force cloud Gemini only. */
    ONLY_IN_CLOUD,

    /** Force on-device Gemini Nano only. */
    ONLY_ON_DEVICE,
}

interface AnalysisAiDataSource {
    suspend fun analyzeArticle(
        source: String,
        publishedDate: String,
        title: String?,
        text: String,
        outputLang: String,
        inferenceStrategy: InferenceStrategy = InferenceStrategy.PREFER_ON_DEVICE,
    ): RawAnalysisDto
}

expect fun getAnalysisAiDataSource(): Module
