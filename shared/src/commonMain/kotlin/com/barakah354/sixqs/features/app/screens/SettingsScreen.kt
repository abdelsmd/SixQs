package com.barakah354.sixqs.features.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.domain.UiEvent
import com.barakah354.sixqs.features.analysis.screens.AiDisclaimerFooter
import com.barakah354.sixqs.features.analysis.screens.AmbientGlowBackground
import com.barakah354.sixqs.features.app.viewmodels.SettingsUiState
import com.barakah354.sixqs.features.app.viewmodels.SettingsViewModel
import com.barakah354.sixqs.ui.components.snackbar.LocalSnackbarController
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import com.barakah354.sixqs.utils.languages.LanguagePicker
import com.barakah354.sixqs.utils.languages.LocalAppLanguageState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.back_to_home
import sixqs.shared.generated.resources.cancel_button
import sixqs.shared.generated.resources.confirm_delete_button
import sixqs.shared.generated.resources.credit_title
import sixqs.shared.generated.resources.credits_remaining_format
import sixqs.shared.generated.resources.delete_account_button
import sixqs.shared.generated.resources.delete_account_dialog_message
import sixqs.shared.generated.resources.delete_account_dialog_title
import sixqs.shared.generated.resources.delete_account_password_hint
import sixqs.shared.generated.resources.error_generic
import sixqs.shared.generated.resources.error_network
import sixqs.shared.generated.resources.error_recent_login_required
import sixqs.shared.generated.resources.get_credit_button
import sixqs.shared.generated.resources.language_label
import sixqs.shared.generated.resources.logout_button
import sixqs.shared.generated.resources.privacy_policy
import sixqs.shared.generated.resources.settings_account
import sixqs.shared.generated.resources.settings_legal
import sixqs.shared.generated.resources.settings_preferences
import sixqs.shared.generated.resources.settings_title
import sixqs.shared.generated.resources.terms_of_use
import sixqs.shared.generated.resources.theme_label

private const val PRIVACY_POLICY_URL = "https://sixqs.app/privacy"
private const val TERMS_OF_USE_URL = "https://sixqs.app/terms"

@Composable
internal fun SettingsRoute(
    onBackClick: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbar = LocalSnackbarController.current
    var pendingError by remember { mutableStateOf<UiError?>(null) }

    pendingError?.let { error ->
        val message = when (error) {
            UiError.RecentLoginRequired -> stringResource(Res.string.error_recent_login_required)
            UiError.NetworkUnavailable,
            UiError.ServerUnreachable -> stringResource(Res.string.error_network)
            else -> stringResource(Res.string.error_generic)
        }
        LaunchedEffect(error, message) {
            snackbar.show(success = false, message = message)
            pendingError = null
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is UiEvent.Error) {
                pendingError = event.error
            }
        }
    }

    SettingsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onThemeToggled = viewModel::updateThemePreference,
        onLogoutClick = viewModel::logout,
        onDeleteAccountConfirm = viewModel::deleteAccount,
    )
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState = SettingsUiState(),
    onBackClick: () -> Unit = {},
    onThemeToggled: (Boolean) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onDeleteAccountConfirm: (String?) -> Unit = {},
) {
    val themeState = LocalThemeState.current
    val currentLanguage = LocalAppLanguageState.current.current
    val uriHandler = LocalUriHandler.current

    var showLanguagePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deletePassword by rememberSaveable { mutableStateOf("") }

    if (showLanguagePicker) {
        LanguagePicker(onDismiss = { showLanguagePicker = false })
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(Res.string.delete_account_dialog_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(Res.string.delete_account_dialog_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = deletePassword,
                        onValueChange = { deletePassword = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(stringResource(Res.string.delete_account_password_hint)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        val pwd = deletePassword
                        deletePassword = ""
                        onDeleteAccountConfirm(pwd)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        text = stringResource(Res.string.confirm_delete_button),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletePassword = ""
                        showDeleteDialog = false
                    }
                ) {
                    Text(stringResource(Res.string.cancel_button))
                }
            }
        )
    }

    AmbientGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Back to home
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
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

            Text(
                text = stringResource(Res.string.settings_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Section 0: Credit
                SettingsSection(
                    title = stringResource(Res.string.credit_title),
                    isDark = themeState.isDark
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Toll,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = stringResource(Res.string.credit_title),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(Res.string.credits_remaining_format, uiState.credits),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { /* To be implemented later */ },
                            enabled = false,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = stringResource(Res.string.get_credit_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Section 1: Preferences (Theme + Language)
                SettingsSection(
                    title = stringResource(Res.string.settings_preferences),
                    isDark = themeState.isDark
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val nextDark = !themeState.isDark
                                themeState.toggle()
                                onThemeToggled(nextDark)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (themeState.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(Res.string.theme_label),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Switch(
                            checked = themeState.isDark,
                            onCheckedChange = { checked ->
                                themeState.toggle()
                                onThemeToggled(checked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    SettingsActionRow(
                        icon = Icons.Rounded.Language,
                        label = stringResource(Res.string.language_label),
                        trailingText = "${currentLanguage.flag} ${currentLanguage.label}",
                        trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        onClick = { showLanguagePicker = true }
                    )
                }

                // Section 2: Legal (Privacy Policy + Terms of Use)
                SettingsSection(
                    title = stringResource(Res.string.settings_legal),
                    isDark = themeState.isDark
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        label = stringResource(Res.string.privacy_policy),
                        trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        onClick = { runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) } }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    SettingsActionRow(
                        icon = Icons.Rounded.Description,
                        label = stringResource(Res.string.terms_of_use),
                        trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        onClick = { runCatching { uriHandler.openUri(TERMS_OF_USE_URL) } }
                    )
                }

                // Section 3: Account (Log out + Delete account)
                SettingsSection(
                    title = stringResource(Res.string.settings_account),
                    isDark = themeState.isDark
                ) {
                    SettingsActionRow(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        label = stringResource(Res.string.logout_button),
                        isLoading = uiState.isLoggingOut,
                        enabled = !uiState.isLoggingOut && !uiState.isDeletingAccount,
                        onClick = onLogoutClick
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteForever,
                        label = stringResource(Res.string.delete_account_button),
                        contentColor = MaterialTheme.colorScheme.error,
                        isLoading = uiState.isDeletingAccount,
                        enabled = !uiState.isLoggingOut && !uiState.isDeletingAccount,
                        onClick = { showDeleteDialog = true }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            AiDisclaimerFooter()
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    isDark: Boolean,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = if (isDark) 0.dp else 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    label: String,
    trailingText: String? = null,
    trailingIcon: ImageVector? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (contentColor == MaterialTheme.colorScheme.error) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (trailingIcon != null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsScreenDarkPreview() {
    SixQsTheme(darkTheme = true) {
        SettingsScreen()
    }
}

@Preview
@Composable
private fun SettingsScreenLightPreview() {
    SixQsTheme(darkTheme = false) {
        SettingsScreen()
    }
}
