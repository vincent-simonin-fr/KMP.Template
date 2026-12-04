import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    // Au lancement, avant le premier écran : Sentry d'abord (capte aussi un crash de Koin), puis Koin.
    init() {
        #if DEBUG
        let isDebug = true
        #else
        let isDebug = false
        #endif
        let version = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? ""
        let build = Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? ""
        let release = "\(Bundle.main.bundleIdentifier ?? "")@\(version)+\(build)"
        MonitoringKt.initializeSentry(isDebug: isDebug, release: release)
        KoinInit_iosKt.doInitKoinIos(isDebug: isDebug)
    }

    var body: some Scene {
        WindowGroup {
            // Plein écran : la barre et les racines Compose gèrent elles-mêmes les zones sûres.
            AppTabView().ignoresSafeArea()
        }
    }
}