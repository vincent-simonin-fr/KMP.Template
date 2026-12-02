package com.example.appmobiletemplate.features.home.domain

import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override val model: String = UIDevice.currentDevice.model
}

actual fun getPlatform(): Platform = IOSPlatform()