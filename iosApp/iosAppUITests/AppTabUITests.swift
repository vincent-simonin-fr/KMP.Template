import XCTest

// Barre d'onglets native : libellé système (« Recherche » en français), état conservé par onglet, Réglages empilé dans Accueil, retour.
// Doc Apple « User interface tests » : l'app est lancée à neuf pour chaque test.
final class AppTabUITests: XCTestCase {
    private var app: XCUIApplication!

    override func setUpWithError() throws {
        continueAfterFailure = false
        app = XCUIApplication()
        app.launch()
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
        field.tap()
        field.typeText("fip")
        XCTAssertTrue(app.staticTexts["Aucun résultat pour « fip »"].waitForExistence(timeout: 5))
        app.buttons["Fermer"].tap() // quitte la saisie : la barre réduite revient
        app.tabBars.buttons["Accueil"].tap()
        XCTAssertTrue(app.buttons["Clicked 0 times"].waitForExistence(timeout: 5))
    }

    func testTabKeepsStateAcrossTabs() {
        let counter = app.buttons["Clicked 0 times"]
        XCTAssertTrue(counter.waitForExistence(timeout: 15))
        counter.tap()
        app.tabBars.buttons["Directs"].tap()
        XCTAssertFalse(app.navigationBars.firstMatch.exists) // Direct n'a pas de barre du haut : pas de barre vide
        app.tabBars.buttons["Accueil"].tap()
        XCTAssertTrue(app.buttons["Clicked 1 times"].waitForExistence(timeout: 5))
    }

    func testSettingsStacksInHomeTab() {
        openSettings()
        XCTAssertTrue(app.tabBars.firstMatch.exists) // la barre reste visible dans le sous-écran
        XCTAssertFalse(app.navigationBars.buttons["Réglages"].exists) // pas d'engrenage sur Réglages
        app.tabBars.buttons["Directs"].tap()
        app.tabBars.buttons["Accueil"].tap()
        XCTAssertTrue(app.staticTexts["Thème"].waitForExistence(timeout: 5)) // Réglages reste dans la pile Accueil
        app.navigationBars.buttons["Retour"].tap()
        XCTAssertTrue(app.buttons["Clicked 0 times"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.navigationBars.buttons["Réglages"].waitForExistence(timeout: 5)) // engrenage revenu
    }

    func testEdgeSwipeGoesBack() {
        openSettings()
        let start = app.coordinate(withNormalizedOffset: CGVector(dx: 0.01, dy: 0.5))
        let end = app.coordinate(withNormalizedOffset: CGVector(dx: 0.9, dy: 0.5))
        start.press(forDuration: 0.05, thenDragTo: end)
        XCTAssertTrue(app.buttons["Clicked 0 times"].waitForExistence(timeout: 5))
    }

    private func openSettings() {
        // Bouton de la barre de navigation native, pas un bouton dessiné par Compose.
        let settings = app.navigationBars.buttons["Réglages"]
        XCTAssertTrue(settings.waitForExistence(timeout: 15))
        settings.tap()
        XCTAssertTrue(app.staticTexts["Thème"].waitForExistence(timeout: 5))
        // Accueil a quitté l'écran : sinon les tests de retour passeraient même si le retour ne faisait rien.
        XCTAssertTrue(app.buttons["Clicked 0 times"].waitForNonExistence(timeout: 5))
    }
}
