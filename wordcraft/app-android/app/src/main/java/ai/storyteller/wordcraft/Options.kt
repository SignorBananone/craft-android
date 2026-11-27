package ai.storyteller.wordcraft

import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.util.Locale

/** A language new documents can be written in: its tag and its own name. */
internal data class DocLanguage(val tag: String, val name: String)

/** What Options › Language offers besides the device's language, each in its own name. */
internal val DOC_LANGUAGES = listOf(
    DocLanguage("it-IT", "Italiano"), DocLanguage("en-US", "English (US)"), DocLanguage("en-GB", "English (UK)"),
    DocLanguage("fr-FR", "Français"), DocLanguage("de-DE", "Deutsch"), DocLanguage("es-ES", "Español"),
    DocLanguage("pt-PT", "Português"), DocLanguage("pl-PL", "Polski"),
)

/**
 * The proofing settings of Options, kept in the app's preferences and sent to the engine at start
 * and on each change. [language] null: new documents follow the device's language.
 * [alsoEnglish]: a word English spells correctly is accepted in text of any language.
 */
internal data class Proofing(
    val checkSpelling: Boolean = true,
    val markGrammar: Boolean = true,
    val ignoreUppercase: Boolean = true,
    val ignoreNumbers: Boolean = true,
    val ignoreInternet: Boolean = true,
    val language: String? = null,
    val alsoEnglish: Boolean = false,
) {
    fun save(e: SharedPreferences.Editor): SharedPreferences.Editor = e
        .putBoolean("checkSpelling", checkSpelling).putBoolean("markGrammar", markGrammar)
        .putBoolean("ignoreUppercase", ignoreUppercase).putBoolean("ignoreNumbers", ignoreNumbers)
        .putBoolean("ignoreInternet", ignoreInternet).putString("language", language).putBoolean("alsoEnglish", alsoEnglish)

    companion object {
        /** The saved settings; until changed, English is also accepted on a device not in English. */
        fun load(p: SharedPreferences, device: Locale): Proofing = Proofing(
            checkSpelling = p.getBoolean("checkSpelling", true), markGrammar = p.getBoolean("markGrammar", true),
            ignoreUppercase = p.getBoolean("ignoreUppercase", true), ignoreNumbers = p.getBoolean("ignoreNumbers", true),
            ignoreInternet = p.getBoolean("ignoreInternet", true), language = p.getString("language", null),
            alsoEnglish = p.getBoolean("alsoEnglish", device.language != "en"),
        )
    }
}

/** A Hunspell file name the app keeps: letters, digits, `_` and `-`, then `.aff` or `.dic`. */
private val HUNSPELL_NAME = Regex("^[A-Za-z0-9_-]{1,64}\\.(aff|dic)$", RegexOption.IGNORE_CASE)

/** The base names of the complete Hunspell dictionaries among [names] (an `.aff` and a `.dic` of one base), sorted. */
internal fun hunspellPairs(names: Collection<String>): List<String> =
    names.filter { HUNSPELL_NAME.matches(it) }
        .groupBy({ it.substringBeforeLast('.') }, { it.substringAfterLast('.').lowercase() })
        .filterValues { "aff" in it && "dic" in it }.keys.sorted()

/** The dictionaries imported into [dir]. */
internal fun importedDictionaries(dir: File): List<String> = hunspellPairs(dir.list()?.toList().orEmpty())

/** Options: proofing, the language of new documents and the imported dictionaries, sized for touch. */
@Composable
internal fun OptionsScreen(
    proofing: Proofing,
    deviceLanguage: String,
    dictionaries: List<String>,
    onChange: (Proofing) -> Unit,
    onApplyToDocument: () -> Unit,
    onImport: () -> Unit,
    onRemove: (String) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedAction("‹ " + tr("Back"), onClose)
            Spacer(Modifier.width(16.dp))
            Text(tr("Options"), fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        }
        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp)) {
            Section("Proofing")
            SwitchRow("Check spelling as you type", proofing.checkSpelling) { onChange(proofing.copy(checkSpelling = it)) }
            SwitchRow("Mark grammar errors as you type", proofing.markGrammar) { onChange(proofing.copy(markGrammar = it)) }
            SwitchRow("Ignore words in capitals", proofing.ignoreUppercase) { onChange(proofing.copy(ignoreUppercase = it)) }
            SwitchRow("Ignore words with numbers", proofing.ignoreNumbers) { onChange(proofing.copy(ignoreNumbers = it)) }
            SwitchRow("Ignore web and file addresses", proofing.ignoreInternet) { onChange(proofing.copy(ignoreInternet = it)) }
            SwitchRow("Also accept English words", proofing.alsoEnglish) { onChange(proofing.copy(alsoEnglish = it)) }

            Section("Language for new documents")
            RadioRow("${tr("Device language")} ($deviceLanguage)", proofing.language == null) { onChange(proofing.copy(language = null)) }
            DOC_LANGUAGES.forEach { l -> RadioRow(l.name, proofing.language == l.tag) { onChange(proofing.copy(language = l.tag)) } }
            Spacer(Modifier.height(8.dp))
            OutlinedAction(tr("Use this language for the open document"), onApplyToDocument)

            Section("Dictionaries")
            Hint(tr("English is built in. For another language, import a Hunspell dictionary: pick its .aff and .dic files together (press and hold the first one, then tap the second). The files must be named after the language, as it_IT.aff and it_IT.dic."))
            if (dictionaries.isEmpty()) Hint(tr("No dictionaries imported."))
            dictionaries.forEach { d ->
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(d, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    OutlinedAction(tr("Remove")) { onRemove(d) }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedAction(tr("Import dictionary…"), onImport)
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(tr(title), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 24.dp, bottom = 4.dp).semantics { heading() })
}

@Composable
private fun Hint(text: String) = Text(text, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp))

/** A whole-row switch; on e-ink the track is black when on, white with a black border when off. */
@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    val paper = MaterialTheme.colorScheme.surface
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(tr(label), fontSize = 18.sp, modifier = Modifier.weight(1f).padding(end = 16.dp))
        Switch(
            checked = checked, onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = paper, checkedTrackColor = ink, checkedBorderColor = ink,
                uncheckedThumbColor = ink, uncheckedTrackColor = paper, uncheckedBorderColor = ink,
            ),
        )
    }
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = ink, unselectedColor = ink))
        Text(label, fontSize = 18.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

/** A button drawn as a black outline: Material's tinted buttons barely show on e-ink. */
@Composable
internal fun OutlinedAction(label: String, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 56.dp).border(BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface), MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, fontSize = 18.sp) }
}
