package com.barakah354.sixqs.features.app.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.domain.UiEvent
import com.barakah354.sixqs.features.analysis.screens.AiDisclaimerFooter
import com.barakah354.sixqs.features.analysis.screens.AmbientGlowBackground
import com.barakah354.sixqs.features.app.viewmodels.SettingsUiState
import com.barakah354.sixqs.features.app.viewmodels.SettingsViewModel
import com.barakah354.sixqs.ui.components.ScreenHeader
import com.barakah354.sixqs.ui.components.snackbar.LocalSnackbarController
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.cancel_button
import sixqs.shared.generated.resources.change_password_button
import sixqs.shared.generated.resources.change_password_dialog_title
import sixqs.shared.generated.resources.coming_soon
import sixqs.shared.generated.resources.confirm_delete_button
import sixqs.shared.generated.resources.confirm_new_password_hint
import sixqs.shared.generated.resources.credit_title
import sixqs.shared.generated.resources.credits_remaining_format
import sixqs.shared.generated.resources.current_password_hint
import sixqs.shared.generated.resources.delete_account_button
import sixqs.shared.generated.resources.delete_account_dialog_message
import sixqs.shared.generated.resources.delete_account_dialog_title
import sixqs.shared.generated.resources.delete_account_password_hint
import sixqs.shared.generated.resources.display_name_placeholder
import sixqs.shared.generated.resources.error_generic
import sixqs.shared.generated.resources.error_incorrect_current_password
import sixqs.shared.generated.resources.error_network
import sixqs.shared.generated.resources.error_passwords_do_not_match
import sixqs.shared.generated.resources.error_rate_limit
import sixqs.shared.generated.resources.error_recent_login_required
import sixqs.shared.generated.resources.error_weak_password
import sixqs.shared.generated.resources.get_credit_button
import sixqs.shared.generated.resources.logout_button
import sixqs.shared.generated.resources.new_password_hint
import sixqs.shared.generated.resources.on_device_ai_label
import sixqs.shared.generated.resources.on_device_ai_subtitle
import sixqs.shared.generated.resources.on_device_ai_unavailable
import sixqs.shared.generated.resources.password_updated
import sixqs.shared.generated.resources.privacy_policy
import sixqs.shared.generated.resources.save_button
import sixqs.shared.generated.resources.settings_account
import sixqs.shared.generated.resources.settings_legal
import sixqs.shared.generated.resources.settings_preferences
import sixqs.shared.generated.resources.settings_title
import sixqs.shared.generated.resources.terms_of_use
import sixqs.shared.generated.resources.theme_label
import sixqs.shared.generated.resources.update_password_button

