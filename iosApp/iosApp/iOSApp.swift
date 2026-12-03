import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    // Au lancement, avant le premier écran : Sentry capte aussi les crashs du démarrage.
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
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}