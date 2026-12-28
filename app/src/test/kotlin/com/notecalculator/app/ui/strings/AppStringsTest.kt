package com.notecalculator.app.ui.strings

import com.notecalculator.app.domain.model.Language
import java.lang.reflect.Modifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {
    private val endonymFields = setOf("languageBangla", "languageEnglish")

    @Test
    fun allStringFieldsAreNonBlankAndLocalizedAcrossBothLanguages() {
        val bn = AppStrings.forLanguage(Language.BN)
        val en = AppStrings.forLanguage(Language.EN)
        val stringFields = AppStrings::class.java.declaredFields
            .filter { !Modifier.isStatic(it.modifiers) && it.type == String::class.java }
        assertTrue(stringFields.size >= 50)
        for (field in stringFields) {
            field.isAccessible = true
            val bnValue = field.get(bn) as String
            val enValue = field.get(en) as String
            assertTrue("Blank BN field: ${field.name}", bnValue.isNotBlank())
            assertTrue("Blank EN field: ${field.name}", enValue.isNotBlank())
            if (field.name !in endonymFields) {
                assertNotEquals("Expected localized value for ${field.name}", bnValue, enValue)
            }
        }
    }

    @Test
    fun formatNotesCountHandlesSpacingAndPluralization() {
        val bn = AppStrings.forLanguage(Language.BN)
        val en = AppStrings.forLanguage(Language.EN)
        assertEquals("১টি নোট", bn.formatNotesCount("১", isSingular = true))
        assertEquals("৫টি নোট", bn.formatNotesCount("৫", isSingular = false))
        assertEquals("1 note", en.formatNotesCount("1", isSingular = true))
        assertEquals("5 notes", en.formatNotesCount("5", isSingular = false))
        assertEquals("১টি সেভ করা হিসাব", bn.formatSavedSessionsCount("১", isSingular = true))
        assertEquals("1 saved session", en.formatSavedSessionsCount("1", isSingular = true))
        assertEquals("3 saved sessions", en.formatSavedSessionsCount("3", isSingular = false))
    }
}
