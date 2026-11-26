package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barakah354.sixqs.features.analysis.viewmodels.AnalysisViewModel
import com.barakah354.sixqs.ui.theme.LocalQuestionCardPalette
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.analyzing_article
import sixqs.shared.generated.resources.analyzing_subtitle
import sixqs.shared.generated.resources.back_to_home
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
import sixqs.shared.generated.resources.share
import sixqs.shared.generated.resources.source_prefix
import sixqs.shared.generated.resources.state_content
import sixqs.shared.generated.resources.state_loading

private data class DummyPerson(
    val name: String,
    val role: String,
    val description: String,
    val showExtraSocials: Boolean = false
)

private data class DummyKeyTerm(
    val term: String,
    val definition: String
)

private data class DummyAnalysisCard(
    val titleRes: StringResource,
    val accentColor: Color,
    val headerBgColor: Color,
    val headline: String,
    val body: String? = null,
    val people: List<DummyPerson> = emptyList(),
    val keyTerms: List<DummyKeyTerm> = emptyList()
)

@Composable
internal fun AnalysisRoute(
    onBackClick: () -> Unit,
    viewModel: AnalysisViewModel = koinViewModel()
) {
    AnalysisScreen(onBackClick = onBackClick)
}

@Composable
fun AnalysisScreen(
    onBackClick: () -> Unit,
    initialLoading: Boolean = false
) {
    var isLoading by rememberSaveable { mutableStateOf(initialLoading) }

    AmbientGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top bar with Back to home & state preview toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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

                // Dummy State Toggle Pill (Loading vs Content)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StateToggleChip(
                            label = stringResource(Res.string.state_loading),
                            selected = isLoading,
                            onClick = { isLoading = true }
                        )
                        StateToggleChip(
                            label = stringResource(Res.string.state_content),
                            selected = !isLoading,
                            onClick = { isLoading = false }
                        )
                    }
                }
            }

            if (isLoading) {
                AnalysisLoadingContent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                AnalysisLoadedContent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }

            AiDisclaimerFooter()
        }
    }
}

