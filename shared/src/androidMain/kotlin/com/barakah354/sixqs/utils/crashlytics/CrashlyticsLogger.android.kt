package com.barakah354.sixqs.utils.crashlytics

import com.google.firebase.crashlytics.FirebaseCrashlytics

actual object CrashlyticsLogger {
    actual fun recordException(throwable: Throwable) {
        try {
            FirebaseCrashlytics.getInstance().recordException(throwable)
        } catch (e: Exception) {
            println("[Crashlytics] Failed to record exception: ${e.message}")
        }
    }

    actual fun log(message: String) {
        try {
            FirebaseCrashlytics.getInstance().log(message)
        } catch (e: Exception) {
            println("[Crashlytics] Failed to log: ${e.message}")
        }
    }

    actual fun setCustomKey(key: String, value: String) {
        try {
            FirebaseCrashlytics.getInstance().setCustomKey(key, value)
        } catch (e: Exception) {
            println("[Crashlytics] Failed to setCustomKey: ${e.message}")
        }
    }

    actual fun setUserId(userId: String) {
        try {
            FirebaseCrashlytics.getInstance().setUserId(userId)
        } catch (e: Exception) {
            println("[Crashlytics] Failed to setUserId: ${e.message}")
        }
    }
}