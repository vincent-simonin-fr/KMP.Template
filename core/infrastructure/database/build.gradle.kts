plugins {
    id("template.kmp.library")
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidxRoom3)
}

kotlin {
    // AppDatabaseConstructor est un expect object (classes expect/actual encore en Beta).
    compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.domain)
            api(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.koin.core)
        }
    }
}

// Le compilateur Room (KSP) génère le code de la base pour chaque cible.
dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspIosArm64", libs.androidx.room3.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
}

// Schéma exporté en JSON à chaque version de la base : à commiter (sert aux migrations).
room3 {
    schemaDirectory("$projectDir/schemas")
}
