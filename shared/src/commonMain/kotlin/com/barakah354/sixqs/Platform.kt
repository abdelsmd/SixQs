package com.barakah354.sixqs

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Modifier

enum class TargetPlatform { iOS, Android }

expect fun getPlatform(): TargetPlatform

expect fun randomUUID(): String

expect fun getAppVersionName(): String

expect fun exitApp()

fun Modifier.appNavigationBarsPadding(): Modifier {
    return if (getPlatform() == TargetPlatform.Android) this.navigationBarsPadding()
    else this
}
