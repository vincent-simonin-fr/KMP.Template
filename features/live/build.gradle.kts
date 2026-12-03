plugins {
    id("template.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.infrastructure.network)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }
    }
}