@Composable
private fun StateToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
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
private fun AnalysisLoadedContent(modifier: Modifier = Modifier) {
    val palette = LocalQuestionCardPalette.current
    val isDark = LocalThemeState.current.isDark
    val scope = rememberCoroutineScope()

    val cards = remember(palette) {
        listOf(
            DummyAnalysisCard(
                titleRes = Res.string.question_what,
                accentColor = palette.what,
                headerBgColor = palette.whatHeaderBg,
                headline = "Jensen Huang reinstated as Nvidia CEO amid ongoing espionage investigations",
                body = "Jensen Huang has returned to his role as CEO of Nvidia following a period of controversy involving allegations of espionage. While the White House has stated he poses no national security threat, investigations into the claims remain active."
            ),
            DummyAnalysisCard(
                titleRes = Res.string.question_who,
                accentColor = palette.who,
                headerBgColor = palette.whoHeaderBg,
                headline = "Key political and corporate figures involved in the Nvidia leadership saga",
                people = listOf(
                    DummyPerson(
                        name = "Jensen Huang",
                        role = "CEO of Nvidia",
                        description = "Billionaire executive who was reinstated as the head of Nvidia."
                    ),
                    DummyPerson(
                        name = "Donald Trump",
                        role = "President of the United States",
                        description = "US President involved in discussions regarding Nvidia and national security.",
                        showExtraSocials = true
                    ),
                    DummyPerson(
                        name = "Xi Jinping",
                        role = "President of China",
                        description = "Chinese leader engaged in bilateral technology and trade negotiations."
                    )
                )
            ),
            DummyAnalysisCard(
                titleRes = Res.string.question_when,
                accentColor = palette.whenColor,
                headerBgColor = palette.whenHeaderBg,
                headline = "Timeline of the Nvidia leadership controversy and upcoming events",
                body = "Huang's return follows meetings between Trump and Xi in Shenzhen. Future events include a congressional testimony next month and a potential trade meeting in December."
            ),
            DummyAnalysisCard(
                titleRes = Res.string.question_where,
                accentColor = palette.where,
                headerBgColor = palette.whereHeaderBg,
                headline = "Geographic scope of the US-China technology and trade dispute",
                body = "The events involve interactions between the United States and China, with specific mentions of meetings in Shenzhen and potential chip export loopholes in Singapore, Malaysia, and Thailand."
            ),
            DummyAnalysisCard(
                titleRes = Res.string.question_why,
                accentColor = palette.why,
                headerBgColor = palette.whyHeaderBg,
                headline = "Motivations behind the Nvidia leadership change and geopolitical tensions",
                body = "The situation is driven by US-China competition over critical technology, trade negotiations, and concerns regarding national security and economic influence.",
                keyTerms = listOf(
                    DummyKeyTerm(
                        term = "Rare earth metals",
                        definition = "A group of 17 chemical elements essential for manufacturing high-tech devices, including electronics and military equipment."
                    ),
                    DummyKeyTerm(
                        term = "Export controls",
                        definition = "Government regulations restricting the shipment of sensitive technologies and hardware to specific countries."
                    )
                )
            ),
            DummyAnalysisCard(
                titleRes = Res.string.question_how,
                accentColor = palette.how,
                headerBgColor = palette.howHeaderBg,
                headline = "Methods of influence and control in the US-China tech conflict",
                body = "The conflict is managed through export restrictions, diplomatic engagement, and the potential use of economic leverage like rare earth metal supply chains.",
                keyTerms = listOf(
                    DummyKeyTerm(
                        term = "Cloud providers",
                        definition = "Companies offering on-demand computing infrastructure and AI processing power over the internet."
                    ),
                    DummyKeyTerm(
                        term = "Equity markets",
                        definition = "Public exchanges where shares of corporations like Nvidia are bought and sold by investors."
                    )
                )
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { cards.size })

    Column(
        modifier = modifier
    ) {
        // Source & Share Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${stringResource(Res.string.source_prefix)} www.bbc.com",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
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
                onClick = { /* Dummy share */ },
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
            text = "What Jensen Huang's return to Nvidia teaches China's Xi about Trump",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                lineHeight = 29.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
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

            // Left Arrow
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

            // Right Arrow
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
    modifier: Modifier = Modifier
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalysisQuestionCarouselCard(
    card: DummyAnalysisCard,
    isDark: Boolean
) {
    var selectedTerm by remember { mutableStateOf<DummyKeyTerm?>(null) }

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
                Text(
                    text = card.headline,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (card.body != null) {
                    Text(
                        text = card.body,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // WHO card person sub-cards
                if (card.people.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        card.people.forEach { person ->
                            PersonSubCard(person = person)
                        }
                    }
                }

                // WHY / HOW Key Terms pills + interactive tooltip
                if (card.keyTerms.isNotEmpty()) {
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
                        card.keyTerms.forEach { term ->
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
                                            append(term.definition)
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
private fun PersonSubCard(person: DummyPerson) {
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
        Text(
            text = person.role,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = person.description,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Wikipedia",
                style = MaterialTheme.typography.labelMedium.copy(
                    textDecoration = TextDecoration.Underline
                ),
                color = MaterialTheme.colorScheme.primary
            )
            if (person.showExtraSocials) {
                Icon(
                    imageVector = Icons.Rounded.AlternateEmail,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (person.showExtraSocials) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview
@Composable
private fun AnalysisLoadingDarkPreview() {
    SixQsTheme(darkTheme = true) {
        AnalysisScreen(onBackClick = {}, initialLoading = true)
    }
}

@Preview
@Composable
private fun AnalysisContentDarkPreview() {
    SixQsTheme(darkTheme = true) {
        AnalysisScreen(onBackClick = {}, initialLoading = false)
    }
}

@Preview
@Composable
private fun AnalysisContentLightPreview() {
    SixQsTheme(darkTheme = false) {
        AnalysisScreen(onBackClick = {}, initialLoading = false)
    }
}
