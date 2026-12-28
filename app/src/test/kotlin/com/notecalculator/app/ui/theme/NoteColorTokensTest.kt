package com.notecalculator.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteColorTokensTest {
    @Test
    fun lightAndDarkPalettesMatchLockedArchitectureTokens() {
        assertFalse(NoteColors.Light.isDark)
        assertEquals(Color(0xFFF8FAFC), NoteColors.Light.background)
        assertEquals(Color(0xFFFFFFFF), NoteColors.Light.surface)
        assertEquals(Color(0xFFE5E7EB), NoteColors.Light.border)
        assertEquals(Color(0xFF059669), NoteColors.Light.primary)

        assertTrue(NoteColors.Dark.isDark)
        assertEquals(Color(0xFF09090B), NoteColors.Dark.background)
        assertEquals(Color(0xFF18181B), NoteColors.Dark.surface)
        assertEquals(Color(0xFF27272A), NoteColors.Dark.border)
        assertEquals(Color(0xFF10B981), NoteColors.Dark.primary)

        assertEquals(Color(0xFF0F172A), NoteColors.Light.totalCardStart)
        assertEquals(Color(0xFF064E3B), NoteColors.Light.totalCardEnd)
        assertEquals(NoteColors.Light.totalCardStart, NoteColors.Dark.totalCardStart)
        assertEquals(NoteColors.Light.totalCardEnd, NoteColors.Dark.totalCardEnd)
    }

    @Test
    fun parsesAndCachesAllNineBdtDenominationColors() {
        val parsed = NoteDenomination.entries.map { NoteColors.parseHexColorArgb(it.colorHex) }
        assertEquals(9, parsed.toSet().size)
        assertEquals(0xFF6D28D9L, NoteColors.parseHexColorArgb("  #6D28D9  "))
        assertEquals(0xFF0F766EL, NoteColors.parseHexColorArgb("0f766e"))
        assertEquals(Color(0xFF6D28D9), NoteColors.Light.notePillColor(NoteDenomination.BDT_1000))
        assertEquals(Color(0xFF9A3412), NoteColors.Dark.notePillColor(NoteDenomination.BDT_2))
    }

    @Test
    fun parseHexColorRejectsSignedMalformedAndWrongLengthInputs() {
        val invalidInputs = listOf(
            "",
            "   ",
            "#FFF",
            "#ZZZZZZ",
            "-12345",
            "+12345",
            "#-00001",
            "#+00001",
            "-00000",
            "#FF6D28D9",
            "##12345",
            "0x6D28D9"
        )
        for (invalid in invalidInputs) {
            val failed = runCatching { NoteColors.parseHexColorArgb(invalid) }.isFailure
            assertTrue("Expected failure for '$invalid'", failed)
        }
    }

    @Test
    fun typographySwitchesAllUiStylesAndKeepsTabularNumsOnAllMonoStyles() {
        val bn = NoteTypography.forLanguage(Language.BN)
        val en = NoteTypography.forLanguage(Language.EN)

        val bnUiStyles = listOf(bn.title, bn.sectionLabel, bn.body, bn.bodySmall, bn.label)
        val enUiStyles = listOf(en.title, en.sectionLabel, en.body, en.bodySmall, en.label)
        assertTrue(bnUiStyles.all { it.fontFamily == NoteFonts.HindSiliguri })
        assertTrue(enUiStyles.all { it.fontFamily == NoteFonts.PlusJakartaSans })

        val allMonoStyles = listOf(
            bn.displayTotal, bn.monoDenomination, bn.monoInput, bn.monoSubtotal, bn.monoSmall,
            en.displayTotal, en.monoDenomination, en.monoInput, en.monoSubtotal, en.monoSmall
        )
        assertTrue(allMonoStyles.all { it.fontFamily == NoteFonts.JetBrainsMono && it.fontFeatureSettings == "tnum" })
    }
}
