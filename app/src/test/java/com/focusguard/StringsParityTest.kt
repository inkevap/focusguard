package com.focusguard

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.w3c.dom.Element

/** Los `strings*.xml` de los cuatro idiomas tienen las mismas claves y los mismos marcadores (`%1$s`, `%2$d`). */
class StringsParityTest {

    private val marker = Regex("""%(\d+\$)?[sd]""")

    /** «tipo/clave» → marcadores; en un plural, cada cantidad cuenta por separado, y en una lista, cada posición. */
    private fun read(folder: String, includeFixed: Boolean = false): Map<String, List<String>> {
        val files = File("src/main/res/$folder").listFiles { file -> file.name.startsWith("strings") && file.extension == "xml" }!!
        val roots = files.sorted().map { DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it).documentElement }
        fun Element.markers() = marker.findAll(textContent).map { it.value }.sorted().toList()
        return roots.flatMap { root -> (0 until root.childNodes.length).map { root.childNodes.item(it) } }.filterIsInstance<Element>()
            .filter { includeFixed || it.getAttribute("translatable") != "false" }
            .flatMap { element ->
                val key = "${element.tagName}/${element.getAttribute("name")}"
                if (element.tagName == "string-array") {
                    // Cada elemento cuenta: las listas van por posición y tienen que medir lo mismo en los cuatro idiomas.
                    val items = element.getElementsByTagName("item")
                    return@flatMap (0 until items.length).map { "$key/$it" to (items.item(it) as Element).markers() }
                }
                if (element.tagName != "plurals") return@flatMap listOf(key to element.markers())
                val items = element.getElementsByTagName("item")
                (0 until items.length).map { items.item(it) as Element }.map { "$key/${it.getAttribute("quantity")}" to it.markers() }
            }.toMap()
    }

    @Test
    fun lasTraduccionesTienenLasMismasClavesYMarcadores() {
        val base = read("values")
        for (folder in listOf("values-es", "values-pt", "values-fr")) {
            // Las que no se traducen tampoco pueden estar en las traducciones.
            val translated = read(folder, includeFixed = true)
            assertEquals(base.keys, translated.keys, folder)
            base.forEach { (key, markers) -> assertEquals(markers, translated.getValue(key), "$folder · $key") }
        }
    }

    /** Cada archivo tiene su gemelo en cada traducción, con las mismas claves: así un texto no acaba en otra área. */
    @Test
    fun cadaArchivoTieneSuGemeloEnCadaIdioma() {
        fun keys(file: File, includeFixed: Boolean): Set<String> {
            val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
            return (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>()
                .filter { includeFixed || it.getAttribute("translatable") != "false" }
                .map { "${it.tagName}/${it.getAttribute("name")}" }.toSet()
        }
        fun files(folder: String) = File("src/main/res/$folder").listFiles { file -> file.name.startsWith("strings") && file.extension == "xml" }!!
        val base = files("values").associateBy { it.name }
        for (folder in listOf("values-es", "values-pt", "values-fr")) {
            val translated = files(folder).associateBy { it.name }
            // Un archivo que solo tenga textos fijos no necesita gemelo.
            val expected = base.filterValues { keys(it, includeFixed = false).isNotEmpty() }
            assertEquals(expected.keys, translated.keys, folder)
            expected.forEach { (name, file) -> assertEquals(keys(file, false), keys(translated.getValue(name), true), "$folder/$name") }
        }
    }

    /** La frase larga es el freno: tiene que seguir siéndolo en todos los idiomas. */
    @Test
    fun lasFrasesDeAprobacionSonLargasYDistintasEnCadaIdioma() {
        for (folder in listOf("values", "values-es", "values-pt", "values-fr")) {
            val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$folder/strings.xml")).documentElement
            val arrays = root.getElementsByTagName("string-array")
            val array = (0 until arrays.length).map { arrays.item(it) as Element }.single { it.getAttribute("name") == "approval_phrases" }
            val items = array.getElementsByTagName("item")
            val phrases = (0 until items.length).map { items.item(it).textContent }
            assertTrue(phrases.all { it.length >= 150 }, folder)
            assertEquals(phrases.size, phrases.toSet().size, folder)
        }
    }
}
