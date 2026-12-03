plugins {
    id("template.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.infrastructure.network)
            implementation(projects.core.infrastructure.database)
            implementation(projects.core.domain)
            implementation(projects.core.ui.designsystem)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }
    }
}