@Composable
internal fun SettingsRoute(
    onBackClick: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbar = LocalSnackbarController.current
    var pendingError by remember { mutableStateOf<UiError?>(null) }
    val passwordUpdatedMsg = stringResource(Res.string.password_updated)

    pendingError?.let { error ->
        val message = when (error) {
            UiError.InvalidCredentials -> stringResource(Res.string.error_incorrect_current_password)
            is UiError.WeakPassword -> stringResource(Res.string.error_weak_password)
            UiError.RateLimitExceeded -> stringResource(Res.string.error_rate_limit)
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

    LaunchedEffect(viewModel) {
        viewModel.passwordUpdatedEvents.collect {
            snackbar.show(success = true, message = passwordUpdatedMsg)
        }
    }

    SettingsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSaveDisplayName = viewModel::updateDisplayName,
        onUpdatePassword = viewModel::updatePassword,
        onThemeToggled = viewModel::updateThemePreference,
        onOnDeviceAiToggled = viewModel::updateOnDeviceAiEnabled,
        onLogoutClick = viewModel::logout,
        onDeleteAccountConfirm = viewModel::deleteAccount,
    )
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState = SettingsUiState(),
    onBackClick: () -> Unit = {},
    onSaveDisplayName: (String) -> Unit = {},
    onUpdatePassword: (String, String) -> Unit = { _, _ -> },
    onThemeToggled: (Boolean) -> Unit = {},
    onOnDeviceAiToggled: (Boolean) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onDeleteAccountConfirm: (String?) -> Unit = {},
) {
    val themeState = LocalThemeState.current
    val uriHandler = LocalUriHandler.current

    var showDeleteDialog by remember { mutableStateOf(false) }
    var deletePassword by rememberSaveable { mutableStateOf("") }

    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmNewPassword by rememberSaveable { mutableStateOf("") }

    if (showChangePasswordDialog) {
        val isLengthInvalid = newPassword.isNotEmpty() && newPassword.length < 6
        val isMismatch = confirmNewPassword.isNotEmpty() && newPassword != confirmNewPassword
        val canSubmit = currentPassword.isNotBlank() &&
            newPassword.length >= 6 &&
            newPassword == confirmNewPassword

        AlertDialog(
            modifier = Modifier.padding(horizontal = 24.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = { showChangePasswordDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(Res.string.change_password_dialog_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(stringResource(Res.string.current_password_hint)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = isLengthInvalid,
                        label = { Text(stringResource(Res.string.new_password_hint)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmNewPassword,
                        onValueChange = { confirmNewPassword = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = isMismatch,
                        label = { Text(stringResource(Res.string.confirm_new_password_hint)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isLengthInvalid) {
                        Text(
                            text = stringResource(Res.string.error_weak_password),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (isMismatch) {
                        Text(
                            text = stringResource(Res.string.error_passwords_do_not_match),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canSubmit,
                    onClick = {
                        val curr = currentPassword
                        val next = newPassword
                        currentPassword = ""
                        newPassword = ""
                        confirmNewPassword = ""
                        showChangePasswordDialog = false
                        onUpdatePassword(curr, next)
                    }
                ) {
                    Text(
                        text = stringResource(Res.string.update_password_button),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        currentPassword = ""
                        newPassword = ""
                        confirmNewPassword = ""
                        showChangePasswordDialog = false
                    }
                ) {
                    Text(stringResource(Res.string.cancel_button))
                }
            }
        )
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
            ScreenHeader(
                title = stringResource(Res.string.settings_title),
                onBackClick = onBackClick,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Profile Avatar + Borderless Centered Display Name at top
                var editedName by rememberSaveable(uiState.displayName) { mutableStateOf(uiState.displayName) }
                val hasNameChanged = editedName.trim().isNotEmpty() &&
                    editedName.trim() != uiState.displayName.trim()

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                modifier = Modifier.size(38.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    BasicTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (editedName.isEmpty()) {
                                    Text(
                                        text = stringResource(Res.string.display_name_placeholder),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    AnimatedVisibility(
                        visible = hasNameChanged,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Button(
                            onClick = { onSaveDisplayName(editedName) },
                            enabled = !uiState.isUpdatingDisplayName,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            if (uiState.isUpdatingDisplayName) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(
                                    text = stringResource(Res.string.save_button),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }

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
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(Res.string.get_credit_button),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(Res.string.coming_soon),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                )
                            }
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (uiState.isOnDeviceAiAvailable) {
                                    Modifier.clickable { onOnDeviceAiToggled(!uiState.isOnDeviceAiEnabled) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = if (uiState.isOnDeviceAiAvailable) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                }
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(Res.string.on_device_ai_label),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (uiState.isOnDeviceAiAvailable) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = stringResource(
                                        if (uiState.isOnDeviceAiAvailable) {
                                            Res.string.on_device_ai_subtitle
                                        } else {
                                            Res.string.on_device_ai_unavailable
                                        }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isOnDeviceAiEnabled,
                            enabled = uiState.isOnDeviceAiAvailable,
                            onCheckedChange = onOnDeviceAiToggled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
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
                        onClick = { runCatching { uriHandler.openUri(uiState.privacyPolicyUrl) } }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    SettingsActionRow(
                        icon = Icons.Rounded.Description,
                        label = stringResource(Res.string.terms_of_use),
                        trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        onClick = { runCatching { uriHandler.openUri(uiState.termsOfUseUrl) } }
                    )
                }

                // Section 3: Account (Change password + Log out + Delete account)
                SettingsSection(
                    title = stringResource(Res.string.settings_account),
                    isDark = themeState.isDark
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Lock,
                        label = stringResource(Res.string.change_password_button),
                        isLoading = uiState.isUpdatingPassword,
                        enabled = !uiState.isLoggingOut && !uiState.isDeletingAccount && !uiState.isUpdatingPassword,
                        onClick = { showChangePasswordDialog = true }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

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
