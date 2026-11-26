package com.barakah354.sixqs.features.analysis.data.sources.remote

import org.koin.core.module.Module

data class ExtractedArticle(
    val text: String,
    val title: String?,
    val siteName: String?,
    val publishedAt: String?,
    val articleLang: String?,
    val canonicalUrl: String?,
    val finalUrl: String,
)

interface ArticleScraperDataSource {
    suspend fun fetchAndExtract(url: String): ExtractedArticle
}

expect fun getArticleScraperDataSource(): Module
