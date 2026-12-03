plugins {
    id("template.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            implementation(projects.core.common)
            // Exposé aux modules qui utilisent core:testing dans leurs tests
            api(libs.kotlin.test)
        }
    }
}
