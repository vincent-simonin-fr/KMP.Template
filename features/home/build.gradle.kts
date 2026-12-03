plugins {
    id("template.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.ui.designsystem)
        }
    }
}
