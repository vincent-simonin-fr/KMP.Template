package com.example.kmptemplate

import android.app.Application
import android.content.pm.ApplicationInfo
import androidx.core.content.pm.PackageInfoCompat
import com.example.kmptemplate.core.infrastructure.monitoring.initializeSentry
import com.example.kmptemplate.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

// Point d'entrée du processus Android, avant toute Activity : Sentry d'abord, pour capter aussi un crash de Koin.
class KMPTemplateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val info = packageManager.getPackageInfo(packageName, 0)
        val isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        initializeSentry(
            isDebug = isDebug,
            release = "$packageName@${info.versionName}+${PackageInfoCompat.getLongVersionCode(info)}"
        )
        initKoin(isDebug, appVersion = info.versionName.orEmpty()) {
            androidContext(this@KMPTemplateApplication)
            androidLogger()
        }
    }
}
