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
        MonitoringKt.initializeSentry(isDebug: isDebug)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}