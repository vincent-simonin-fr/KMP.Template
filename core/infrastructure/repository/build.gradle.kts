plugins {
    id("template.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.infrastructure.database)
            implementation(projects.core.infrastructure.datastore)
            implementation(projects.core.domain)
            implementation(libs.koin.core)
        }
    }
}
