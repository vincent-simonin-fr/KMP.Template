plugins {
    id("template.kmp.compose")
}

// Res public : les icônes et ressources partagées sont utilisées par app et les features.
compose.resources {
    publicResClass = true
}
