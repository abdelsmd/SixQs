package com.barakah354.sixqs.features.auth.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.domain.UiEvent
import com.barakah354.sixqs.features.analysis.screens.AmbientGlowBackground
import com.barakah354.sixqs.features.auth.viewmodels.RegisterUiState
import com.barakah354.sixqs.features.auth.viewmodels.RegisterViewModel
import com.barakah354.sixqs.ui.components.snackbar.LocalSnackbarController
import com.barakah354.sixqs.ui.theme.SixQsTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.already_have_account
import sixqs.shared.generated.resources.app_name
import sixqs.shared.generated.resources.back_to_login
import sixqs.shared.generated.resources.confirm_password_label
import sixqs.shared.generated.resources.confirm_password_placeholder
import sixqs.shared.generated.resources.display_name_label
import sixqs.shared.generated.resources.display_name_placeholder
import sixqs.shared.generated.resources.email_label
import sixqs.shared.generated.resources.email_placeholder
import sixqs.shared.generated.resources.logo
import sixqs.shared.generated.resources.password_label
import sixqs.shared.generated.resources.password_placeholder
import sixqs.shared.generated.resources.register_button
import sixqs.shared.generated.resources.register_subtitle
import sixqs.shared.generated.resources.register_title
import sixqs.shared.generated.resources.sign_in_link

@Composable
internal fun RegisterRoute(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbar = LocalSnackbarController.current
    var pendingError by remember { mutableStateOf<UiError?>(null) }

    pendingError?.let { error ->
        val message = error.toLocalizedAuthMessage()
        LaunchedEffect(error, message) {
            snackbar.show(success = false, message = message)
            pendingError = null
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Success -> onRegisterSuccess()
                is UiEvent.Error -> pendingError = event.error
            }
        }
    }

    RegisterScreen(
        uiState = uiState,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRegisterClick = viewModel::register,
        onBackClick = onBackClick,
    )
}

@Composable
fun RegisterScreen(
    uiState: RegisterUiState = RegisterUiState(),
    onDisplayNameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onConfirmPasswordChange: (String) -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
) {
    AmbientGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Back to log-in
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
                        contentDescription = stringResource(Res.string.back_to_login),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(Res.string.back_to_login),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Centered Register Form
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo),
                    contentDescription = stringResource(Res.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.height(128.dp).width(256.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = stringResource(Res.string.register_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(Res.string.register_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                AuthTextField(
                    value = uiState.displayName,
                    onValueChange = onDisplayNameChange,
                    label = stringResource(Res.string.display_name_label),
                    placeholder = stringResource(Res.string.display_name_placeholder),
                    leadingIcon = Icons.Rounded.Person,
                    imeAction = ImeAction.Next,
                )

                Spacer(modifier = Modifier.height(12.dp))

                AuthTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = stringResource(Res.string.email_label),
                    placeholder = stringResource(Res.string.email_placeholder),
                    leadingIcon = Icons.Rounded.Email,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                )

                Spacer(modifier = Modifier.height(12.dp))

                AuthTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = stringResource(Res.string.password_label),
                    placeholder = stringResource(Res.string.password_placeholder),
                    leadingIcon = Icons.Rounded.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Next,
                )

                Spacer(modifier = Modifier.height(12.dp))

                AuthTextField(
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = stringResource(Res.string.confirm_password_label),
                    placeholder = stringResource(Res.string.confirm_password_placeholder),
                    leadingIcon = Icons.Rounded.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    onImeAction = onRegisterClick,
                )

                Spacer(modifier = Modifier.height(24.dp))

                AuthPrimaryButton(
                    text = stringResource(Res.string.register_button),
                    isLoading = uiState.isLoading,
                    onClick = onRegisterClick,
                )
            }

            // Bottom: Already have an account? Log in
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.already_have_account) + " ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(Res.string.sign_in_link),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onBackClick)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun RegisterScreenDarkPreview() {
    SixQsTheme(darkTheme = true) {
        RegisterScreen()
    }
}

@Preview
@Composable
private fun RegisterScreenLightPreview() {
    SixQsTheme(darkTheme = false) {
        RegisterScreen()
    }
}
