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
        iosTest.dependencies {
            implementation(libs.androidx.room3.testing) // MigrationTestHelper
        }
    }
}

// Dossier des schémas pour AppDatabaseMigrationTest : le simulateur transmet au test les variables SIMCTL_CHILD_*.
tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach {
    environment("SIMCTL_CHILD_ROOM_SCHEMA_DIR", "$projectDir/schemas")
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
