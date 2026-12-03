# 13b — Koin au lancement, navigation par piles, barre d'état : plan de réalisation

> Exécution tâche par tâche. Les étapes utilisent des cases à cocher (`- [ ]`).

**But :** préparer l'app à avoir plusieurs racines Compose (la barre iOS de 13c), en suivant les modèles officiels de chaque bibliothèque.

**Architecture :**
- **Koin** démarre une seule fois, au lancement de l'app, selon le modèle multiplateforme de la documentation Koin :
  - `initKoin(config)` dans le code commun ;
  - sur Android, `androidContext` et `androidLogger` ;
  - sur iOS, un point d'entrée `initKoinIos()`.
- **Navigation** : la recette officielle Navigation 3 « multiple back stacks » est adoptée :
  - `NavigationState` contient l'onglet courant et une pile par onglet ;
  - `Navigator` gère `navigate` et `goBack` ;
  - `toEntries` assemble les entrées affichées, avec la sortie par l'Accueil.
  - En 13c, chaque racine iOS réutilisera ce même état, avec un seul onglet.
- **Barre d'état Android** : elle suit le thème de l'app, selon la documentation Android « System bar icons » (`WindowCompat.getInsetsController(...).isAppearanceLightStatusBars`), appliquée dans un `SideEffect` comme dans le thème Compose généré par Android Studio.

**Pile technique :** Koin 4.2.2 (`koin-core`, `koin-android`), Navigation 3, AndroidX Activity 1.13.0 (`LocalActivity`), AndroidX Core (`WindowCompat`), expect/actual.

**Tests :** kotlin.test, Compose UI test (`org.jetbrains.compose.ui:ui-test` 1.12.2 sur iOS, `androidx.compose.ui:ui-test-junit4-android` 1.12.1 sur Android), émulateur Android en CI (`reactivecircus/android-emulator-runner`).

**Conception :** `docs/specs/2026-12-03-base-ui-design.md`, sections « Démarrage », « Navigation » et « Découpage ».

## Références officielles suivies

