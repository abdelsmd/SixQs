package com.barakah354.sixqs.utils.languages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.select_language

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePicker(
    selectedLanguage: AppLanguage = LocalAppLanguageState.current.current,
    onLanguageSelected: ((AppLanguage) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val languageState = LocalAppLanguageState.current
    val handleLanguageSelected = onLanguageSelected ?: { languageState.update(it) }

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        containerColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        LazyColumn(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
            item {
                Text(
                    text = stringResource(Res.string.select_language),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(16.dp)
                )
            }
            items(AppLanguage.entries) { language ->
                val isSelected = language == selectedLanguage
                ListItem(
                    leadingContent = { Text(language.flag, fontSize = 24.sp) },
                    headlineContent = { Text(language.label) },
                    trailingContent = if (isSelected) {
                        {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else null,
                    modifier = Modifier.clickable {
                        handleLanguageSelected(language)
                        onDismiss()
                    }
                )
            }
        }
    }
}