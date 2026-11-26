package com.barakah354.sixqs.utils.languages

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.ResourceEnvironment
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import platform.Foundation.NSLocale
import platform.objc.class_getClassMethod
import platform.objc.imp_implementationWithBlock
import platform.objc.imp_removeBlock
import platform.objc.method_getImplementation
import platform.objc.method_setImplementation
import platform.objc.sel_registerName

private val localeMutex = Mutex()

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun getResourceEnvironmentForLanguage(languageCode: String): ResourceEnvironment {
    val sel = sel_registerName("preferredLanguages")
    val method = class_getClassMethod(NSLocale, sel)
    if (method == null) {
        return getSystemResourceEnvironment()
    }

    val originalImp = method_getImplementation(method)
    val block: (Any?) -> List<String> = { _ -> listOf(languageCode) }
    val newImp = imp_implementationWithBlock(block)

    return try {
        if (newImp != null) {
            method_setImplementation(method, newImp)
        }
        getSystemResourceEnvironment()
    } finally {
        if (newImp != null) {
            method_setImplementation(method, originalImp)
            imp_removeBlock(newImp)
        }
    }
}

actual suspend fun getLocalizedString(
    languageCode: String,
    resource: StringResource,
    args: List<Any>
): String {
    val env = localeMutex.withLock {
        getResourceEnvironmentForLanguage(languageCode)
    }

    val resolvedArgs = args.map { arg ->
        if (arg is StringResource) {
            getLocalizedString(languageCode, arg)
        } else {
            arg
        }
    }

    return if (resolvedArgs.isEmpty()) {
        getString(env, resource)
    } else {
        getString(env, resource, *resolvedArgs.toTypedArray())
    }
}