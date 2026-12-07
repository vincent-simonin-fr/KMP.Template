import XCTest

// Barre d'onglets native : libellé système (« Recherche » en français), état conservé par onglet, Réglages empilé dans Accueil, retour.
// Doc Apple « User interface tests » : l'app est lancée à neuf pour chaque test.
final class AppTabUITests: XCTestCase {
    private var app: XCUIApplication!

    override func setUpWithError() throws {
        continueAfterFailure = false
        app = XCUIApplication()
        app.launch()
        // Splash animé (1,2 s) posé sur la barre : il bloque les touches tant qu'il est là.
        XCTAssertTrue(app.staticTexts["KMPTemplate"].waitForNonExistence(timeout: 10))
    }

    func testSearchTabUsesFrenchSystemLabel() {
        XCTAssertTrue(app.tabBars.buttons["Recherche"].waitForExistence(timeout: 15))
    }

    // Musique est le deuxième onglet, entre Accueil et Directs.
    func testMusicTabIsSecond() {
        let music = app.tabBars.buttons["Musique"]
        XCTAssertTrue(music.waitForExistence(timeout: 15))
        XCTAssertLessThan(app.tabBars.buttons["Accueil"].frame.minX, music.frame.minX)
        XCTAssertLessThan(music.frame.minX, app.tabBars.buttons["Directs"].frame.minX)
    }

    // Recherche détachée des autres onglets (bouton rond à droite) : un écart la sépare du dernier onglet de la capsule.
    func testSearchTabIsSetApart() {
        let search = app.tabBars.buttons["Recherche"]
        XCTAssertTrue(search.waitForExistence(timeout: 15))
        let library = app.tabBars.buttons["Bibliothèque"].frame
        let gap = search.frame.minX - library.maxX
        XCTAssertGreaterThan(gap, 4, "Bibliothèque \(library), Recherche \(search.frame)")
    }

    // Recherche ouverte : le champ natif prend place dans la barre du bas, l'écran Compose reçoit le texte tapé,
    // et le bouton de l'onglet précédent y ramène.
    func testSearchFieldLivesInTabBar() {
        let search = app.tabBars.buttons["Recherche"]
        XCTAssertTrue(search.waitForExistence(timeout: 15))
        search.tap()
        // L'accessibilité range le champ à côté de la barre, pas dedans : on vérifie sa position.
        let field = app.searchFields["Rechercher une station"]
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        XCTAssertTrue(app.tabBars.firstMatch.frame.contains(field.frame), "champ hors de la barre du bas : \(field.frame)")
        XCTAssertTrue(app.staticTexts["Tapez le nom d'une station"].exists)
        type("fip", into: field)
        XCTAssertTrue(app.staticTexts["Aucun résultat pour « fip »"].waitForExistence(timeout: 5))
        app.buttons["Fermer"].tap() // quitte la saisie : la barre réduite revient
        app.tabBars.buttons["Accueil"].tap()
        XCTAssertTrue(app.navigationBars.buttons["Réglages"].waitForExistence(timeout: 5))
    }

    func testLiveTabHasNoTopBar() {
        let live = app.tabBars.buttons["Directs"]
        XCTAssertTrue(live.waitForExistence(timeout: 15))
        live.tap()
        XCTAssertFalse(app.navigationBars.firstMatch.exists) // pas de barre vide
    }

    func testSettingsStacksInHomeTab() {
        openSettings()
        XCTAssertTrue(app.tabBars.firstMatch.exists) // la barre reste visible dans le sous-écran
        XCTAssertFalse(app.navigationBars.buttons["Réglages"].exists) // pas d'engrenage sur Réglages
        app.tabBars.buttons["Directs"].tap()
        app.tabBars.buttons["Accueil"].tap()
        XCTAssertTrue(app.staticTexts["Thème"].waitForExistence(timeout: 5)) // Réglages reste dans la pile Accueil
        app.navigationBars.buttons["Retour"].tap()
        XCTAssertTrue(app.navigationBars.buttons["Réglages"].waitForExistence(timeout: 5)) // engrenage revenu
    }

    func testEdgeSwipeGoesBack() {
        openSettings()
        let start = app.coordinate(withNormalizedOffset: CGVector(dx: 0.01, dy: 0.5))
        let end = app.coordinate(withNormalizedOffset: CGVector(dx: 0.9, dy: 0.5))
        start.press(forDuration: 0.05, thenDragTo: end)
        XCTAssertTrue(app.navigationBars.buttons["Réglages"].waitForExistence(timeout: 5)) // engrenage d'Accueil
    }

    // Captures des fiches App Store, lancé seulement par branding/screenshots.sh (STORE_SCREENSHOTS=1, transmis
    // par xcodebuild via TEST_RUNNER_STORE_SCREENSHOTS) : sauté en CI. Le script extrait les pièces jointes.
    func testStoreScreenshots() throws {
        try XCTSkipUnless(ProcessInfo.processInfo.environment["STORE_SCREENSHOTS"] == "1", "branding/screenshots.sh")
        app.tabBars.buttons["Directs"].tap()
        for _ in 0..<2 { // les deux premières stations : la suivante prend la place de « Ajouter » touchée
            let add = app.buttons["Ajouter aux favoris"].firstMatch
            XCTAssertTrue(add.waitForExistence(timeout: 30))
            add.tap()
        }
        snapshot("1_directs")
        app.tabBars.buttons["Bibliothèque"].tap()
        XCTAssertTrue(app.buttons["Retirer des favoris"].waitForExistence(timeout: 5))
        snapshot("2_bibliotheque")
        app.tabBars.buttons["Accueil"].tap()
        openSettings()
        snapshot("4_reglages")
        app.tabBars.buttons["Recherche"].tap()
        let field = app.searchFields["Rechercher une station"]
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        type("France", into: field)
        XCTAssertTrue(app.staticTexts["Aucun résultat pour « France »"].waitForExistence(timeout: 5))
        snapshot("3_recherche")
    }

    private func snapshot(_ name: String) {
        sleep(1) // fin des animations (sélection d'onglet, cœur)
        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = name
        shot.lifetime = .keepAlways
        add(shot)
    }

    // Sur la CI, le focus arrive parfois plusieurs secondes après le tap, et le clavier du simulateur peut ne jamais
    // s'afficher : typeText n'exige que le focus. « Fermer » n'apparaît qu'une fois la recherche active (champ en saisie).
    private func type(_ text: String, into field: XCUIElement) {
        XCTAssertFalse(app.buttons["Fermer"].exists, "recherche déjà active avant le tap")
        field.tap()
        XCTAssertTrue(app.buttons["Fermer"].waitForExistence(timeout: 30), "champ de recherche jamais activé")
        field.typeText(text)
    }

    private func openSettings() {
        // Bouton de la barre de navigation native, pas un bouton dessiné par Compose.
        let settings = app.navigationBars.buttons["Réglages"]
        XCTAssertTrue(settings.waitForExistence(timeout: 15))
        settings.tap()
        XCTAssertTrue(app.staticTexts["Thème"].waitForExistence(timeout: 5))
        // Accueil a quitté l'écran (engrenage parti) : sinon les tests de retour passeraient même si le retour
        // ne faisait rien.
        XCTAssertTrue(settings.waitForNonExistence(timeout: 5))
    }
}