- **Koin 4.2.2**, [Starting Koin › Kotlin Multiplatform](https://github.com/insertkoinio/koin/blob/4.2.2/docs/reference/koin-core/starting-koin.md) et [KMP setup](https://github.com/insertkoinio/koin/blob/4.2.2/docs/reference/koin-core/kmp-setup.md) :
  - `fun initKoin(config: KoinAppDeclaration? = null) { startKoin { config?.invoke(this); modules(…) } }` ;
  - Android : `initKoin { androidContext(this@App); androidLogger() }` ;
  - iOS : `fun initKoinIos() = initKoin()`.
- **Koin Compose 4.2.2**, [startKoin with Android Application class](https://github.com/insertkoinio/koin/blob/4.2.2/docs/reference/koin-compose/compose.md) : quand Koin est démarré hors de Compose, `koinInject` et `koinViewModel` le trouvent sans composable `KoinApplication`.
- **Navigation 3**, [nav3-recipes › multiplestacks](https://github.com/android/nav3-recipes/tree/main/app/src/main/java/com/example/nav3recipes/multiplestacks) et le [migration guide](https://github.com/android/nav3-recipes/blob/main/docs/migration-guide.md) : `rememberNavigationState`, `NavigationState`, `Navigator` et `toEntries`.
- **Compose Multiplatform**, [Navigation 3](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html) : sur iOS, `rememberNavBackStack(config, …)` avec une `SavedStateConfiguration` qui déclare les routes en `polymorphic(NavKey::class)`. Le projet le fait déjà avec `navConfig`.
- **Compose Multiplatform**, [Testing Compose Multiplatform UI](https://kotlinlang.org/docs/multiplatform/compose-test.html) :
  - `org.jetbrains.compose.ui:ui-test` et `runComposeUiTest` (`androidx.compose.ui.test.v2`), lancés sur iOS par `iosSimulatorArm64Test` ;
  - sur Android, ces tests ne tournent qu'en test instrumenté (appareil) : `withDeviceTestBuilder { sourceSetTreeName = "test" }`, `testInstrumentationRunner`, `androidx.compose.ui:ui-test-junit4-android`, et un `src/androidDeviceTest/AndroidManifest.xml` qui déclare `androidx.activity.ComponentActivity` ;
  - ils ne peuvent pas tourner dans les tests locaux Android (`androidHostTest`).
- **android-emulator-runner**, [README v2](https://github.com/ReactiveCircus/android-emulator-runner) : étape « Enable KVM » (règle udev), puis `reactivecircus/android-emulator-runner@v2` avec `api-level` et `script: ./gradlew connectedCheck`.
- **Android**, [Edge-to-edge › System bar icons](https://developer.android.com/develop/ui/views/layout/edge-to-edge#system-bar-icons) : `enableEdgeToEdge` adapte les icônes au thème **du téléphone**. Pour suivre le thème de l'app, il faut les régler soi-même avec `WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false`.

## Adaptations des recettes (décisions)

- **Onglets** : `NavigationState` repère les onglets par **`AppTab`** (l'enum existant), et non par `NavKey`.
  - La recette sauvegarde l'onglet courant en `NavKey`, avec `rememberSerializable` et `NavKeySerializer`. Sur iOS, ce choix exigerait le `SerializersModule` polymorphe.
  - Un enum se sauvegarde simplement avec `rememberSaveable`, et `AppTab` porte déjà libellé, icônes et route racine.
  - Coût si c'est un mauvais choix : faible, l'enum reste interne à `app`.
- **Configuration des piles** : `rememberNavBackStack(navConfig, tab.root)` garde `navConfig`, car il n'y a pas de réflexion sur iOS. La recette, écrite pour Android, utilise la variante sans configuration.
- **Décorateurs** : `toEntries` garde aussi `rememberViewModelStoreNavEntryDecorator()`, comme aujourd'hui, en plus du décorateur d'état de la recette. Un ViewModel est créé par entrée et détruit quand l'entrée quitte sa pile.
- **Barre d'état** : Now in Android rappelle `enableEdgeToEdge(SystemBarStyle.auto { darkTheme })` depuis l'Activity. L'Activity y lit le thème dans un flux, avec `lifecycleScope` et `repeatOnLifecycle`.
  - Nous suivons plutôt la documentation Android, `isAppearanceLight*Bars`, appliquée depuis Compose. Le thème est calculé dans `App()`, en code commun partagé avec iOS. Le recalculer dans l'Activity dupliquerait la lecture du réglage et la règle Système / Clair / Sombre.
  - Coût si c'est un mauvais choix : au premier affichage, les icônes suivent le thème du téléphone pendant une image, avant que Compose applique le réglage.
  - Ajout après la relecture finale : avant l'API 29, le fond de la barre de navigation suit le téléphone ; ses icônes ne sont réglées qu'à partir de l'API 29 (choix du développeur, plutôt que rappeler `enableEdgeToEdge` depuis Compose).
- **Tests Compose UI de la navigation dans `iosTest`** : la doc les met dans `commonTest`. Dans `app`, `commonTest` tourne aussi en test local Android (`androidHostTest`, pour `KoinGraphTest`), où la doc dit que les tests Compose UI ne tournent pas.
  - Coût si c'est un mauvais choix : ce test ne tourne pas sur Android ; le code testé (`toEntries`) est commun, et Android garde la vérification à l'écran de l'étape 5.
- **Dépendances de test Android dans `app`** : la doc place `ui-test-junit4-android` dans `androidApp` (`androidTestImplementation`). Le test de la barre d'état vit dans `app`, module bibliothèque, dont l'équivalent est le source set `androidDeviceTest`. Le manifeste `androidDeviceTest` de la doc remplace `ui-test-manifest` (même rôle : déclarer `ComponentActivity`).
- **Version `1.12.1` de `ui-test-junit4-android`** : la doc donne la version de sa propre Compose Multiplatform. Compose Multiplatform 1.12.2 résout `androidx.compose.ui:ui` en 1.12.1 sur Android ; aligner évite deux versions de Compose dans le test.
- **Émulateur CI en API 35** : le README donne 29 en exemple. L'API 35 est la première où l'affichage bord à bord est imposé, ce que la tâche 3 traite.
- **Composable de la pile d'un onglet** : la conception le place en 13b. Avec la recette, il n'est plus nécessaire : en 13c, chaque racine iOS appellera `rememberNavigationState` avec un seul onglet, puis `NavDisplay`.

## Contraintes globales

- **Koin** : démarré une seule fois au lancement, après Sentry pour que Sentry capte un éventuel crash de Koin, dans `KMPTemplateApplication.onCreate` et dans `iOSApp.init`.
- **Nouvelles dépendances** (validées par le développeur) :
  - `io.insert-koin:koin-android` `4.2.2` (`version.ref = "koin"`), seulement dans `androidApp` ;
  - `org.jetbrains.compose.ui:ui-test` (`version.ref = "composeMultiplatform"`), dans `iosTest` de `app` ;
  - `androidx.compose.ui:ui-test-junit4-android` `1.12.1` (nouvelle version `androidx-composeUiTest`), dans `androidDeviceTest` de `app` et `androidTestImplementation` d'`androidApp`, avec `androidx-testExt-junit` et `androidx-testRunner` déjà au catalogue.
- **Comportement Android inchangé** :
  - la sortie se fait par l'Accueil ;
  - Réglages est empilé sur la pile de l'onglet courant, c'est-à-dire Accueil, le seul onglet qui l'ouvre ;
  - l'état et les ViewModels de chaque onglet sont conservés.
- **Detekt** : zéro écart, sans baseline.
- **Noms** : les noms des recettes officielles sont gardés (`initKoin`, `initKoinIos`, `NavigationState`, `rememberNavigationState`, `Navigator`, `toEntries`), plus `SystemBarsStyle`, qui est le nôtre.
- **Écarts avec la documentation** : chaque écart est listé dans « Adaptations », avec sa raison et son coût. Pendant l'exécution, tout nouvel écart est consigné de la même façon et signalé au développeur.
- **Commits** : uniquement sur demande, en anglais, sans `Co-Authored-By` ni mention d'IA, et sans `git push`.

## Risques et tests qui les couvrent

| Risque | Test | Où il tourne |
|---|---|---|
| Koin non démarré, ou démarré deux fois (crash au lancement) | `KoinStartupTest`, `AppStartupTest` (tâche 1) | émulateur Android (CI) |
| Un module iOS (`actual`) ne se résout pas | `KoinInitTest` (tâche 1) | simulateur iOS (CI) |
| Règles de retour et de changement d'onglet | `NavigatorTest`, 8 cas (tâche 2) | JVM, simulateur iOS, émulateur |
| État d'un onglet perdu au changement d'onglet | `NavigationStateUiTest` (tâche 2) | simulateur iOS (CI) |
| Icônes de la barre d'état qui ne suivent pas le thème | `SystemBarsStyleTest` (tâche 3) | émulateur Android (CI) |

Restent à l'écran : la position de défilement de Direct (Android), et le rendu des captures de la tâche 3.

---

### Tâche 1 : Koin démarré au lancement (modèle officiel KMP)

**Fichiers :**
- Modifier `gradle/libs.versions.toml` : ajouter `koin-android = { module = "io.insert-koin:koin-android", version.ref = "koin" }`.
- Modifier `androidApp/build.gradle.kts` : ajouter `implementation(libs.koin.android)`.
- Créer `app/src/commonMain/kotlin/com/example/kmptemplate/di/KoinInit.kt`. On y déplace `appModules` depuis `App.kt`, sans changer son contenu ni sa visibilité `internal`, et on y ajoute `initKoin`.
- Créer `app/src/iosMain/kotlin/com/example/kmptemplate/di/KoinInit.ios.kt` avec `initKoinIos()`.
- Modifier `app/src/commonMain/kotlin/com/example/kmptemplate/App.kt` : retirer `KoinApplication` et `koinConfiguration`.
- Modifier `androidApp/src/main/kotlin/com/example/kmptemplate/KMPTemplateApplication.kt` : après `initializeSentry(...)`, appeler `initKoin { androidContext(this@KMPTemplateApplication); androidLogger() }`.
- Modifier `androidApp/src/main/kotlin/com/example/kmptemplate/MainActivity.kt` : supprimer `AppAndroidPreview`. Un aperçu ne démarre pas l'`Application`, donc il n'y a pas de Koin. Les aperçus se font écran par écran, avec un état factice, comme `HomeContentPreview`.
- Modifier `iosApp/iosApp/iOSApp.swift` : après Sentry, appeler `KoinInit_iosKt.doInitKoinIos()`. Le nom exact est à relire dans `ComposeApp.framework/Headers/ComposeApp.h` : l'export Objective-C renomme en `doInit…` les fonctions qui commencent par `init`.
- Modifier `app/src/androidHostTest/kotlin/com/example/kmptemplate/KoinGraphTest.kt` : seulement l'import de `appModules` s'il a changé de package.
- Modifier `gradle/libs.versions.toml` : `androidx-composeUiTest = "1.12.1"`, `androidx-compose-uiTestJunit4 = { module = "androidx.compose.ui:ui-test-junit4-android", version.ref = "androidx-composeUiTest" }`.
- Modifier `androidApp/build.gradle.kts` : `testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"` dans `defaultConfig` ; `androidTestImplementation` de `ui-test-junit4-android`, `androidx-testExt-junit` et `androidx-testRunner`.
- Test : créer `androidApp/src/androidTest/kotlin/com/example/kmptemplate/KoinStartupTest.kt` et `AppStartupTest.kt`.
- Test : créer `app/src/iosTest/kotlin/com/example/kmptemplate/di/KoinInitTest.kt`.

**Interfaces :**
- Produit, dans le package `com.example.kmptemplate.di` :
  - `fun initKoin(config: KoinAppDeclaration? = null)`, qui démarre Koin avec `startKoin { config?.invoke(this); modules(appModules) }` ;
  - `fun initKoinIos()`, dans `iosMain`, qui appelle `initKoin()`.

- [ ] **Étape 1 : écrire les tests qui échouent**

```kotlin
// androidApp/src/androidTest — sans Activity : l'Application seule doit avoir démarré Koin.
@RunWith(AndroidJUnit4::class)
class KoinStartupTest {
    @Test fun applicationStartsKoin() {
        val koin = GlobalContext.get()
        assertNotNull(koin.getOrNull<SettingsRepository>())
        assertNotNull(koin.getOrNull<FavoriteRepository>())
    }
}

// androidApp/src/androidTest — l'app réelle démarre sans crash et affiche l'onglet Accueil.
@RunWith(AndroidJUnit4::class)
class AppStartupTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    @Test fun homeTabIsShown() { rule.onNodeWithText("Accueil").assertIsDisplayed() }
}

// app/src/iosTest
class KoinInitTest {
    @AfterTest fun tearDown() = stopKoin()
    @Test fun initKoinIosResolvesRepositories() {
        initKoinIos()
        val koin = KoinPlatform.getKoin()
        assertNotNull(koin.getOrNull<SettingsRepository>())
        assertNotNull(koin.getOrNull<FavoriteRepository>())
    }
}
```

- [ ] **Étape 2 : vérifier qu'ils échouent**

Commandes : `./gradlew :app:iosSimulatorArm64Test` puis, émulateur lancé, `./gradlew :androidApp:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.kmptemplate.KoinStartupTest`.
Résultat attendu : iOS ne compile pas (`initKoinIos` n'existe pas) ; `KoinStartupTest` échoue (`KoinApplication has not been started`).

- [ ] **Étape 3 : ajouter les dépendances, écrire `KoinInit.kt` et `KoinInit.ios.kt`, puis modifier `App`, `KMPTemplateApplication`, `MainActivity` et `iOSApp.swift`**

- [ ] **Étape 4 : lancer Detekt et tous les tests**

Commande : `./gradlew detekt testAndroidHostTest iosSimulatorArm64Test :androidApp:connectedDebugAndroidTest --continue`
Résultat attendu : `BUILD SUCCESSFUL` ; `KoinGraphTest`, `KoinInitTest`, `KoinStartupTest` et `AppStartupTest` passent.

- [ ] **Étape 5 : lancer l'app sur Android et sur iOS**

- Sur chaque plateforme :
  - l'app démarre ;
  - Direct affiche les stations, ce qui prouve que Room, Ktor et Koin fonctionnent ;
  - Réglages change le thème, ce qui prouve que DataStore fonctionne.
- Commande : `adb logcat -d | grep -E "FATAL|\[Koin\]"`.
- Résultat attendu : aucune ligne `FATAL`, et des lignes de log Koin au démarrage, ce qui prouve qu'`androidLogger` est actif.

- [ ] **Étape 6 : proposer le commit au développeur**

Message proposé : `Start Koin once at app launch`.

---

### Tâche 2 : `NavigationState` et `Navigator` (recette multiple back stacks)

**Fichiers :**
- Créer `app/src/commonMain/kotlin/com/example/kmptemplate/navigation/NavigationState.kt`, avec `rememberNavigationState`, `NavigationState` et `toEntries`.
- Créer `app/src/commonMain/kotlin/com/example/kmptemplate/navigation/Navigator.kt`.
- Modifier `app/src/commonMain/kotlin/com/example/kmptemplate/navigation/AppNavigation.kt` :
  - utiliser `rememberNavigationState(startTab = AppTab.HOME, tabs = AppTab.entries)` et `Navigator` ;
  - l'`entryProvider` appelle `navigator.navigate(SettingsRoute)` et `navigator.goBack()` ;
  - la barre appelle `navigator.selectTab(tab)` ;
  - `NavDisplay(entries = state.toEntries(entryProvider), onBack = navigator::goBack)`.
  - `navConfig` passe en `internal`.
- Test : créer `app/src/commonTest/kotlin/com/example/kmptemplate/navigation/NavigatorTest.kt`.
- Test : créer `app/src/iosTest/kotlin/com/example/kmptemplate/navigation/NavigationStateUiTest.kt`.
- Modifier `app/build.gradle.kts` : `iosTest.dependencies { implementation(libs.compose.uiTest) }`, avec `compose-uiTest = { module = "org.jetbrains.compose.ui:ui-test", version.ref = "composeMultiplatform" }` au catalogue.

**Interfaces :**
- Produit :
  - `class NavigationState(val startTab: AppTab, currentTab: MutableState<AppTab>, val backStacks: Map<AppTab, NavBackStack<NavKey>>)` :
    - `var currentTab: AppTab`, délégué au `MutableState` ;
    - `val tabsInUse: List<AppTab>` vaut `[startTab]` si l'onglet courant est l'onglet de départ, sinon `[startTab, currentTab]`.
  - `@Composable fun rememberNavigationState(startTab: AppTab, tabs: List<AppTab>): NavigationState` :
    - l'onglet courant est gardé avec `rememberSaveable { mutableStateOf(startTab) }` ;
    - les piles sont créées avec `rememberNavBackStack(navConfig, tab.root)`.
  - `@Composable fun NavigationState.toEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>>`, avec les décorateurs d'état et de ViewModel. Les entrées de `tabsInUse` sont mises bout à bout.
  - `class Navigator(val state: NavigationState)`, avec :
    - `fun selectTab(tab: AppTab)` ;
    - `fun navigate(route: NavKey)`, qui ajoute la route à la pile de l'onglet courant ;
    - `fun goBack()` : à la racine d'un onglet autre que l'onglet de départ, il revient à cet onglet de départ. Sinon, il retire le dernier écran de la pile.
- Le test construit `NavigationState` directement, avec `mutableStateOf` et `NavBackStack(tab.root)`. Il n'a besoin ni de Compose ni d'un `remember`.

- [ ] **Étape 1 : écrire le test qui échoue**

`NavigatorTest`, avec une fonction privée `state()` qui crée les 4 piles et `currentTab = HOME`.

```kotlin
@Test fun navigatePushesOnCurrentTab() {
    val navigator = Navigator(state())
    navigator.navigate(SettingsRoute)
    assertEquals(listOf(HomeRoute, SettingsRoute), navigator.state.backStacks.getValue(AppTab.HOME).toList())
}
@Test fun goBackPopsWithinTab() {
    val navigator = Navigator(state()).apply { navigate(SettingsRoute); goBack() }
    assertEquals(listOf<NavKey>(HomeRoute), navigator.state.backStacks.getValue(AppTab.HOME).toList())
}
@Test fun goBackAtTabRootReturnsToStartTab() {
    val navigator = Navigator(state()).apply { selectTab(AppTab.LIVE); goBack() }
    assertEquals(AppTab.HOME, navigator.state.currentTab)
}
@Test fun otherTabKeepsStartTabEntriesBelow() {
    val state = state().apply { currentTab = AppTab.LIVE }
    assertEquals(listOf(AppTab.HOME, AppTab.LIVE), state.tabsInUse)
}
@Test fun startTabAloneIsInUse() {
    assertEquals(listOf(AppTab.HOME), state().tabsInUse)
}
@Test fun goBackAtStartRootKeepsRoot() {
    // NavDisplay laisse alors le système quitter l'app ; la pile ne doit jamais se vider.
    val navigator = Navigator(state()).apply { goBack() }
    assertEquals(listOf<NavKey>(HomeRoute), navigator.state.backStacks.getValue(AppTab.HOME).toList())
    assertEquals(AppTab.HOME, navigator.state.currentTab)
}
@Test fun navigateOnOtherTabLeavesStartTabUntouched() {
    val navigator = Navigator(state()).apply { selectTab(AppTab.LIVE); navigate(SettingsRoute) }
    assertEquals(listOf(LiveRoute, SettingsRoute), navigator.state.backStacks.getValue(AppTab.LIVE).toList())
    assertEquals(listOf<NavKey>(HomeRoute), navigator.state.backStacks.getValue(AppTab.HOME).toList())
}
@Test fun switchingTabsKeepsEachStack() {
    val navigator = Navigator(state()).apply { navigate(SettingsRoute); selectTab(AppTab.LIVE); selectTab(AppTab.HOME) }
    assertEquals(listOf(HomeRoute, SettingsRoute), navigator.state.backStacks.getValue(AppTab.HOME).toList())
}
```

`NavigationStateUiTest` (iOS, `runComposeUiTest`) : un `NavDisplay` branché sur `rememberNavigationState` et `toEntries`, où chaque racine d'onglet affiche un compteur `rememberSaveable` (bouton `"<onglet> : <n>"`).

```kotlin
@Test fun tabStateSurvivesTabSwitch() = runComposeUiTest {
    // setContent : harnais ci-dessus, avec des boutons pour changer d'onglet.
    onNodeWithText("LIVE : 0").performClick()   // Direct : compteur à 1
    onNodeWithText("Onglet LIBRARY").performClick()
    onNodeWithText("Onglet LIVE").performClick()
    onNodeWithText("LIVE : 1").assertExists()
}
```

- [ ] **Étape 2 : lancer le test et vérifier qu'il échoue**

Commande : `./gradlew :app:testAndroidHostTest :app:iosSimulatorArm64Test`
Résultat attendu : échec de compilation, car `Navigator` et `NavigationState` n'existent pas encore.

- [ ] **Étape 3 : écrire `NavigationState`, `rememberNavigationState`, `toEntries` et `Navigator`, puis brancher `AppNavigation`**

- [ ] **Étape 4 : lancer Detekt et les tests sur les deux plateformes**

Commande : `./gradlew :app:detekt :app:testAndroidHostTest :app:iosSimulatorArm64Test`
Résultat attendu : `BUILD SUCCESSFUL` ; les 8 tests de `NavigatorTest` passent sur chaque cible, et `NavigationStateUiTest` sur iOS.

- [ ] **Étape 5 : vérifier la navigation à l'écran sur Android**

- Accueil → Réglages → retour : on revient à l'Accueil.
- Direct : faire défiler, aller sur Bibliothèque, puis revenir sur Direct : la position est conservée.
- Depuis Direct, le retour système ramène à l'Accueil, et un second retour quitte l'app.

- [ ] **Étape 6 : proposer le commit au développeur**

Message proposé : `Adopt the Navigation 3 multiple back stacks recipe`.

---

### Tâche 3 : la barre d'état suit le thème de l'app (documentation Android « System bar icons »)

**Fichiers :**
- Créer `app/src/commonMain/kotlin/com/example/kmptemplate/SystemBarsStyle.kt` avec `@Composable internal expect fun SystemBarsStyle(darkTheme: Boolean)`.
- Créer `app/src/androidMain/kotlin/com/example/kmptemplate/SystemBarsStyle.android.kt`. L'`actual` :
  - récupère la fenêtre avec `LocalActivity.current?.window` et la vue avec `LocalView.current` ;
  - ne fait rien dans un aperçu, c'est-à-dire sans activité ou si `view.isInEditMode` ;
  - sinon, dans un `SideEffect`, règle `WindowCompat.getInsetsController(window, view)` avec `isAppearanceLightStatusBars = !darkTheme` et `isAppearanceLightNavigationBars = !darkTheme`.
  - `SideEffect` est l'effet que la documentation Compose prévoit pour publier un état Compose vers un objet hors de Compose.
- Créer `app/src/iosMain/kotlin/com/example/kmptemplate/SystemBarsStyle.ios.kt` : un `actual` vide, avec le commentaire « 13c : overrideUserInterfaceStyle sur la fenêtre ».
- Modifier `app/build.gradle.kts` : ajouter `androidMain.dependencies { implementation(libs.androidx.activity.compose) }`, pour `LocalActivity`. La bibliothèque est déjà au catalogue.
- Modifier `App.kt` : appeler `SystemBarsStyle(darkTheme = dark)` avant `AppTheme`.
- Ne pas toucher `enableEdgeToEdge()` dans `MainActivity` : il reste l'appel par défaut, comme le recommande la documentation.
- Créer `app/src/androidDeviceTest/AndroidManifest.xml` : le manifeste de la doc Compose Multiplatform, qui déclare `androidx.activity.ComponentActivity`.
- Modifier `app/build.gradle.kts` : ajouter `libs.androidx.compose.uiTestJunit4` et `libs.androidx.testExt.junit` à `androidDeviceTest`.
- Test : créer `app/src/androidDeviceTest/kotlin/com/example/kmptemplate/SystemBarsStyleTest.kt`.

**Interfaces :**
- Produit `@Composable internal expect fun SystemBarsStyle(darkTheme: Boolean)`. 13c complète l'`actual` iOS.

- [ ] **Étape 1 : écrire le test qui échoue**

```kotlin
@RunWith(AndroidJUnit4::class)
class SystemBarsStyleTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private fun lightIcons() = rule.activity.window.let {
        WindowCompat.getInsetsController(it, it.decorView).isAppearanceLightStatusBars
    }

    @Test fun followsAppThemeBothWays() {
        var dark by mutableStateOf(true)
        rule.setContent { SystemBarsStyle(darkTheme = dark) }
        rule.runOnIdle { assertFalse(lightIcons()) }
        dark = false
        rule.runOnIdle { assertTrue(lightIcons()) }
        dark = true
        rule.runOnIdle { assertFalse(lightIcons()) }
    }
}
```

- [ ] **Étape 2 : vérifier qu'il échoue**

Commande : `./gradlew :app:connectedAndroidDeviceTest`
Résultat attendu : échec de compilation, car `SystemBarsStyle` n'existe pas encore.

- [ ] **Étape 3 : écrire `expect` et les deux `actual`, puis l'appel dans `App`**

- [ ] **Étape 4 : lancer Detekt, les tests appareil et compiler iOS**

Commande : `./gradlew :app:detekt :app:connectedAndroidDeviceTest :app:compileKotlinIosSimulatorArm64`
Résultat attendu : `BUILD SUCCESSFUL`, `SystemBarsStyleTest` passe.

- [ ] **Étape 5 : vérifier à l'écran sur Android**

Faire une capture d'écran du haut de l'écran pour chaque cas :
- téléphone en Clair (`adb shell cmd uimode night no`) et app en Sombre : les icônes de la barre d'état sont claires ;
- téléphone en Sombre et app en Clair : les icônes sont foncées ;
- app sur Système : les icônes suivent le téléphone.

- [ ] **Étape 6 : proposer le commit au développeur**

Message proposé : `Match Android system bar icons to the app theme`.

---

### Tâche 4 : tests sur émulateur Android en CI

**Fichiers :**
- Modifier `.github/workflows/ci.yml` : nouveau job `android-device`, sur `ubuntu-latest`, `timeout-minutes: 45`, avec les mêmes étapes Java et Gradle que le job `android`, puis :
  - l'étape « Enable KVM » du README (règle udev) ;
  - `reactivecircus/android-emulator-runner@v2` avec `api-level: 35`, `arch: x86_64`, `target: google_apis`, `script: ./gradlew :androidApp:connectedDebugAndroidTest :app:connectedAndroidDeviceTest` (écart au README : `connectedCheck` ne lance pas les tests appareil d'un module KMP bibliothèque, constaté à l'exécution) ;
  - l'envoi des rapports en cas d'échec, comme les autres jobs.
- Mettre à jour le commentaire d'en-tête du workflow.

- [ ] **Étape 1 : écrire le job**

- [ ] **Étape 2 : lancer localement la même commande**

Commande : `./gradlew :androidApp:connectedDebugAndroidTest :app:connectedAndroidDeviceTest` (émulateur lancé).
Résultat attendu : `BUILD SUCCESSFUL`, avec `KoinStartupTest`, `AppStartupTest`, `NavigatorTest` et `SystemBarsStyleTest`.

- [ ] **Étape 3 : proposer le commit au développeur**

Message proposé : `Run instrumented tests on an Android emulator in CI`. Le job sera vérifié au premier push du développeur.

---

### Tâche 5 : documentation de 13b

**Fichiers :**
- Modifier `docs/development/13-base-ui.md` : ajouter une section 13b, avec :
  - le démarrage de Koin au lancement, l'équivalent du `ServiceCollection` construit dans `Program.cs` plutôt que dans une vue ;
  - les recettes officielles suivies et leurs adaptations ;
  - la barre d'état ;
  - les tests ajoutés (tableau des risques) et le job émulateur.
- Modifier `docs/development/patterns.md` :
  - section 4 Navigation : `NavigationState` et `Navigator` ;
  - section 5 Koin : `initKoin` et le point d'entrée de chaque plateforme.
- Modifier `docs/development/09-tests.md` (tests Compose UI et tests appareil) et `12-ci-cd.md` (job émulateur).
- Modifier `docs/development/04-navigation-3.md`, `05-koin.md` et `08-datastore.md` : une ligne de suivi qui renvoie à 13b.
- Modifier `README.md`, seulement si la stack ou l'état décrit change, par exemple pour `koin-android`.
- Modifier `docs/README.md` (statut : 13b fait) et `CLAUDE.md` (parcours, plus `koin-android` dans la stack).

- [ ] **Étape 1 : écrire et mettre à jour les fichiers ci-dessus**

- [ ] **Étape 2 : vérifier les liens de `docs/README.md`**

Commande : `grep -o "](development/[^)]*\|](specs/[^)]*\|](plans/[^)]*" docs/README.md | sed 's/](//' | while read f; do test -f "docs/$f" || echo "manquant: $f"; done`
Résultat attendu : aucune sortie.

- [ ] **Étape 3 : proposer le commit au développeur**

Message proposé : `Document step 13b`.
