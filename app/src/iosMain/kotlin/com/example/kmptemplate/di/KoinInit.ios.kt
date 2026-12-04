package com.example.kmptemplate.di

// Point d'entrée appelé depuis Swift (iOSApp.init) ; exporté en doInitKoinIos (préfixe init réservé en Objective-C).
fun initKoinIos(isDebug: Boolean) = initKoin(isDebug)
