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
        KoinInit_iosKt.doInitKoinIos(isDebug: isDebug, appVersion: version)
    }

    // Splash animé au lancement (un seul par processus : lancement à froid), retiré quand il se termine.
    @State private var splash = true

    var body: some Scene {
        WindowGroup {
            ZStack {
                // Plein écran : la barre et les racines Compose gèrent elles-mêmes les zones sûres.
                AppTabView().ignoresSafeArea()
                if splash {
                    SplashView { splash = false }.ignoresSafeArea()
                }
            }
        }
    }
}

// Vue Compose du splash (SplashOverlay, code partagé), posée par-dessus la barre d'onglets.
struct SplashView: UIViewControllerRepresentable {
    let onFinish: () -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        SplashViewControllerKt.SplashViewController(onFinish: onFinish)
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}