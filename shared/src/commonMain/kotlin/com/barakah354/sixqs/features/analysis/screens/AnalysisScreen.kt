package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.domain.UiState
import com.barakah354.sixqs.features.analysis.components.WherePlacesMapSection
import com.barakah354.sixqs.features.analysis.data.common.QuestionBaseData
import com.barakah354.sixqs.features.analysis.data.common.WhenQuestionData
import com.barakah354.sixqs.features.analysis.data.entities.AnalysisEntity
import com.barakah354.sixqs.features.analysis.data.entities.GlossaryTermEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonEntity
import com.barakah354.sixqs.features.analysis.data.entities.PlaceEntity
import com.barakah354.sixqs.features.analysis.data.enums.Confidence
import com.barakah354.sixqs.features.analysis.data.enums.Precision
import com.barakah354.sixqs.features.analysis.data.enums.QuestionKey
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import com.barakah354.sixqs.features.analysis.data.relationships.PersonWithSocials
import com.barakah354.sixqs.features.analysis.viewmodels.AnalysisViewModel
import com.barakah354.sixqs.ui.components.ScreenHeader
import com.barakah354.sixqs.ui.components.SocialBrandIcons
import com.barakah354.sixqs.ui.theme.LocalQuestionCardPalette
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import com.barakah354.sixqs.utils.system.rememberShareText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.analysis_error_title
import sixqs.shared.generated.resources.analysis_header_title
import sixqs.shared.generated.resources.analyzing_article
import sixqs.shared.generated.resources.analyzing_step_1
import sixqs.shared.generated.resources.analyzing_step_2
import sixqs.shared.generated.resources.analyzing_step_3
import sixqs.shared.generated.resources.analyzing_step_4
import sixqs.shared.generated.resources.analyzing_step_5
import sixqs.shared.generated.resources.back_to_home
import sixqs.shared.generated.resources.error_generic
import sixqs.shared.generated.resources.error_insufficient_credits
import sixqs.shared.generated.resources.error_invalid_url
import sixqs.shared.generated.resources.error_network
import sixqs.shared.generated.resources.error_not_found
import sixqs.shared.generated.resources.error_rate_limit
import sixqs.shared.generated.resources.in_simple_terms_prefix
import sixqs.shared.generated.resources.next_card
import sixqs.shared.generated.resources.previous_card
import sixqs.shared.generated.resources.question_how
import sixqs.shared.generated.resources.question_what
import sixqs.shared.generated.resources.question_when
import sixqs.shared.generated.resources.question_where
import sixqs.shared.generated.resources.question_who
import sixqs.shared.generated.resources.question_why
import sixqs.shared.generated.resources.retry_button
import sixqs.shared.generated.resources.share
import sixqs.shared.generated.resources.source_prefix
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private data class WhenMetaUi(
    val dateText: String? = null,
    val timeText: String? = null,
    val timezoneText: String? = null,
)

private data class AnalysisCardModel(
    val titleRes: StringResource,
    val accentColor: Color,
    val headerBgColor: Color,
    val headline: String,
    val details: String,
    val notStatedNote: String? = null,
    val people: List<PersonWithSocials> = emptyList(),
    val places: List<PlaceEntity> = emptyList(),
    val glossary: List<GlossaryTermEntity> = emptyList(),
    val whenMeta: WhenMetaUi? = null,
)

@Composable
internal fun AnalysisRoute(
    url: String? = null,
    analysisId: String? = null,
    onBackClick: () -> Unit,
    viewModel: AnalysisViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(url, analysisId) {
        viewModel.startAnalysis(url = url, analysisId = analysisId)
    }

    AnalysisScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = viewModel::retry,
    )
}

