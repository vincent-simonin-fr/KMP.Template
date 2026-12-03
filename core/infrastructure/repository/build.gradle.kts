plugins {
    id("template.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.infrastructure.network)
            implementation(projects.core.infrastructure.database)
            implementation(projects.core.infrastructure.datastore)
            implementation(projects.core.domain)
            implementation(projects.core.common)
            implementation(libs.koin.core)
        }
    }
}
