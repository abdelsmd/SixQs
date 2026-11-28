package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import com.barakah354.sixqs.features.analysis.data.utils.UrlNormalizer
import com.barakah354.sixqs.features.analysis.viewmodels.HomeViewModel
import com.barakah354.sixqs.ui.components.snackbar.LocalSnackbarController
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import com.barakah354.sixqs.utils.system.rememberPasteFromClipboard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.analyze_button
import sixqs.shared.generated.resources.app_name
import sixqs.shared.generated.resources.email_not_verified_error
import sixqs.shared.generated.resources.error_generic
import sixqs.shared.generated.resources.error_invalid_url
import sixqs.shared.generated.resources.error_website_not_accepted
import sixqs.shared.generated.resources.history_button
import sixqs.shared.generated.resources.home_headline
import sixqs.shared.generated.resources.logo
import sixqs.shared.generated.resources.paste_button
import sixqs.shared.generated.resources.recently_summarized
import sixqs.shared.generated.resources.send_verification_email_button
import sixqs.shared.generated.resources.settings_title
import sixqs.shared.generated.resources.url_input_placeholder
import sixqs.shared.generated.resources.verification_email_sent
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
internal fun HomeRoute(
    goToAnalysis: (String) -> Unit,
    goToLatestAnalysis: (String) -> Unit = {},
    goToHistory: () -> Unit,
    goToSettings: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val latestAnalysis by viewModel.latestAnalysis.collectAsState()
    val pendingSharedUrl by viewModel.pendingSharedUrl.collectAsState()
    val isEmailVerified by viewModel.isEmailVerified.collectAsState()
    val isSendingVerification by viewModel.isSendingVerification.collectAsState()
    val snackbar = LocalSnackbarController.current
    val verificationSentMsg = stringResource(Res.string.verification_email_sent)
    val genericErrorMsg = stringResource(Res.string.error_generic)

    LifecycleResumeEffect(Unit) {
        viewModel.refreshEmailVerification()
        onPauseOrDispose {}
    }

    LaunchedEffect(viewModel) {
        viewModel.verificationEvents.collect { sent ->
            snackbar.show(
                success = sent,
                message = if (sent) verificationSentMsg else genericErrorMsg
            )
        }
    }

    HomeScreen(
        latestAnalysis = latestAnalysis,
        pendingSharedUrl = pendingSharedUrl,
        isEmailVerified = isEmailVerified,
        isSendingVerification = isSendingVerification,
        onSendVerificationEmail = viewModel::sendVerificationEmail,
        onRefreshVerification = viewModel::refreshEmailVerification,
        onSharedUrlConsumed = viewModel::consumeSharedUrl,
        isAcceptedNewsUrl = viewModel::isAcceptedNewsUrl,
        goToAnalysis = goToAnalysis,
        goToLatestAnalysis = goToLatestAnalysis,
        goToHistory = goToHistory,
        goToSettings = goToSettings,
    )
}

@Composable
fun HomeScreen(
    latestAnalysis: AnalysisWithDetails? = null,
    pendingSharedUrl: String? = null,
    isEmailVerified: Boolean = true,
    isSendingVerification: Boolean = false,
    onSendVerificationEmail: () -> Unit = {},
    onRefreshVerification: () -> Unit = {},
    onSharedUrlConsumed: () -> Unit = {},
    isAcceptedNewsUrl: (String) -> Boolean = { true },
    goToAnalysis: (String) -> Unit,
    goToLatestAnalysis: (String) -> Unit = {},
    goToHistory: () -> Unit,
    goToSettings: () -> Unit = {},
) {
    var urlInput by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(pendingSharedUrl) {
        if (!pendingSharedUrl.isNullOrBlank()) {
            urlInput = pendingSharedUrl
            onSharedUrlConsumed()
        }
    }
    val themeState = LocalThemeState.current
    val snackbar = LocalSnackbarController.current
    val invalidUrlMessage = stringResource(Res.string.error_invalid_url)
    val unacceptedWebsiteMessage = stringResource(Res.string.error_website_not_accepted)
    val pasteFromClipboard = rememberPasteFromClipboard { pasted ->
        urlInput = pasted.trim()
    }

    fun submitUrl() {
        val trimmed = urlInput.trim()
        if (UrlNormalizer.normalize(trimmed) == null) {
            snackbar.show(success = false, message = invalidUrlMessage)
            return
        }
        if (!isAcceptedNewsUrl(trimmed)) {
            snackbar.show(success = false, message = unacceptedWebsiteMessage)
            return
        }
        goToAnalysis(trimmed)
    }

    AmbientGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar: "6Qs" logo on left, History & Settings icons on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo),
                    contentDescription = stringResource(Res.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.width(96.dp).height(70.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = goToHistory) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = stringResource(Res.string.history_button),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = goToSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(Res.string.settings_title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Email verification error banner right below the Top Bar
            if (!isEmailVerified) {
                val errorText = stringResource(Res.string.email_not_verified_error)
                val sendLinkText = stringResource(Res.string.send_verification_email_button)
                val linkColor = MaterialTheme.colorScheme.error
                val annotatedMessage = buildAnnotatedString {
                    append(errorText)
                    append(" ")
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "send_verification",
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = linkColor,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                )
                            ),
                            linkInteractionListener = {
                                if (!isSendingVerification) {
                                    onSendVerificationEmail()
                                }
                            }
                        )
                    ) {
                        append(sendLinkText)
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MarkEmailUnread,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = annotatedMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSendingVerification) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            IconButton(
                                onClick = onRefreshVerification,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Centered Hero + URL Bar + Analyze Button
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(Res.string.home_headline),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        lineHeight = 33.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Outer Pill Input Container
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    color = if (isEmailVerified) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = if (themeState.isDark || !isEmailVerified) 0.dp else 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Inner rounded link input pill
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (urlInput.isEmpty()) {
                                Text(
                                    text = stringResource(Res.string.url_input_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                enabled = isEmailVerified,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isEmailVerified) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = { if (isEmailVerified) submitUrl() }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Paste button
                        IconButton(
                            onClick = pasteFromClipboard,
                            enabled = isEmailVerified,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPasteGo,
                                contentDescription = stringResource(Res.string.paste_button),
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Centered Amber Analyze Button
                Button(
                    onClick = { submitUrl() },
                    enabled = isEmailVerified,
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(
                            elevation = if (isEmailVerified) 12.dp else 0.dp,
                            shape = CircleShape,
                            ambientColor = MaterialTheme.colorScheme.primary,
                            spotColor = MaterialTheme.colorScheme.primary
                        ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 36.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = stringResource(Res.string.analyze_button),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                // Recently Summarized section (latest local analysis)
                if (latestAnalysis != null) {
                    val analysis = latestAnalysis.analysis
                    var isRecentExpanded by rememberSaveable { mutableStateOf(true) }
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (isRecentExpanded) 180f else 0f
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isRecentExpanded = !isRecentExpanded }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(Res.string.recently_summarized),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(chevronRotation),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = isRecentExpanded) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { goToLatestAnalysis(analysis.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = if (themeState.isDark) 0.dp else 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = analysis.sourceName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = analysis.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.size(12.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AiDisclaimerFooter()
        }
    }
}

@Preview
@Composable
private fun HomeScreenDarkPreview() {
    SixQsTheme(darkTheme = true) {
        HomeScreen(goToAnalysis = {}, goToHistory = {})
    }
}

@Preview
@Composable
private fun HomeScreenLightPreview() {
    SixQsTheme(darkTheme = false) {
        HomeScreen(goToAnalysis = {}, goToHistory = {})
    }
}
