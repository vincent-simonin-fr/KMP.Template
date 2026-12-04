import SwiftUI
import UIKit
import ComposeApp

// Barre d'onglets native UIKit (doc Apple UITabBarController.tabs, UITab, UISearchTab) : un onglet par
// AppTab Kotlin, chacun avec sa racine Compose, créée au premier affichage puis gardée par le contrôleur.
// Libellés Kotlin (strings.xml, lus par tabLabel) ; icônes Material d'Android recopiées en SVG dans Assets.xcassets (TabIconsTest).
// Monochrome : contour, et icône pleine pour l'onglet sélectionné via UITab.selectedImage (iOS 26.1+ ;
// avant, contour partout et seule la pastille grise marque la sélection). UIKit plutôt que le TabView
// SwiftUI : SwiftUI n'a pas d'image sélectionnée, et changer l'image à chaque sélection perturbait
// l'accessibilité du contenu Compose (tests d'interface instables).
// Recherche : UISearchTab, icône et libellé du système (« Recherche », région de développement fr). Son écran
// porte un UISearchController : onglet ouvert, le système réduit la barre au bouton de l'onglet précédent
// et y place le champ de saisie (doc Apple UISearchTab, UINavigationItem.searchController).
struct AppTabView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UITabBarController {
        let controller = UITabBarController()
        controller.tabs = AppTab.entries.map(makeTab)
        // iOS 27 : un UISearchTab reste dans la capsule tant qu'il n'est pas désigné « proéminent » (doc Apple
        // prominentTabIdentifier) ; ainsi désigné, il devient le bouton rond détaché à droite.
        if #available(iOS 27.0, *) {
            controller.prominentTabIdentifier = controller.tabs.first { $0 is UISearchTab }?.identifier
        }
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
        let item = UITab(title: TabLabelKt.tabLabel(tab: tab), image: image(icon(tab)), identifier: tab.name, viewControllerProvider: content)
        if #available(iOS 26.1, *) {
            item.selectedImage = image("\(icon(tab))_filled")
        }
        return item
    }

    // Barre du haut native (doc Apple UINavigationController, UINavigationItem, UIBarButtonItem) : décrite par
    // Kotlin (TopBar) pour l'écran du haut de la pile Compose ; la pile elle-même reste en Kotlin (Navigation 3).
    private func makeContent(_ tab: AppTab) -> UIViewController {
        let navigation = UINavigationController()
        let query = SearchQuery()
        let root = TabViewControllerKt.TabViewController(tab: tab, searchQuery: query) { [weak navigation] bar in
            guard let navigation, let root = navigation.viewControllers.first else { return }
            navigation.setNavigationBarHidden(bar == nil, animated: false)
            root.navigationItem.title = bar?.title
            root.navigationItem.leftBarButtonItem = bar?.back.map { button("chevron.backward", $0) }
            root.navigationItem.rightBarButtonItem = bar?.settings.map { button("gearshape", $0) }
        }
        if tab == .search {
            root.navigationItem.searchController = QuerySearchController(query)
        }
        root.navigationItem.largeTitleDisplayMode = .never
        navigation.viewControllers = [root]
        return navigation
    }

    // Libellé et action fournis par Kotlin (BarButton) : aucun texte en Swift.
    private func button(_ symbol: String, _ bar: BarButton) -> UIBarButtonItem {
        let action = bar.onClick
        let button = UIBarButtonItem(image: UIImage(systemName: symbol), primaryAction: UIAction { _ in action() })
        button.accessibilityLabel = bar.label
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
        case .music: return "ic_music"
        case .live: return "ic_live"
        case .library: return "ic_library"
        default:
            // Nouvel AppTab Kotlin : ajouter son icône ici et dans Assets.xcassets. Arrêt en Debug (tests compris).
            assertionFailure("Icône manquante pour l'onglet \(tab)")
            return "ic_home"
        }
    }
}

// Champ de recherche natif de l'onglet Recherche : recopie chaque frappe dans SearchQuery (Kotlin), lu par
// l'écran Compose. Doc Apple UISearchResultsUpdating. Il est son propre « updater » : searchResultsUpdater
// est une référence faible, un objet à part serait libéré.
final class QuerySearchController: UISearchController, UISearchResultsUpdating {
    private let query: SearchQuery

    init(_ query: SearchQuery) {
        self.query = query
        super.init(searchResultsController: nil)
        searchResultsUpdater = self
        // Les résultats s'affichent dans l'écran Compose lui-même : ne pas l'assombrir pendant la saisie.
        obscuresBackgroundDuringPresentation = false
        searchBar.placeholder = TabLabelKt.searchHint()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) non utilisé : contrôleur créé par code")
    }

    func updateSearchResults(for searchController: UISearchController) {
        query.text = searchController.searchBar.text ?? ""
    }
}
