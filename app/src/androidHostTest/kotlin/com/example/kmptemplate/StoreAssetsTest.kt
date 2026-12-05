package com.example.kmptemplate

import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Icônes et fiches des stores, produites par branding/generate.sh et branding/screenshots.sh :
// tailles, transparence et longueurs exigées (Play Console « Add preview assets », App Store
// Connect « Screenshot specifications », Xcode « Configuring your app icon »).
class StoreAssetsTest {
    private val root = File("..")
    private val res = File(root, "androidApp/src/main/res")
    private val play = File(root, "fastlane/metadata/android/fr-FR/images")

    @Test
    fun iosAppIconsExistAtFullSize() {
        val dir = File(root, "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset")
        val files = Regex(""""filename"\s*:\s*"([^"]+)"""")
            .findAll(File(dir, "Contents.json").readText())
            .map { File(dir, it.groupValues[1]) }
            .toList()

        assertEquals(IOS_VARIANTS, files.size, "Variantes attendues : claire, sombre, teintée")
        files.forEach { assertSize(it, IOS_ICON) }
        assertOpaque(files.first()) // refusée par l'App Store si transparente
    }

    @Test
    fun androidIconsMatchDensities() {
        LEGACY_ICONS.forEach { (density, size) ->
            assertSize(File(res, "mipmap-$density/ic_launcher.png"), size)
            assertSize(File(res, "mipmap-$density/ic_launcher_round.png"), size)
        }
        assertSize(File(res, "drawable-nodpi/ic_launcher_foreground.png"), ADAPTIVE_LAYER)
    }

    @Test
    fun playListingImagesFitRequirements() {
        assertSize(File(play, "icon.png"), PLAY_ICON)
        assertSize(File(play, "featureGraphic.png"), FEATURE_GRAPHIC)
        assertOpaque(File(play, "featureGraphic.png"))
        val shots = screenshots(File(play, "phoneScreenshots"))
        if (shots.isEmpty()) return // ignorées par Git : vérifiées après screenshots.sh
        assertTrue(shots.size in PLAY_SHOTS, "2 à 8 captures de téléphone : ${shots.size}")
        shots.forEach { shot ->
            assertOpaque(shot)
            val image = ImageIO.read(shot)
            assertTrue(image.height <= image.width * MAX_RATIO, "$shot : trop allongée")
        }
    }

    @Test
    fun appStoreScreenshotsFitRequiredIphoneSet() {
        val shots = screenshots(File(root, "fastlane/screenshots/fr-FR"))
        if (shots.isEmpty()) return // ignorées par Git : vérifiées après screenshots.sh
        assertTrue(shots.size in APP_STORE_SHOTS, "1 à 10 captures : ${shots.size}")
        shots.forEach { shot ->
            assertOpaque(shot)
            val image = ImageIO.read(shot)
            val size = image.width to image.height
            assertTrue(size in IPHONE_MEDIUM, "$shot : $size")
        }
    }

    @Test
    fun listingTextsFitStoreLimits() {
        TEXT_LIMITS.forEach { (path, limit) ->
            val text = File(root, path).readText().trim()
            assertTrue(text.isNotEmpty(), "$path vide")
            assertTrue(text.length <= limit, "$path : ${text.length} > $limit caractères")
        }
    }

    private fun screenshots(dir: File) = dir.listFiles { file -> file.extension == "png" }.orEmpty()

    private fun assertSize(file: File, size: Pair<Int, Int>) {
        val image = ImageIO.read(file) ?: error("Image illisible ou absente : $file")
        assertEquals(size, image.width to image.height, file.path)
    }

    private fun assertSize(file: File, side: Int) = assertSize(file, side to side)

    private fun assertOpaque(file: File) =
        assertFalse(ImageIO.read(file).colorModel.hasAlpha(), "$file : canal alpha interdit")

    private companion object {
        const val IOS_VARIANTS = 3
        const val IOS_ICON = 1024
        const val PLAY_ICON = 512
        const val ADAPTIVE_LAYER = 432 // 108 dp en xxxhdpi
        const val MAX_RATIO = 2.3 // côté long ≤ 2,3 × côté court
        val FEATURE_GRAPHIC = 1024 to 500
        val PLAY_SHOTS = 2..8
        val APP_STORE_SHOTS = 1..10
        val LEGACY_ICONS = mapOf(
            "mdpi" to 48,
            "hdpi" to 72,
            "xhdpi" to 96,
            "xxhdpi" to 144,
            "xxxhdpi" to 192
        )

        // « iPhone with Dynamic Island (medium display) », le seul jeu iPhone obligatoire.
        val IPHONE_MEDIUM = setOf(1179 to 2556, 1206 to 2622)

        val TEXT_LIMITS = mapOf(
            "fastlane/metadata/android/fr-FR/title.txt" to 30,
            "fastlane/metadata/android/fr-FR/short_description.txt" to 80,
            "fastlane/metadata/android/fr-FR/full_description.txt" to 4000,
            "fastlane/metadata/fr-FR/name.txt" to 30,
            "fastlane/metadata/fr-FR/subtitle.txt" to 30,
            "fastlane/metadata/fr-FR/keywords.txt" to 100,
            "fastlane/metadata/fr-FR/description.txt" to 4000
        )
    }
}
