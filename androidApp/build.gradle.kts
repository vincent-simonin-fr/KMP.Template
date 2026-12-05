import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sentryAndroid)
    id("template.detekt")
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
// Chaque build Android active les hooks git du dépôt (voir installGitHooks dans le build.gradle.kts racine).
tasks.named("preBuild") { dependsOn(":installGitHooks") }

// Version de l'app : une seule source pour Android et iOS, le fichier de configuration Xcode (CLÉ=valeur).
// Sinon une montée de version faite d'un seul côté donnerait deux noms de release dans Sentry.
// fileContents : Gradle sait que le build dépend de ce fichier (configuration cache).
val appVersion: Map<String, String> = providers
    .fileContents(rootProject.layout.projectDirectory.file("iosApp/Configuration/Config.xcconfig"))
    .asText.get().lines()
    .filter { "=" in it }
    .associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }

// Signature de release : keystore.properties (local, ignoré par Git) ou variables d'environnement (CI).
// Sans l'un ni l'autre, le build release est produit sans signature au lieu d'échouer.
val keystoreProperties = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

fun signingValue(key: String, env: String): String? =
    keystoreProperties.getProperty(key) ?: providers.environmentVariable(env).orNull

val releaseStoreFile = signingValue("storeFile", "ANDROID_KEYSTORE_FILE")

// Sentry : envoie le mapping R8 à chaque build release pour relire les piles d'appels.
// Jeton, organisation et projet : sentry.properties (auth.token, defaults.org, defaults.project ; local,
// ignoré par Git, doc Sentry « Gradle ») ou SENTRY_AUTH_TOKEN, SENTRY_ORG, SENTRY_PROJECT (CI) ;
// sans jeton, le mapping n'est pas envoyé et le build passe.
val hasSentryToken = rootProject.file("sentry.properties").exists() ||
    providers.environmentVariable("SENTRY_AUTH_TOKEN").isPresent

sentry {
    includeProguardMapping = true
    autoUploadProguardMapping = hasSentryToken
    includeSourceContext = false
    autoInstallation { enabled = false } // le SDK vient déjà du plugin Sentry KMP
    tracingInstrumentation { enabled = false }
}

dependencies {
    implementation(projects.app)

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    // Tests instrumentés (émulateur) : démarrage réel de l'app
    androidTestImplementation(projects.core.domain)
    androidTestImplementation(libs.androidx.compose.uiTestJunit4)
    // Espresso 3.5.0 (tiré par ui-test-junit4) appelle InputManager.getInstance, absent des API Android récentes
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.androidx.testRunner)
}

android {
    namespace = "com.example.kmptemplate"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.example.kmptemplate"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersion.getValue("CURRENT_PROJECT_VERSION").toInt()
        versionName = appVersion.getValue("MARKETING_VERSION")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                val home = System.getProperty("user.home")
                storeFile = file(releaseStoreFile.replaceFirst(Regex("^~"), home))
                storePassword = signingValue("storePassword", "ANDROID_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "ANDROID_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "ANDROID_KEY_PASSWORD")
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            // R8 : réduit et renomme le code, retire les ressources inutilisées ; le mapping
            // (build/outputs/mapping/release/mapping.txt) permet de relire les piles d'appels.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}