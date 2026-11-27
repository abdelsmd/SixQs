package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import com.barakah354.sixqs.features.analysis.components.WherePlacesMapSection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.domain.UiState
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
import com.barakah354.sixqs.ui.theme.LocalQuestionCardPalette
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import com.barakah354.sixqs.utils.system.rememberShareText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.analysis_error_title
import sixqs.shared.generated.resources.analyzing_article
import sixqs.shared.generated.resources.analyzing_subtitle
import sixqs.shared.generated.resources.back_to_home
import sixqs.shared.generated.resources.error_generic
import sixqs.shared.generated.resources.error_insufficient_credits
import sixqs.shared.generated.resources.error_invalid_url
import sixqs.shared.generated.resources.error_network
import sixqs.shared.generated.resources.error_not_found
import sixqs.shared.generated.resources.error_rate_limit
import sixqs.shared.generated.resources.in_simple_terms_prefix
import sixqs.shared.generated.resources.key_terms_label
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
    val whenMeta: String? = null,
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
    AmbientGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top bar with Back to home
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onBackClick)
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(Res.string.back_to_home),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(Res.string.back_to_home),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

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
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }

            AiDisclaimerFooter()
        }
    }
}

@Composable
private fun AnalysisLoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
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

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(Res.string.analyzing_article),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.analyzing_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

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
        is UiError.Validation -> error.fields.values.firstOrNull() ?: stringResource(Res.string.error_invalid_url)
        is UiError.Unknown -> error.message?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.error_generic)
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
        val whenMetaParts = listOfNotNull(
            analysis.whenQuestion.originalText.takeIf { it.isNotBlank() },
            analysis.whenQuestion.timezone?.takeIf { it.isNotBlank() },
        )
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
                whenMeta = whenMetaParts.joinToString(" • ").takeIf { it.isNotBlank() },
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

        Spacer(modifier = Modifier.height(14.dp))

        // Article Title
        Text(
            text = analysis.title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                lineHeight = 29.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Carousel with Left/Right Arrow Buttons
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 42.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                AnalysisQuestionCarouselCard(
                    card = cards[page],
                    isDark = isDark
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
) {
    var selectedTerm by remember { mutableStateOf<GlossaryTermEntity?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (isDark) 0.dp else 4.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Tinted Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(card.headerBgColor, MaterialTheme.colorScheme.surface)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(card.titleRes),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp
                    ),
                    color = card.accentColor
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Scrollable Card Body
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // WHO card person sub-cards
                if (card.people.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        card.people.forEach { personWithSocials ->
                            PersonSubCard(personWithSocials = personWithSocials)
                        }
                    }
                }

                // WHERE card places map (and fallback list only for places without coordinates)
                if (card.places.isNotEmpty()) {
                    WherePlacesMapSection(
                        places = card.places,
                        accentColor = card.accentColor
                    )
                    val unmappablePlaces = card.places.filter { it.lat == null || it.lng == null }
                    if (unmappablePlaces.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            unmappablePlaces.forEach { place ->
                                PlaceSubCard(place = place)
                            }
                        }
                    }
                }

                // WHY / HOW Key Terms pills + interactive tooltip
                if (card.glossary.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(Res.string.key_terms_label),
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        card.glossary.forEach { term ->
                            val isTermSelected = selectedTerm == term
                            Surface(
                                onClick = {
                                    selectedTerm = if (isTermSelected) null else term
                                },
                                shape = CircleShape,
                                color = if (isTermSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isTermSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Text(
                                    text = term.term,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedTerm != null) {
                        selectedTerm?.let { term ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = term.term,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val prefix = stringResource(Res.string.in_simple_terms_prefix)
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            ) {
                                                append("$prefix ")
                                            }
                                            append(term.simpleExplanation)
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun PersonSubCard(personWithSocials: PersonWithSocials) {
    val person = personWithSocials.person
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = person.name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (person.roleInStory.isNotBlank()) {
            Text(
                text = person.roleInStory,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (person.description.isNotBlank()) {
            Text(
                text = person.description,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!person.wikipediaUrl.isNullOrBlank() || personWithSocials.socials.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                person.wikipediaUrl?.takeIf { it.isNotBlank() }?.let { wikiUrl ->
                    Text(
                        text = "Wikipedia",
                        style = MaterialTheme.typography.labelMedium.copy(
                            textDecoration = TextDecoration.Underline
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            runCatching { uriHandler.openUri(wikiUrl) }
                        }
                    )
                }
                personWithSocials.socials.forEach { social ->
                    Text(
                        text = social.platform.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable {
                            runCatching { uriHandler.openUri(social.url) }
                        }
                    )
                }
            }
        }
    }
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
