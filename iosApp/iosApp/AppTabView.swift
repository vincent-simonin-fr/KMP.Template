import SwiftUI
import UIKit
import ComposeApp

// Barre d'onglets native UIKit (doc Apple UITabBarController.tabs, UITab, UISearchTab) : un onglet par
// AppTab Kotlin, chacun avec sa racine Compose, créée au premier affichage puis gardée par le contrôleur.
// Libellés Kotlin ; icônes Material d'Android recopiées en SVG dans Assets.xcassets (TabIconsTest).
// Monochrome : contour, et icône pleine pour l'onglet sélectionné via UITab.selectedImage (iOS 26.1+ ;
// avant, contour partout et seule la pastille grise marque la sélection). UIKit plutôt que le TabView
// SwiftUI : SwiftUI n'a pas d'image sélectionnée, et changer l'image à chaque sélection perturbait
// l'accessibilité du contenu Compose (tests d'interface instables).
// Recherche : UISearchTab, icône et libellé du système (« Recherche », région de développement fr).
struct AppTabView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UITabBarController {
        let controller = UITabBarController()
        controller.tabs = AppTab.entries.map(makeTab)
        // Sans couleur : noir en clair, blanc en sombre.
        controller.view.tintColor = .label
        return controller
    }

    func updateUIViewController(_ controller: UITabBarController, context: Context) {}

    private func makeTab(_ tab: AppTab) -> UITab {
        let content: (UITab) -> UIViewController = { _ in makeContent(tab) }
        if tab == .search {
            return UISearchTab(viewControllerProvider: content)
        }
        let item = UITab(title: tab.label, image: image(icon(tab)), identifier: tab.name, viewControllerProvider: content)
        if #available(iOS 26.1, *) {
            item.selectedImage = image("\(icon(tab))_filled")
        }
        return item
    }

    // Barre du haut native (doc Apple UINavigationController, UINavigationItem, UIBarButtonItem) : décrite par
    // Kotlin (TopBar) pour l'écran du haut de la pile Compose ; la pile elle-même reste en Kotlin (Navigation 3).
    private func makeContent(_ tab: AppTab) -> UIViewController {
        let navigation = UINavigationController()
        let root = TabViewControllerKt.TabViewController(tab: tab) { [weak navigation] bar in
            guard let navigation, let root = navigation.viewControllers.first else { return }
            navigation.setNavigationBarHidden(bar == nil, animated: false)
            root.navigationItem.title = bar?.title
            root.navigationItem.leftBarButtonItem = bar?.onBack.map { button("chevron.backward", "Retour", $0) }
            root.navigationItem.rightBarButtonItem = bar?.onOpenSettings.map { button("gearshape", "Réglages", $0) }
        }
        root.navigationItem.largeTitleDisplayMode = .never
        navigation.viewControllers = [root]
        return navigation
    }

    private func button(_ symbol: String, _ label: String, _ action: @escaping () -> Void) -> UIBarButtonItem {
        let button = UIBarButtonItem(image: UIImage(systemName: symbol), primaryAction: UIAction { _ in action() })
        button.accessibilityLabel = label
        return button
    }

    // Nom absent du catalogue : arrêt en Debug (tests compris) plutôt qu'un onglet sans icône.
    private func image(_ name: String) -> UIImage? {
        let image = UIImage(named: name)
        assert(image != nil, "Icône \(name) absente d'Assets.xcassets")
        return image
    }

    private func icon(_ tab: AppTab) -> String {
        switch tab {
        case .home: return "ic_home"
        case .live: return "ic_live"
        case .library: return "ic_library"
        default:
            // Nouvel AppTab Kotlin : ajouter son icône ici et dans Assets.xcassets. Arrêt en Debug (tests compris).
            assertionFailure("Icône manquante pour l'onglet \(tab)")
            return "ic_home"
        }
    }
}
