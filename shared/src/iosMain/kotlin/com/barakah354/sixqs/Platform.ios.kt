package com.barakah354.sixqs

import platform.Foundation.NSBundle
import platform.Foundation.NSUUID
import platform.posix.exit

actual fun getPlatform(): TargetPlatform = TargetPlatform.iOS

actual fun randomUUID(): String = NSUUID().UUIDString()

actual fun getAppVersionName(): String {
    return (NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String) ?: "1.0.0"
}

actual fun exitApp() {
    exit(0)
}