@Composable
fun AnalysisScreen(
    uiState: UiState<AnalysisWithDetails>,
    onBackClick: () -> Unit,
    onRetry: () -> Unit = {},
) {
    var activeGlossaryTerm by remember { mutableStateOf<GlossaryTermEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientGlowBackground(
            modifier = Modifier.blur(if (activeGlossaryTerm != null) 12.dp else 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                ScreenHeader(
                    title = stringResource(Res.string.analysis_header_title),
                    onBackClick = onBackClick,
                )

                when (uiState) {
                    is UiState.Loading -> {
                        AnalysisLoadingContent(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }

                    is UiState.Error -> {
                        AnalysisErrorContent(
                            error = uiState.error,
                            onRetry = onRetry,
                            onBackClick = onBackClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }

                    is UiState.Success -> {
                        AnalysisLoadedContent(
                            data = uiState.data,
                            onTermClick = { activeGlossaryTerm = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }

                AiDisclaimerFooter()
            }
        }

        // Glossary term popup with blurred backdrop
        activeGlossaryTerm?.let { term ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { activeGlossaryTerm = null }
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 12.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = term.term,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { activeGlossaryTerm = null },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        val prefix = stringResource(Res.string.in_simple_terms_prefix)
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    append("$prefix ")
                                }
                                append(term.simpleExplanation)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisLoadingContent(modifier: Modifier = Modifier) {
    val steps = listOf(
        stringResource(Res.string.analyzing_step_1),
        stringResource(Res.string.analyzing_step_2),
        stringResource(Res.string.analyzing_step_3),
        stringResource(Res.string.analyzing_step_4),
        stringResource(Res.string.analyzing_step_5),
    )
    var stepIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2_200L.milliseconds)
            stepIndex = (stepIndex + 1) % steps.size
        }
    }

    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )

    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .scale(ringScale)
                    .alpha(ringAlpha)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(Res.string.analyzing_article),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedContent(
            targetState = steps[stepIndex],
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { -it / 2 } + fadeOut())
            },
        ) { stepText ->
            Text(
                text = stepText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AnalysisErrorContent(
    error: UiError,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (error) {
        UiError.NetworkUnavailable,
        UiError.ServerUnreachable,
        UiError.ServiceUnavailable,
        UiError.Timeout -> stringResource(Res.string.error_network)

        UiError.RateLimitExceeded,
        UiError.QuotaExceeded -> stringResource(Res.string.error_rate_limit)

        UiError.NotFound -> stringResource(Res.string.error_not_found)
        UiError.InsufficientCredits -> stringResource(Res.string.error_insufficient_credits)
        UiError.BadRequest -> stringResource(Res.string.error_invalid_url)
        is UiError.Validation -> error.fields.values.firstOrNull()
            ?: stringResource(Res.string.error_invalid_url)

        is UiError.Unknown -> error.message?.takeIf { it.isNotBlank() }
            ?: stringResource(Res.string.error_generic)

        else -> stringResource(Res.string.error_generic)
    }

    println(message)

    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(Res.string.analysis_error_title),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            modifier = Modifier
                .height(48.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary
                ),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 32.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = stringResource(Res.string.retry_button),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(Res.string.back_to_home),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onBackClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun AnalysisLoadedContent(
    data: AnalysisWithDetails,
    onTermClick: (GlossaryTermEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalQuestionCardPalette.current
    val isDark = LocalThemeState.current.isDark
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val shareText = rememberShareText()
    val analysis = data.analysis

    val whatLabel = stringResource(Res.string.question_what)
    val whoLabel = stringResource(Res.string.question_who)
    val whenLabel = stringResource(Res.string.question_when)
    val whereLabel = stringResource(Res.string.question_where)
    val whyLabel = stringResource(Res.string.question_why)
    val howLabel = stringResource(Res.string.question_how)

    val cards = remember(data, palette) {
        val whenFormatted = formatWhenMeta(analysis.whenQuestion)
        listOf(
            AnalysisCardModel(
                titleRes = Res.string.question_what,
                accentColor = palette.what,
                headerBgColor = palette.whatHeaderBg,
                headline = analysis.what.headline,
                details = analysis.what.details,
                notStatedNote = analysis.what.notStatedNote,
            ),
            AnalysisCardModel(
                titleRes = Res.string.question_who,
                accentColor = palette.who,
                headerBgColor = palette.whoHeaderBg,
                headline = analysis.who.headline,
                details = analysis.who.details,
                notStatedNote = analysis.who.notStatedNote,
                people = data.people,
            ),
            AnalysisCardModel(
                titleRes = Res.string.question_when,
                accentColor = palette.whenColor,
                headerBgColor = palette.whenHeaderBg,
                headline = analysis.whenQuestion.base.headline,
                details = analysis.whenQuestion.base.details,
                notStatedNote = analysis.whenQuestion.base.notStatedNote,
                whenMeta = whenFormatted,
            ),
            AnalysisCardModel(
                titleRes = Res.string.question_where,
                accentColor = palette.where,
                headerBgColor = palette.whereHeaderBg,
                headline = analysis.where.headline,
                details = analysis.where.details,
                notStatedNote = analysis.where.notStatedNote,
                places = data.places,
            ),
            AnalysisCardModel(
                titleRes = Res.string.question_why,
                accentColor = palette.why,
                headerBgColor = palette.whyHeaderBg,
                headline = analysis.why.headline,
                details = analysis.why.details,
                notStatedNote = analysis.why.notStatedNote,
                glossary = data.whyGlossary,
            ),
            AnalysisCardModel(
                titleRes = Res.string.question_how,
                accentColor = palette.how,
                headerBgColor = palette.howHeaderBg,
                headline = analysis.how.headline,
                details = analysis.how.details,
                notStatedNote = analysis.how.notStatedNote,
                glossary = data.howGlossary,
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { cards.size })

    Column(modifier = modifier) {
        // Source & Share Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = {
                    runCatching { uriHandler.openUri(analysis.canonicalUrl) }
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${stringResource(Res.string.source_prefix)} ${analysis.sourceName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Surface(
                onClick = {
                    val shareBody = buildString {
                        appendLine(analysis.canonicalUrl)
                        appendLine()
                        appendLine("• $whatLabel: ${analysis.what.headline.ifBlank { analysis.what.details }}")
                        appendLine("• $whoLabel: ${analysis.who.headline.ifBlank { analysis.who.details }}")
                        appendLine("• $whenLabel: ${analysis.whenQuestion.base.headline.ifBlank { analysis.whenQuestion.base.details }}")
                        appendLine("• $whereLabel: ${analysis.where.headline.ifBlank { analysis.where.details }}")
                        appendLine("• $whyLabel: ${analysis.why.headline.ifBlank { analysis.why.details }}")
                        append("• $howLabel: ${analysis.how.headline.ifBlank { analysis.how.details }}")
                    }
                    shareText(shareBody)
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(Res.string.share),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Article Title
        Text(
            text = analysis.title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 27.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Carousel with Left/Right Arrow Buttons
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 32.dp),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                AnalysisQuestionCarouselCard(
                    card = cards[page],
                    isDark = isDark,
                    onTermClick = onTermClick,
                )
            }

            if (pagerState.currentPage > 0) {
                CarouselArrowButton(
                    isLeft = true,
                    contentDescription = stringResource(Res.string.previous_card),
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                )
            }

            if (pagerState.currentPage < cards.lastIndex) {
                CarouselArrowButton(
                    isLeft = false,
                    contentDescription = stringResource(Res.string.next_card),
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Dot Indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(cards.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (isSelected) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        )
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        }
                )
            }
        }
    }
}

@Composable
private fun CarouselArrowButton(
    isLeft: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(38.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isLeft) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AnalysisQuestionCarouselCard(
    card: AnalysisCardModel,
    isDark: Boolean,
    onTermClick: (GlossaryTermEntity) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (isDark) 0.dp else 4.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Tinted Gradient Header (bigger question title + deeper gradient)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                card.headerBgColor,
                                card.headerBgColor.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.surface,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(card.titleRes),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp
                    ),
                    color = card.accentColor
                )
            }

            // Scrollable Card Body (top-aligned)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (card.headline.isNotBlank()) {
                    Text(
                        text = card.headline,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (card.details.isNotBlank()) {
                    Text(
                        text = card.details,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                card.notStatedNote?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                card.whenMeta?.let { meta ->
                    if (!meta.dateText.isNullOrBlank() || !meta.timeText.isNullOrBlank() || !meta.timezoneText.isNullOrBlank()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            meta.dateText?.takeIf { it.isNotBlank() }?.let { date ->
                                WhenMetaChip(
                                    icon = Icons.Rounded.CalendarToday,
                                    text = date,
                                    accentColor = card.accentColor,
                                )
                            }
                            meta.timeText?.takeIf { it.isNotBlank() }?.let { time ->
                                WhenMetaChip(
                                    icon = Icons.Rounded.Schedule,
                                    text = time,
                                    accentColor = card.accentColor,
                                )
                            }
                            meta.timezoneText?.takeIf { it.isNotBlank() }?.let { tzText ->
                                WhenMetaChip(
                                    icon = Icons.Rounded.Public,
                                    text = tzText,
                                    accentColor = card.accentColor,
                                )
                            }
                        }
                    }
                }

                // WHO card person navigator (Previous / Next buttons)
                if (card.people.isNotEmpty()) {
                    var selectedPersonIndex by rememberSaveable(card.people.size) {
                        mutableIntStateOf(
                            0
                        )
                    }
                    val safePersonIndex = selectedPersonIndex.coerceIn(0, card.people.lastIndex)
                    PersonSubCard(
                        personWithSocials = card.people[safePersonIndex],
                        currentIndex = safePersonIndex,
                        totalCount = card.people.size,
                        onPrevious = {
                            if (safePersonIndex > 0) selectedPersonIndex = safePersonIndex - 1
                        },
                        onNext = {
                            if (safePersonIndex < card.people.lastIndex) selectedPersonIndex =
                                safePersonIndex + 1
                        },
                    )
                }

                // WHERE card places map (all places navigable in map; unmappable show error on map)
                if (card.places.isNotEmpty()) {
                    WherePlacesMapSection(
                        places = card.places,
                        accentColor = card.accentColor
                    )
                }

                // WHY / HOW Key Terms pills -> open popup with blurred backdrop
                if (card.glossary.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                card.glossary.forEach { term ->
                                    Surface(
                                        onClick = { onTermClick(term) },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Text(
                                            text = term.term,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonSubCard(
    personWithSocials: PersonWithSocials,
    currentIndex: Int,
    totalCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val person = personWithSocials.person
    val uriHandler = LocalUriHandler.current
    val links = buildList {
        person.wikipediaUrl?.takeIf { it.isNotBlank() }?.let { add("wikipedia" to it) }
        personWithSocials.socials.forEach { add(it.platform to it.url) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (person.entityType == "organization") Icons.Rounded.Business else Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                person.imageUrl?.takeIf { it.isNotBlank() }?.let { imgUrl ->
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = person.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = person.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (links.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        links.forEach { (platform, url) ->
                            Surface(
                                onClick = { runCatching { uriHandler.openUri(url) } },
                                modifier = Modifier.size(28.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = SocialBrandIcons.forPlatform(platform),
                                        contentDescription = platform,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (person.roleInStory.isNotBlank()) {
            Text(
                text = person.roleInStory,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (person.description.isNotBlank()) {
            Text(
                text = person.description,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (totalCount > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = stringResource(Res.string.previous_card),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Text(
                    text = "${currentIndex + 1} / $totalCount",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = onNext,
                    enabled = currentIndex < totalCount - 1,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.next_card),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WhenMetaChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    accentColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = accentColor
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatWhenMeta(whenData: WhenQuestionData): WhenMetaUi? {
    val tz = whenData.timezone?.takeIf { it.isNotBlank() }?.let { id ->
        runCatching { TimeZone.of(id) }.getOrNull()
    } ?: TimeZone.currentSystemDefault()

    fun parseLdt(raw: String?): LocalDateTime? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            Instant.parse(raw).toLocalDateTime(tz)
        }.getOrNull() ?: runCatching {
            LocalDate.parse(raw.substringBefore('T')).let { d ->
                LocalDateTime(d.year, d.month, d.day, 0, 0)
            }
        }.getOrNull()
    }

    fun formatDatePart(ldt: LocalDateTime): String? {
        val monthShort = ldt.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        val monthFull = ldt.month.name.lowercase().replaceFirstChar { it.uppercase() }
        return when (whenData.precision) {
            Precision.EXACT_TIME,
            Precision.DATE_ONLY -> "$monthShort ${ldt.day}, ${ldt.year}"

            Precision.MONTH -> "$monthFull ${ldt.year}"
            Precision.YEAR -> "${ldt.year}"
            Precision.VAGUE, Precision.UNKNOWN -> null
        }
    }

    fun formatTimePart(ldt: LocalDateTime): String {
        val hh = ldt.hour.toString().padStart(2, '0')
        val mm = ldt.minute.toString().padStart(2, '0')
        return "$hh:$mm"
    }

    val startLdt = parseLdt(whenData.eventDatetime)
    val endLdt = parseLdt(whenData.endDatetime)

    val startDate = startLdt?.let(::formatDatePart)
    val endDate = endLdt?.let(::formatDatePart)
    val dateText = when {
        startDate != null && endDate != null && endDate != startDate -> "$startDate – $endDate"
        startDate != null -> startDate
        else -> null
    }

    val hasExplicitTime = whenData.precision == Precision.EXACT_TIME ||
            (whenData.eventDatetime?.contains('T') == true)
    val timeText = if (hasExplicitTime && startLdt != null) {
        val startTime = formatTimePart(startLdt)
        val endTime = endLdt?.let(::formatTimePart)
        if (endTime != null && endTime != startTime) "$startTime – $endTime" else startTime
    } else {
        null
    }

    val timezoneText = whenData.timezone?.trim()?.takeIf { it.isNotEmpty() }
    if (dateText == null && timeText == null && timezoneText == null) return null
    return WhenMetaUi(
        dateText = dateText,
        timeText = timeText,
        timezoneText = timezoneText,
    )
}

@Composable
private fun PlaceSubCard(place: PlaceEntity) {
    val uriHandler = LocalUriHandler.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = place.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (place.contextHint.isNotBlank()) {
                Text(
                    text = place.contextHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        place.wikipediaUrl?.takeIf { it.isNotBlank() }?.let { wikiUrl ->
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { runCatching { uriHandler.openUri(wikiUrl) } },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview
@Composable
private fun AnalysisLoadingDarkPreview() {
    SixQsTheme(darkTheme = true) {
        AnalysisScreen(uiState = UiState.Loading, onBackClick = {})
    }
}

@Preview
@Composable
private fun AnalysisErrorDarkPreview() {
    SixQsTheme(darkTheme = true) {
        AnalysisScreen(uiState = UiState.Error(UiError.NetworkUnavailable), onBackClick = {})
    }
}

@Preview
@Composable
private fun AnalysisContentDarkPreview() {
    val previewData = AnalysisWithDetails(
        analysis = AnalysisEntity(
            id = "preview",
            title = "What Jensen Huang's return to Nvidia teaches China's Xi about Trump",
            oneLineSummary = "Jensen Huang reinstated as Nvidia CEO amid ongoing investigations.",
            articleLanguage = "en",
            sourceName = "www.bbc.com",
            canonicalUrl = "https://www.bbc.com",
            what = QuestionBaseData(
                headline = "Jensen Huang reinstated as Nvidia CEO amid ongoing espionage investigations",
                details = "Jensen Huang has returned to his role as CEO of Nvidia following a period of controversy.",
                confidence = Confidence.EXPLICIT,
            ),
            who = QuestionBaseData(
                headline = "Key political and corporate figures",
                details = "",
                confidence = Confidence.EXPLICIT,
            ),
            whenQuestion = WhenQuestionData(
                base = QuestionBaseData(
                    headline = "Timeline of events",
                    details = "Follows recent meetings; congressional testimony next month.",
                    confidence = Confidence.INFERRED,
                ),
                precision = Precision.MONTH,
                originalText = "next month",
            ),
            where = QuestionBaseData(
                headline = "Geographic scope",
                details = "United States and China, with meetings in Shenzhen.",
                confidence = Confidence.EXPLICIT,
            ),
            why = QuestionBaseData(
                headline = "Motivations behind the leadership change",
                details = "Driven by US-China competition over critical technology.",
                confidence = Confidence.EXPLICIT,
            ),
            how = QuestionBaseData(
                headline = "Methods of influence",
                details = "Managed through export restrictions and diplomatic engagement.",
                confidence = Confidence.EXPLICIT,
            ),
        ),
        people = listOf(
            PersonWithSocials(
                person = PersonEntity(
                    analysisId = "preview",
                    name = "Jensen Huang",
                    entityType = "person",
                    roleInStory = "CEO of Nvidia",
                    description = "Billionaire executive reinstated as head of Nvidia.",
                    wikipediaUrl = "https://en.wikipedia.org/wiki/Jensen_Huang",
                    isPublicFigure = true,
                    isObscure = false,
                ),
                socials = emptyList(),
            )
        ),
        places = emptyList(),
        glossaryTerms = listOf(
            GlossaryTermEntity(
                analysisId = "preview",
                questionKey = QuestionKey.WHY,
                term = "Export controls",
                simpleExplanation = "Government rules restricting shipments of sensitive technology.",
            )
        ),
    )
    SixQsTheme(darkTheme = true) {
        AnalysisScreen(uiState = UiState.Success(previewData), onBackClick = {})
    }
}
