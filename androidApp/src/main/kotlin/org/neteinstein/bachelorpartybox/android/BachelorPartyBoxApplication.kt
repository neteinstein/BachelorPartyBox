package org.neteinstein.bachelorpartybox.android

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.neteinstein.bachelorpartybox.app.di.initKoin

class BachelorPartyBoxApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@BachelorPartyBoxApplication) }
    }
}
