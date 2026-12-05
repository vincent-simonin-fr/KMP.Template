package com.example.kmptemplate.core.infrastructure.database

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlinx.coroutines.runBlocking
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.posix.getenv

// Un changement de schéma sans migration compile, puis fait planter chaque installation existante au lancement
// (et ses favoris sont dans cette base). Ce test part de la version 1 et migre jusqu'à la dernière version
// exportée dans schemas/ (Room écrit N.json à chaque nouvelle version) : une migration oubliée le fait échouer.
// iOS seulement : sur Android, MigrationTestHelper demande un appareil (Instrumentation).
@OptIn(ExperimentalForeignApi::class)
class AppDatabaseMigrationTest {
    private val schemaDir = getenv("ROOM_SCHEMA_DIR")?.toKString()
        ?: error("ROOM_SCHEMA_DIR absent : voir core/infrastructure/database/build.gradle.kts")
    private val file = NSTemporaryDirectory() + "migration-test.db"

    private fun latestVersion(): Int = NSFileManager.defaultManager
        .contentsOfDirectoryAtPath("$schemaDir/${AppDatabase::class.qualifiedName}", null)!!
        .maxOf { (it as String).removeSuffix(".json").toInt() }

    @Test
    fun firstVersionMigratesToLatestAndKeepsStations() = runBlocking {
        NSFileManager.defaultManager.removeItemAtPath(file, null) // reste d'un essai précédent
        val helper = MigrationTestHelper(
            schemaDirectoryPath = schemaDir,
            fileName = file,
            driver = BundledSQLiteDriver(),
            databaseClass = AppDatabase::class,
            databaseFactory = { AppDatabaseConstructor.initialize() }
        )
        // Version 1 : écrite en SQL, les DAO ne connaissent que le dernier schéma.
        helper.createDatabase(1).apply {
            execSQL(
                "INSERT INTO stations (id, name, tags, logoUrl, position) VALUES ('1', 'FIP', '', NULL, 0)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(latestVersion())
        val count = migrated.prepare("SELECT COUNT(*) FROM stations").use {
            it.step()
            it.getLong(0)
        }
        migrated.close()
        helper.finished()

        assertEquals(1, count)
    }
}
