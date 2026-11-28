package com.barakah354.sixqs

enum class TargetPlatform { iOS, Android }

expect fun getPlatform(): TargetPlatform

expect fun randomUUID(): String

expect fun getAppVersionName(): String

expect fun exitApp()
