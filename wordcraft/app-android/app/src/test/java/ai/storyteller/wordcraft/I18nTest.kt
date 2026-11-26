package ai.storyteller.wordcraft

import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class I18nTest {
    @After fun reset() = I18n.use(emptyMap())

    @Test fun parsesPlainRowsAndSkipsCommentsContextsAndEmptyTranslations() {
        val m = HashMap<String, String>()
        I18n.parse(
            "# header\n\n\tBold\tGrassetto\n" +
                "preview\tOpen\tApri anteprima\n" +
                "@plural\t{n} page|{n} pages\t{n} pagina|{n} pagine\n" +
                "\tTwo\\nlines\tDue\\nrighe\n" +
                "\tUntranslated\t\n",
            m,
        )
        assertEquals(mapOf("Bold" to "Grassetto", "Two\nlines" to "Due\nrighe"), m)
    }

    @Test fun laterCatalogRowsWin() {
        val m = HashMap<String, String>()
        I18n.parse("\tSave\tSalva\n\tView\tVisualizza\n", m)
        I18n.parse("\tView\tVista\n", m)
        assertEquals("Vista", m["View"])
        assertEquals("Salva", m["Save"])
    }

    @Test fun candidatesGoFromMostSpecificToLanguage() {
        assertEquals(listOf("it-it", "it"), I18n.candidates(Locale.ITALY))
        assertEquals(listOf("pt-br", "pt"), I18n.candidates(Locale.forLanguageTag("pt-BR")))
        assertEquals(listOf("zh-hans", "zh-cn", "zh"), I18n.candidates(Locale.forLanguageTag("zh-Hans-CN")))
    }

    @Test fun missingRowsShowInEnglish() {
        I18n.use(mapOf("Bold" to "Grassetto"))
        assertEquals("Grassetto", tr("Bold"))
        assertEquals("Italic", tr("Italic"))
    }
}
