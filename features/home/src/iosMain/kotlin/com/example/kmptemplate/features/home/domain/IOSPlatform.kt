package com.example.kmptemplate.features.home.domain

import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String =
        UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override val model: String = UIDevice.currentDevice.model
}
