// Bibliothèque Kotlin Multiplatform : cibles Android + iOS, SDK, JVM, tests, Detekt.
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("template.detekt")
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
