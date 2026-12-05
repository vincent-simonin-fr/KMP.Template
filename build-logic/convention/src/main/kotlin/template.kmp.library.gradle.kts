// Bibliothèque Kotlin Multiplatform : cibles Android + iOS, SDK, JVM, tests, Detekt.
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("dev.detekt")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    iosArm64()
    iosSimulatorArm64()

    android {
        // ":core:model" -> "com.example.kmptemplate.core.model" ; un tiret est interdit dans un nom de package
        // Java : ":features:now-playing" -> "com.example.kmptemplate.features.now_playing"
        namespace = "com.example.kmptemplate" + path.replace(':', '.').replace('-', '_')
        // Forme en bloc : seule à accepter une version mineure (doc « Android Gradle library plugin for KMP »)
        compileSdk {
            version = release(libs.findVersion("android-compileSdk").get().requiredVersion.toInt()) {
                minorApiLevel = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
            }
        }
        minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.findLibrary("kotlin-test").get())
        }
    }
}

// Analyse statique + style (ktlint) + règles Compose, lancée par `./gradlew detekt` et par `check`.
detekt {
    // Par défaut Detekt ne lit que src/main et src/test : on lui donne tous les source sets KMP.
    source.setFrom("src")
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true // detekt.yml ne contient que les écarts aux règles par défaut
}

dependencies {
    "detektPlugins"(libs.findLibrary("detekt-rules-ktlint").get())
    "detektPlugins"(libs.findLibrary("compose-rules-detekt").get())
}
