plugins {
    id("template.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Coil ici : la ligne station (avec logo) sert à Direct et à Bibliothèque.
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }
    }
}

// Res public : les icônes et ressources partagées sont utilisées par app et les features.
compose.resources {
    publicResClass = true
}
