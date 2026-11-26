package com.barakah354.sixqs.utils.languages

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import java.util.Locale

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual object LanguageManager {
    private var default: Locale? = null

    actual val currentLanguage: AppLanguage
        @Composable get() = AppLanguage.fromCode(LocalLocale.current.platformLocale.language)

    @SuppressLint("LocalContextResourcesRead")
    @Composable
    actual infix fun provides(value: AppLanguage): ProvidedValue<*> {
        val configuration = LocalConfiguration.current

        if (default == null) default = LocalLocale.current.platformLocale

        val new = Locale.forLanguageTag(value.code)
        Locale.setDefault(new)
        configuration.setLocale(new)
        val resources = LocalContext.current.resources

        resources.updateConfiguration(configuration, resources.displayMetrics)
        return LocalConfiguration.provides(configuration)
    }
}