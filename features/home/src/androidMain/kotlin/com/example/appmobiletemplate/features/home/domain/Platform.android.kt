package com.example.appmobiletemplate.features.home.domain

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
    override val model: String = Build.MODEL
}

actual fun getPlatform(): Platform = AndroidPlatform()