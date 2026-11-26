package com.barakah354.sixqs.utils.crashlytics

interface CrashlyticsDelegate {
    fun recordException(name: String, message: String, stackTrace: String)
    fun log(message: String)
    fun setCustomKey(key: String, value: String)
    fun setUserId(userId: String)
}

actual object CrashlyticsLogger {
    var delegate: CrashlyticsDelegate? = null

    fun setDelegate(delegate: CrashlyticsDelegate?) {
        this.delegate = delegate
    }

    actual fun recordException(throwable: Throwable) {
        val d = delegate
        if (d != null) {
            val name = throwable::class.simpleName ?: "Throwable"
            val message = throwable.message ?: name
            val stackTrace = throwable.stackTraceToString()
            d.recordException(name, message, stackTrace)
        } else {
            println("[Crashlytics iOS fallback] Exception: ${throwable.message}")
        }
    }

    actual fun log(message: String) {
        val d = delegate
        if (d != null) {
            d.log(message)
        } else {
            println("[Crashlytics iOS fallback] Log: $message")
        }
    }

    actual fun setCustomKey(key: String, value: String) {
        delegate?.setCustomKey(key, value)
    }

    actual fun setUserId(userId: String) {
        delegate?.setUserId(userId)
    }
}