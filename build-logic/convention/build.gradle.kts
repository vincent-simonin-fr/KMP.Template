plugins {
    `kotlin-dsl`
}

dependencies {
    // compileOnly : les plugins sont chargés par le build principal (build.gradle.kts racine)
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.composeCompiler.gradlePlugin)
    compileOnly(libs.kotlinSerialization.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
}
