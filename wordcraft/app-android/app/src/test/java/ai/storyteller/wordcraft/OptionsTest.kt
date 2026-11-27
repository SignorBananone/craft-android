package ai.storyteller.wordcraft

import org.junit.Assert.assertEquals
import org.junit.Test

class OptionsTest {
    /** Only a complete pair is imported, and a name that could leave the folder is never one. */
    @Test fun hunspellPairsNeedBothFilesAndASafeName() {
        assertEquals(listOf("it_IT"), hunspellPairs(listOf("it_IT.aff", "it_IT.DIC", "README.txt")))
        assertEquals(emptyList<String>(), hunspellPairs(listOf("it_IT.aff")))
        assertEquals(emptyList<String>(), hunspellPairs(listOf("../x.aff", "../x.dic", "a b.aff", "a b.dic")))
        assertEquals(listOf("en_GB", "it_IT"), hunspellPairs(listOf("it_IT.dic", "en_GB.aff", "it_IT.aff", "en_GB.dic")))
    }
}
