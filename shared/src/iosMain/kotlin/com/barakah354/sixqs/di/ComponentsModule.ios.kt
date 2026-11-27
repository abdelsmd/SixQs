package com.barakah354.sixqs.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.data.database.AppDatabase
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSBundle
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

actual fun getNativeAppModule() = module {
    single<KSafe> { KSafe() }
    single<AppRemoteConfig> { DefaultAppRemoteConfig() }

    // Local
    single<AppDatabase> {
        Room.databaseBuilder<AppDatabase>(databasePath("com.barakah354.sixqs.app_database.db"))
            .setDriver(BundledSQLiteDriver())
            .fallbackToDestructiveMigration(dropAllTables = true)
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun databasePath(dbName: String): String {
    val fileManager = NSFileManager.defaultManager

    // Recommended directory for app internal databases (Application Support)
    val appSupportDir = fileManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )?.path ?: error("Application Support directory not found")

    val targetPath = "$appSupportDir/$dbName"

    // If an existing database exists in NSDocumentDirectory from previous builds, migrate it first
    val documentDir = fileManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )?.path

    if (documentDir != null) {
        val oldPath = "$documentDir/$dbName"
        if (fileManager.fileExistsAtPath(oldPath) && !fileManager.fileExistsAtPath(targetPath)) {
            memScoped {
                val error = alloc<ObjCObjectVar<NSError?>>()
                if (fileManager.moveItemAtPath(oldPath, targetPath, error.ptr)) {
                    listOf("-shm", "-wal").forEach { suffix ->
                        val oldJournal = "$oldPath$suffix"
                        val targetJournal = "$targetPath$suffix"
                        if (fileManager.fileExistsAtPath(oldJournal)) {
                            fileManager.moveItemAtPath(oldJournal, targetJournal, null)
                        }
                    }
                } else {
                    println("Failed to migrate database from Documents to Application Support: ${error.value?.localizedDescription}")
                }
            }
        }
    }

    // Prepopulate database from iOS app bundle if target database does not exist yet (atomic copy)
    if (!fileManager.fileExistsAtPath(targetPath)) {
        val bundleDbPath = NSBundle.mainBundle.pathForResource("database", ofType = "db")
        if (bundleDbPath != null) {
            val tmpPath = "$targetPath.tmp"
            fileManager.removeItemAtPath(tmpPath, null) // clean up any leftover from a previous crash
            memScoped {
                val error = alloc<ObjCObjectVar<NSError?>>()
                val copied = fileManager.copyItemAtPath(bundleDbPath, tmpPath, error.ptr)
                val moved = copied && fileManager.moveItemAtPath(tmpPath, targetPath, error.ptr)
                if (!moved) {
                    println("Prepopulated DB copy failed: ${error.value?.localizedDescription}")
                    fileManager.removeItemAtPath(tmpPath, null)
                }
            }
        }
    }

    // Exclude database from iCloud backup (Apple Data Storage Guidelines)
    if (fileManager.fileExistsAtPath(targetPath)) {
        val targetUrl = NSURL.fileURLWithPath(targetPath)
        targetUrl.setResourceValue(value = true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    }

    return targetPath
}