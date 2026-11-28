package com.barakah354.sixqs.features.analysis.data.sources.remote

import android.util.Log
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.features.analysis.data.ai.AnalysisPromptBuilder
import com.barakah354.sixqs.features.analysis.data.enums.Confidence
import com.barakah354.sixqs.features.analysis.data.enums.Precision
import com.barakah354.sixqs.features.analysis.data.models.RawAnalysisDto
import com.barakah354.sixqs.features.app.exceptions.BadRequestException
import com.barakah354.sixqs.features.app.exceptions.UnavailableException
import com.barakah354.sixqs.utils.firebase.safeFirebaseCall
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.ai
import com.google.firebase.ai.ondevice.FirebaseAIOnDevice
import com.google.firebase.ai.ondevice.OnDeviceModelStatus
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.RequestOptions
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import kotlin.time.Duration.Companion.milliseconds

/**
 * Android implementation of [AnalysisAiDataSource] backed by Firebase AI Logic.
 *
 * Supports structured JSON output matching the SixQs schema, 1 automatic retry on
 * malformed/incomplete output, and [InferenceStrategy] routing for hybrid/on-device
 * execution (falling back to cloud `gemini-3.6-flash` when on-device Gemini Nano
 * is unavailable or does not support the full structured schema).
 */
class AnalysisAiDataSourceImpl(
    private val appRemoteConfig: AppRemoteConfig = DefaultAppRemoteConfig(),
) : AnalysisAiDataSource {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    @Suppress("DEPRECATION")
    override suspend fun isOnDeviceAvailable(): Boolean = runCatching {
        FirebaseAIOnDevice.checkStatus() == OnDeviceModelStatus.AVAILABLE
    }.getOrDefault(false)

    @OptIn(PublicPreviewAPI::class)
    override suspend fun checkArticleRelevanceOnDevice(
        title: String?,
        text: String,
    ): Boolean = runCatching {
        val excerpt = text.take(ON_DEVICE_EXCERPT_CHARS)
        val prompt = buildString {
            appendLine("Determine if the following web page text is a real news article/report (answer YES), or a paywall, cookie notice, login gate, error page, or navigation boilerplate (answer NO).")
            appendLine("Reply with ONLY YES or NO.")
            if (!title.isNullOrBlank()) appendLine("Title: $title")
            appendLine("Text:")
            append(excerpt)
        }
        val model = createOnDevicePlainTextModel(temperatureValue = 0.0f)
        val answer = withTimeout(ON_DEVICE_TIMEOUT_MS.milliseconds) {
            model.generateContent(prompt).text?.trim().orEmpty()
        }
        Log.d(TAG, "On-device relevance guard answer='$answer'")
        !answer.uppercase().startsWith("NO")
    }.getOrElse { err ->
        Log.w(TAG, "On-device relevance check skipped (${err::class.simpleName}: ${err.message})")
        true
    }

    @OptIn(PublicPreviewAPI::class)
    override suspend fun generateOneLineSummaryOnDevice(
        title: String?,
        text: String,
        outputLang: String,
    ): String? = runCatching {
        val languageName = AnalysisPromptBuilder.outputLanguageName(outputLang)
        val excerpt = text.take(ON_DEVICE_SUMMARY_CHARS)
        val prompt = buildString {
            appendLine("Write a single concise 1-sentence news summary in $languageName (maximum 25 words). Return only the sentence, no quotes or bullet points.")
            if (!title.isNullOrBlank()) appendLine("Title: $title")
            appendLine("Article:")
            append(excerpt)
        }
        val model = createOnDevicePlainTextModel(temperatureValue = appRemoteConfig.aiTemperature)
        val summary = withTimeout(ON_DEVICE_TIMEOUT_MS.milliseconds) {
            model.generateContent(prompt).text?.trim()
        }
        Log.d(TAG, "On-device oneLineSummary chars=${summary?.length ?: 0}")
        summary?.takeIf { it.isNotBlank() }
    }.getOrElse { err ->
        Log.w(TAG, "On-device oneLineSummary failed (${err::class.simpleName}: ${err.message})")
        null
    }

    @OptIn(PublicPreviewAPI::class)
    private fun createOnDevicePlainTextModel(temperatureValue: Float): GenerativeModel {
        val ai = Firebase.ai(backend = GenerativeBackend.googleAI())
        val config = generationConfig {
            temperature = temperatureValue
        }
        return ai.generativeModel(
            modelName = appRemoteConfig.aiCloudModel,
            generationConfig = config,
            onDeviceConfig = OnDeviceConfig(
                mode = InferenceMode.ONLY_ON_DEVICE,
                temperature = temperatureValue,
            ),
        )
    }

    override suspend fun analyzeArticle(
        source: String,
        publishedDate: String,
        title: String?,
        text: String,
        outputLang: String,
        inferenceStrategy: InferenceStrategy,
    ): RawAnalysisDto = safeFirebaseCall {
        val outputLanguageName = AnalysisPromptBuilder.outputLanguageName(outputLang)
        val systemPrompt = AnalysisPromptBuilder.buildSystemInstruction(
            outputLanguage = outputLanguageName,
            publishDate = publishedDate,
            source = source,
        )
        val userMessage = AnalysisPromptBuilder.buildUserMessage(
            source = source,
            published = publishedDate,
            title = title,
            text = text,
        )

        var lastError: Throwable? = null
        for (attempt in 0 until MAX_ATTEMPTS) {
            val effectiveStrategy = if (attempt > 0 && inferenceStrategy == InferenceStrategy.PREFER_ON_DEVICE) {
                // If on-device is unavailable or returned malformed/incomplete JSON, fall back to pure cloud
                InferenceStrategy.ONLY_IN_CLOUD
            } else {
                inferenceStrategy
            }

            try {
                Log.d(TAG, "Starting AI inference attempt=$attempt strategy=$effectiveStrategy")
                val model = createGenerativeModel(
                    systemInstructionText = systemPrompt,
                    inferenceStrategy = effectiveStrategy,
                )
                val response = withTimeout(GEMINI_TIMEOUT_MS.milliseconds) {
                    model.generateContent(userMessage)
                }
                val rawText = response.text?.trim()
                Log.d(TAG, "AI response received attempt=$attempt chars=${rawText?.length ?: 0}")
                if (rawText.isNullOrEmpty()) {
                    lastError = UnavailableException("The analysis came back empty")
                    continue
                }

                val parsed = runCatching {
                    json.decodeFromString<RawAnalysisDto>(rawText)
                }.getOrElse { parseErr ->
                    Log.w(TAG, "JSON decode failed attempt=$attempt: ${parseErr.message}")
                    lastError = BadRequestException("The analysis returned unreadable data", cause = parseErr)
                    continue
                }

                if (!parsed.isValid()) {
                    Log.w(TAG, "RawAnalysisDto validation failed attempt=$attempt")
                    lastError = BadRequestException("The analysis returned incomplete data")
                    continue
                }

                return@safeFirebaseCall parsed
            } catch (e: Throwable) {
                Log.w(TAG, "AI attempt=$attempt failed: ${e::class.simpleName}: ${e.message}")
                lastError = e
                if (attempt == MAX_ATTEMPTS - 1) throw e
            }
        }

        throw lastError ?: UnavailableException("The analysis service is unavailable")
    }

    /**
     * Builds the Firebase AI Logic [GenerativeModel].
     *
     * Note on Hybrid / On-Device Inference:
     * When `com.google.firebase:firebase-ai-ondevice` is enabled (requires minSdk 26+ and
     * AICore/Gemini Nano), `OnDeviceConfig(mode = ...)` can be passed directly to
     * `generativeModel(...)` using [inferenceStrategy]. Because the SixQs structured
     * schema (nested people, places, and glossaries) and up-to-30k-char articles often
     * exceed on-device context windows, [InferenceStrategy.PREFER_ON_DEVICE] /
     * [InferenceStrategy.PREFER_IN_CLOUD] route to cloud `gemini-3.6-flash` as the
     * reliable structured-output engine.
     */
    @OptIn(PublicPreviewAPI::class)
    private fun createGenerativeModel(
        systemInstructionText: String,
        inferenceStrategy: InferenceStrategy,
    ): GenerativeModel {
        val temperatureValue = appRemoteConfig.aiTemperature
        val modelName = appRemoteConfig.aiCloudModel

        val config = generationConfig {
            temperature = temperatureValue
            responseMimeType = "application/json"
            responseSchema = sixQsResponseSchema
            thinkingConfig = thinkingConfig {
                thinkingBudget = 0
            }
        }

        val ai = Firebase.ai(backend = GenerativeBackend.googleAI())
        val requestOptions = RequestOptions(timeoutInMillis = GEMINI_TIMEOUT_MS)

        if (inferenceStrategy == InferenceStrategy.ONLY_IN_CLOUD) {
            return ai.generativeModel(
                modelName = modelName,
                generationConfig = config,
                systemInstruction = content { text(systemInstructionText) },
                requestOptions = requestOptions,
            )
        }

        val inferenceMode = when (inferenceStrategy) {
            InferenceStrategy.PREFER_ON_DEVICE -> InferenceMode.PREFER_ON_DEVICE
            InferenceStrategy.PREFER_IN_CLOUD -> InferenceMode.PREFER_IN_CLOUD
            InferenceStrategy.ONLY_IN_CLOUD -> InferenceMode.ONLY_IN_CLOUD
            InferenceStrategy.ONLY_ON_DEVICE -> InferenceMode.ONLY_ON_DEVICE
        }

        return ai.generativeModel(
            modelName = modelName,
            generationConfig = config,
            systemInstruction = content { text(systemInstructionText) },
            requestOptions = requestOptions,
            onDeviceConfig = OnDeviceConfig(
                mode = inferenceMode,
                temperature = temperatureValue,
            ),
        )
    }

    // ----------------------------- Strict JSON Schema (matching .res/gemini.ts)

    private val confidenceValues = Confidence.entries.map { it.value }
    private val precisionValues = Precision.entries.map { it.value }

    private fun questionBaseProperties(): Map<String, Schema> = mapOf(
        "headline" to Schema.string(nullable = true),
        "details" to Schema.string(nullable = true),
        "confidence" to Schema.enumeration(values = confidenceValues),
        "not_stated_note" to Schema.string(nullable = true),
    )

    private val questionBaseRequired = listOf("headline", "details", "confidence", "not_stated_note")

    private val whatSchema: Schema by lazy {
        Schema.obj(
            properties = questionBaseProperties(),
            optionalProperties = emptyList(),
        )
    }

    private val whoSchema: Schema by lazy {
        val personSchema = Schema.obj(
            properties = mapOf(
                "name" to Schema.string(),
                "entity_type" to Schema.string(nullable = true),
                "role_in_story" to Schema.string(),
                "description" to Schema.string(),
                "wikipedia_search_term" to Schema.string(nullable = true),
                "entity_kind" to Schema.enumeration(values = listOf("person", "organization")),
                "is_public_figure" to Schema.boolean(),
                "is_obscure" to Schema.boolean(),
            ),
            optionalProperties = listOf("entity_type"),
        )
        Schema.obj(
            properties = questionBaseProperties() + ("people" to Schema.array(personSchema)),
            optionalProperties = emptyList(),
        )
    }

    private val whenSchema: Schema by lazy {
        Schema.obj(
            properties = questionBaseProperties() + mapOf(
                "event_datetime" to Schema.string(nullable = true),
                "end_datetime" to Schema.string(nullable = true),
                "timezone" to Schema.string(nullable = true),
                "precision" to Schema.enumeration(values = precisionValues),
                "original_text" to Schema.string(nullable = true),
            ),
            optionalProperties = emptyList(),
        )
    }

    private val whereSchema: Schema by lazy {
        val placeSchema = Schema.obj(
            properties = mapOf(
                "name" to Schema.string(),
                "context_hint" to Schema.string(),
                "wikipedia_search_term" to Schema.string(nullable = true),
                "approx_lat" to Schema.double(nullable = true),
                "approx_lng" to Schema.double(nullable = true),
                "is_obscure" to Schema.boolean(),
            ),
            optionalProperties = emptyList(),
        )
        Schema.obj(
            properties = questionBaseProperties() + ("places" to Schema.array(placeSchema)),
            optionalProperties = emptyList(),
        )
    }

    private fun glossaryQuestionSchema(): Schema {
        val glossaryItemSchema = Schema.obj(
            properties = mapOf(
                "term" to Schema.string(),
                "simple_explanation" to Schema.string(),
            ),
            optionalProperties = emptyList(),
        )
        return Schema.obj(
            properties = questionBaseProperties() + ("glossary" to Schema.array(glossaryItemSchema)),
            optionalProperties = emptyList(),
        )
    }

    private val sixQsResponseSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(nullable = true),
                "one_line_summary" to Schema.string(nullable = true),
                "article_language" to Schema.string(nullable = true),
                "what" to whatSchema,
                "who" to whoSchema,
                "when" to whenSchema,
                "where" to whereSchema,
                "why" to glossaryQuestionSchema(),
                "how" to glossaryQuestionSchema(),
            ),
            optionalProperties = emptyList(),
        )
    }

    private companion object {
        const val TAG = "SixQsAI"
        const val GEMINI_TIMEOUT_MS = 120_000L
        const val ON_DEVICE_TIMEOUT_MS = 15_000L
        const val ON_DEVICE_EXCERPT_CHARS = 2_500
        const val ON_DEVICE_SUMMARY_CHARS = 3_500
        const val MAX_ATTEMPTS = 2
    }
}

actual fun getAnalysisAiDataSource() = module {
    single<AnalysisAiDataSource> { AnalysisAiDataSourceImpl(appRemoteConfig = get()) }
}
