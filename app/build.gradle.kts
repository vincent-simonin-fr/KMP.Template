import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

// Module d'assemblage (composition root) : App(), navigation (pile, route → écran), Koin ; exporté vers iOS sous forme du framework "ComposeApp".
// Cibles, SDK et dépendances Compose : voir build-logic (template.kmp.compose).
plugins {
    id("template.kmp.compose")
}

kotlin {
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            // initializeSentry() appelé depuis Swift (iOSApp.swift)
            export(projects.core.infrastructure.monitoring)
        }
    }
    android {
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            // api : visible depuis androidApp (Application) et exporté dans le framework iOS
            api(projects.core.infrastructure.monitoring)
            implementation(projects.core.domain)
            implementation(projects.core.infrastructure.network)
            implementation(projects.core.infrastructure.database)
            implementation(projects.core.infrastructure.datastore)
            implementation(projects.core.infrastructure.repository)
            implementation(projects.core.ui)
            implementation(projects.features.home)
            implementation(projects.features.music)
            implementation(projects.features.live)
            implementation(projects.features.search)
            implementation(projects.features.library)
            implementation(projects.features.settings)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation3.ui)
            implementation(libs.androidx.lifecycle.viewmodelNavigation3)
            implementation(libs.kotlinx.serialization.core)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.compottie) // splash Lottie
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose) // LocalActivity (PlatformAppearance)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        // Tests Compose UI : iOS seulement (commonTest tourne aussi en test local Android, non pris en charge)
        iosTest.dependencies {
            implementation(libs.compose.uiTest)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.koin.test) // verify() utilise la réflexion : JVM seulement
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
            implementation(libs.androidx.testExt.junit)
            implementation(libs.androidx.compose.uiTestJunit4)
            // Espresso 3.5.0 (tiré par ui-test-junit4) appelle InputManager.getInstance, absent des API Android récentes
            implementation(libs.androidx.espresso.core)
        }
    }
}

// LaunchScreenColorTest, TabIconsTest et StoreAssetsTest lisent des fichiers hors du module (projet
// Xcode, icônes de core/ui, ressources Android, fiches des stores) : les déclarer en entrées (doc
// Gradle « Incremental build », API runtime), sinon le test reste « à jour » quand ils changent.
tasks.withType<Test>().matching { it.name == "testAndroidHostTest" }.configureEach {
    inputs.files(
        rootProject.file("iosApp/iosApp/Info.plist"),
        rootProject.file("iosApp/iosApp/Assets.xcassets"),
        rootProject.file("core/ui/src/commonMain/composeResources/drawable"),
        rootProject.file("androidApp/src/main/res"),
        rootProject.file("fastlane"),
        rootProject.file("branding/logo.svg")
    ).withPropertyName("outsideModuleFiles").withPathSensitivity(PathSensitivity.RELATIVE)
}
