package com.barakah354.sixqs.di

import androidx.room.Room
import com.barakah354.sixqs.data.config.AndroidAppRemoteConfig
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.database.AppDatabase
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual fun getNativeAppModule() = module {
    single<KSafe> { KSafe(androidContext()) }
    single<AppRemoteConfig> { AndroidAppRemoteConfig() }

    // Local
    single<AppDatabase> {
        val appContext = androidContext().applicationContext
        val builder = Room.databaseBuilder(appContext, AppDatabase::class.java, "com.barakah354.sixqs.app_database.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .setQueryCoroutineContext(Dispatchers.IO)

        // prepopulate database if a database.db is available in assets
        val hasAssetDb = try {
            appContext.assets.open("database.db").use { true }
        } catch (_: Exception) {
            false
        }

        if (hasAssetDb) builder.createFromAsset("database.db").build()
        else builder.build()
    }
}