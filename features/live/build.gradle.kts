plugins {
    id("template.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.infrastructure.network)
            implementation(projects.core.infrastructure.database)
            implementation(projects.core.domain)
            implementation(projects.core.ui)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock) // faux serveur HTTP
        }
    }
}
