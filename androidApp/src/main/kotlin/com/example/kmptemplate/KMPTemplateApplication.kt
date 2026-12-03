package com.example.kmptemplate

import android.app.Application
import android.content.pm.ApplicationInfo
import com.example.kmptemplate.core.infrastructure.monitoring.initializeSentry

// Point d'entrée du processus Android, avant toute Activity : Sentry capte aussi les crashs du démarrage.
class KMPTemplateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeSentry(isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
    }
}
