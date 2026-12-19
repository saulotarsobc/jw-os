package org.jwos.preview

import java.io.File
import jwos.DailyTextService
import org.junit.Assert.*
import org.junit.Test

class LanguageCatalogTest {
    private val catalog = LanguageCatalog(File("src/main/res/raw/idiomas.tsv").inputStream())

    @Test fun catalogoTemCodigosValidosEUnicos() {
        val languages = catalog.search("", "LSB")
        assertEquals("LSB", languages.first().code)
        assertEquals(languages.size, languages.distinctBy { it.code }.size)
        assertTrue(languages.all { it.name.isNotBlank() && DailyTextService(it.code).idioma == it.code })
    }

    @Test fun aceitaNomeSemAcentosEVariantes() {
        assertEquals(listOf("T", "TPO"), catalog.search("  PORTUGUES ", "LSB").map { it.code })
        assertEquals("T", catalog.search("português brasil", "TPO").single().code)
        assertEquals("LSB", catalog.search("libras", "T").single().code)
        assertEquals("E", catalog.search("ingles", "T").first().code)
    }

    @Test fun priorizaCodigoExatoEFiltraOSelecionado() {
        assertEquals("T", catalog.search("t", "LSB").first().code)
        assertEquals("LSB", catalog.search("lsb", "T").first().code)
        assertTrue(catalog.search("xyzxyz", "T").isEmpty())
    }
}
