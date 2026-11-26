package com.barakah354.sixqs.utils.crashlytics

expect object CrashlyticsLogger {
    fun recordException(throwable: Throwable)
    fun log(message: String)
    fun setCustomKey(key: String, value: String)
    fun setUserId(userId: String)
}