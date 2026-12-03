package com.example.kmptemplate

import android.app.Application
import android.content.pm.ApplicationInfo
import androidx.core.content.pm.PackageInfoCompat
import com.example.kmptemplate.core.infrastructure.monitoring.initializeSentry

// Point d'entrée du processus Android, avant toute Activity : Sentry capte aussi les crashs du démarrage.
class KMPTemplateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val info = packageManager.getPackageInfo(packageName, 0)
        initializeSentry(
            isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0,
            release = "$packageName@${info.versionName}+${PackageInfoCompat.getLongVersionCode(info)}"
        )
    }
}
