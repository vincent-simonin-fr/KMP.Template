package com.example.kmptemplate

import com.example.kmptemplate.navigation.AppTab
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// La barre native iOS affiche les mêmes icônes Material que la barre Android : chaque XML de
// core/ui est recopié en SVG dans le catalogue Xcode. Ce test garde les deux copies identiques.
class TabIconsTest {
    private val drawables = File("../core/ui/src/commonMain/composeResources/drawable")
    private val assets = File("../iosApp/iosApp/Assets.xcassets")

    @Test
    fun svgMatchesAndroidVector() {
        ICONS.forEach { name ->
            val xml = File(drawables, "$name.xml").readText()
            val svg = File(assets, "$name.imageset/$name.svg").readText()
            val width = attr(xml, "android:viewportWidth")
            val height = attr(xml, "android:viewportHeight")

            assertEquals(attr(xml, "android:pathData"), attr(svg, "d"), "$name : tracé")
            assertEquals("0 0 $width $height", attr(svg, "viewBox"), "$name : viewBox")
        }
    }

    @Test
    fun imagesetsAreVectorTemplates() {
        ICONS.forEach { name ->
            val json = File(assets, "$name.imageset/Contents.json").readText()

            assertTrue(""""filename" : "$name.svg"""" in json, "$name : fichier SVG")
            assertTrue(""""preserves-vector-representation" : true""" in json, "$name : vectoriel")
            assertTrue(""""template-rendering-intent" : "template"""" in json, "$name : teinté")
        }
    }

    private fun attr(text: String, name: String) =
        Regex("""\s$name="([^"]+)"""").find(text)?.groupValues?.get(1) ?: error("$name absent")

    private companion object {
        // Même règle que AppTabView.swift (HOME -> ic_home) ; Recherche a l'icône du système (UISearchTab).
        val ICONS = (AppTab.entries - AppTab.SEARCH).flatMap {
            val name = "ic_${it.name.lowercase()}"
            listOf(name, "${name}_filled")
        }
    }
}
