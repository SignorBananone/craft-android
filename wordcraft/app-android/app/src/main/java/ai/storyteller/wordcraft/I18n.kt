package ai.storyteller.wordcraft

import android.content.res.AssetManager
import java.util.Locale

/**
 * Interface translations from storytold/craft-i18n, the catalogs the desktop app embeds: the build
 * copies `locales/<locale>/common.tsv` and `wordcraft.tsv` to `assets/i18n/<locale>/`. As on the
 * desktop, the English text is the key and a string without a row shows in English. The language
 * is the device's, so one APK serves every language.
 */
object I18n {
    @Volatile private var rows: Map<String, String> = emptyMap()

    /** Loads the catalogs for [locale]: the first of [candidates] the APK has, else English. */
    fun load(assets: AssetManager, locale: Locale) {
        val have = assets.list("i18n").orEmpty().toSet()
        val dir = candidates(locale).firstOrNull { it in have }
        rows = dir?.let { d ->
            HashMap<String, String>().also { m ->
                // The app's rows win over the shared ones, as craft-i18n's lookup does; the Android-only rows (this repository's) last.
                for (f in listOf("common.tsv", "wordcraft.tsv", "android.tsv")) runCatching { parse(assets.open("i18n/$d/$f").bufferedReader().readText(), m) }
            }
        } ?: emptyMap()
    }

    /** craft-i18n folder names to try for [locale], most specific first: `pt-br`, `zh-hans`, `it`. */
    internal fun candidates(locale: Locale): List<String> {
        val lang = locale.language.lowercase()
        return listOfNotNull(
            locale.script.takeIf { it.isNotEmpty() }?.let { "$lang-${it.lowercase()}" },
            locale.country.takeIf { it.isNotEmpty() }?.let { "$lang-${it.lowercase()}" },
            lang.takeIf { it.isNotEmpty() },
        )
    }

    /** Reads one catalog's plain rows (empty context) into [into]; context, `@plural` and `@id` rows are skipped. */
    internal fun parse(text: String, into: MutableMap<String, String>) {
        for (line in text.lineSequence()) {
            if (line.isEmpty() || line.startsWith('#')) continue
            val c = line.split('\t')
            if (c.size < 3 || c[0].isNotEmpty() || c[2].isEmpty()) continue
            into[unescape(c[1])] = unescape(c[2])
        }
    }

    private fun unescape(s: String): String {
        if ('\\' !in s) return s
        val out = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (val n = s[i + 1]) { 'n' -> out.append('\n'); 't' -> out.append('\t'); else -> out.append(n) }
                i += 2
            } else { out.append(ch); i++ }
        }
        return out.toString()
    }

    fun tr(s: String): String = rows[s] ?: s

    /** For tests: replace the loaded rows. */
    internal fun use(map: Map<String, String>) { rows = map }
}

/** [s] in the device's language, or [s] itself when the catalogs have no row for it. */
fun tr(s: String): String = I18n.tr(s)
