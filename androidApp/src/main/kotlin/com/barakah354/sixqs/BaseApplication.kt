package com.barakah354.sixqs

import android.app.Application
import com.barakah354.sixqs.di.initKoin
import org.koin.android.ext.koin.androidContext

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@BaseApplication)
        }
    }
}