plugins {
    id("template.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            implementation(projects.core.infrastructure.monitoring)
            // appContainer : seules les features l'appellent, et elles ont déjà Orbit (template.kmp.feature).
            implementation(libs.orbit.viewmodel)
        }
    }
}
