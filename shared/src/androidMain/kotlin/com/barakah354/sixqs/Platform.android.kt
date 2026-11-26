package com.barakah354.sixqs

import android.content.Context
import android.os.Build
import android.os.Process
import org.koin.core.context.GlobalContext
import java.util.UUID
import kotlin.system.exitProcess

actual fun getPlatform(): TargetPlatform = TargetPlatform.Android

actual fun randomUUID(): String = UUID.randomUUID().toString()

actual fun getAppVersionName(): String {
    return try {
        val context = GlobalContext.get().get<Context>()
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        packageInfo.versionName ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }
}

actual fun exitApp() {
    try {
        val context = GlobalContext.get().get<Context>()
        if (context is android.app.Activity) {
            context.finishAffinity()
        }
    } catch (_: Exception) {}
    Process.killProcess(Process.myPid())
    exitProcess(0)
}