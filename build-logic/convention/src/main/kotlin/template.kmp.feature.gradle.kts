// Module de feature : UI Compose, ViewModel + Orbit, route Navigation 3 (@Serializable NavKey), module Koin.
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("template.kmp.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common")) // uncaughtExceptionHandler des ViewModels
            implementation(libs.findLibrary("androidx-lifecycle-viewmodelCompose").get())
            implementation(libs.findLibrary("orbit-core").get())
            implementation(libs.findLibrary("orbit-viewmodel").get())
            implementation(libs.findLibrary("orbit-compose").get())
            implementation(libs.findLibrary("navigation3-runtime").get())
            implementation(libs.findLibrary("kotlinx-serialization-core").get())
            implementation(libs.findLibrary("koin-core").get())
            implementation(libs.findLibrary("koin-compose-viewmodel").get())
        }
        // Tests de ViewModel (orbit-test) et de Flow (Turbine), avec les fakes partagés de core/testing.
        commonTest.dependencies {
            implementation(project(":core:testing"))
            implementation(libs.findLibrary("kotlinx-coroutines-test").get())
            implementation(libs.findLibrary("orbit-test").get())
            implementation(libs.findLibrary("turbine").get())
        }
    }
}
