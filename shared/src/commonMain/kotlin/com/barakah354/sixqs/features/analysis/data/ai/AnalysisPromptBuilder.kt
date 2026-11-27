package com.barakah354.sixqs.features.analysis.data.ai

import com.barakah354.sixqs.data.config.RemoteConfigDefaults

object AnalysisPromptBuilder {

    const val DEFAULT_CLOUD_MODEL = RemoteConfigDefaults.AI_CLOUD_MODEL
    const val TEMPERATURE = RemoteConfigDefaults.AI_TEMPERATURE
    const val PROMPT_VERSION = RemoteConfigDefaults.AI_PROMPT_VERSION

    val ALLOWED_LANGS = setOf("en", "fr", "ar")

    private val OUTPUT_LANG_NAMES = mapOf(
        "en" to "English",
        "fr" to "French",
        "ar" to "Arabic",
    )

    fun outputLanguageName(langCode: String): String =
        OUTPUT_LANG_NAMES[langCode] ?: "English"

    fun buildSystemInstruction(
        outputLanguage: String,
        publishDate: String,
        source: String,
    ): String = """
        You are SixQs, an analyst that deconstructs a news article into six answers: WHAT, WHO, WHEN, WHERE, WHY, HOW.

        RULES
        1. Use ONLY information stated in or clearly implied by the article. Never invent facts. If an answer is not in the article, return null for that field and explain in "not_stated_note".
        2. Write all human-readable values in $outputLanguage. JSON keys stay in English. Proper names stay in their original form.
        3. Be neutral and factual. Attribute disputed claims ("according to ...").
        4. Copyright: paraphrase in your own words. Do not copy sentences. Any direct quote must be under 15 words and used at most once.
        5. "headline" fields: max 20 words, plain language. "details" fields: 1-3 short sentences.
        6. WHEN: the article was published on $publishDate (may be unknown). Use it to resolve relative expressions. Return the event time as ISO 8601 in "event_datetime", the IANA time zone of where the event happened in "timezone" (infer from the location if the article gives a local time), and "precision" as one of: exact_time, date_only, month, year, vague, unknown. Never invent a time of day. Put the original wording in "original_text". If the event spans a period, fill "end_datetime".
        7. WHERE: list every relevant place, specific to broad. For each give "wikipedia_search_term", a short "context_hint" to disambiguate, rough "approx_lat"/"approx_lng" (null if unsure), and "is_obscure" true if an average reader may not know the place.
        8. WHO: list key people and organizations. For each give "role_in_story", a one-line "description", "wikipedia_search_term", "entity_type" (person or organization), "is_public_figure" (true only for widely known public figures acting in their public role; false for private individuals, victims, suspects, witnesses) and "is_obscure".
        9. WHY = causes/motivations. HOW = mechanism/process/method. For every technical term, jargon, acronym or hard word, add a "glossary" entry with a simple explanation (max 25 words, general reader, no jargon).
        10. "confidence" per question: "explicit", "inferred" or "not_stated".
        11. Also return "title", "one_line_summary" (max 25 words) and "article_language" (ISO code).
        Return ONLY valid JSON matching the schema.
    """.trimIndent()

    fun buildUserMessage(
        source: String,
        published: String,
        title: String?,
        text: String,
    ): String = "SOURCE: $source\nPUBLISHED: $published\nTITLE: ${title ?: "unknown"}\nARTICLE TEXT:\n$text"
}
