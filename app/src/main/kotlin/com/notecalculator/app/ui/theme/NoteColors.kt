package com.notecalculator.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.notecalculator.app.domain.model.NoteDenomination

/**
 * Color palette tokens for the Emerald & Charcoal Fintech design system.
 */
data class NoteColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val primary: Color,
    val primaryMuted: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val totalCardStart: Color,
    val totalCardEnd: Color,
    val totalCardText: Color,
    val totalCardWords: Color,
    val totalCardMuted: Color,
    val surplus: Color,
    val surplusContainer: Color,
    val shortage: Color,
    val shortageContainer: Color,
    val match: Color,
    val matchContainer: Color,
    val danger: Color,
    val scrim: Color,
    val toastBackground: Color,
    val toastContent: Color
) {
    fun notePillColor(denomination: NoteDenomination): Color = notePillColors.getValue(denomination)

    companion object {
        private const val HEX_PREFIX = "#"
        private const val HEX_RGB_LENGTH = 6
        private const val HEX_RADIX = 16
        private const val OPAQUE_ALPHA_MASK = 0xFF000000L

        private val notePillColors: Map<NoteDenomination, Color> =
            NoteDenomination.entries.associateWith { denomination ->
                Color(parseHexColorArgb(denomination.colorHex))
            }

        val Light = NoteColors(
            isDark = false,
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceSubtle = Color(0xFFF1F5F9),
            border = Color(0xFFE5E7EB),
            primary = Color(0xFF059669),
            primaryMuted = Color(0xFFECFDF5),
            onPrimary = Color(0xFFFFFFFF),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            textMuted = Color(0xFF64748B),
            totalCardStart = Color(0xFF0F172A),
            totalCardEnd = Color(0xFF064E3B),
            totalCardText = Color(0xFFFFFFFF),
            totalCardWords = Color(0xFF6EE7B7),
            totalCardMuted = Color(0xFFCBD5E1),
            surplus = Color(0xFF047857),
            surplusContainer = Color(0xFFD1FAE5),
            shortage = Color(0xFFB91C1C),
            shortageContainer = Color(0xFFFEE2E2),
            match = Color(0xFF065F46),
            matchContainer = Color(0xFFA7F3D0),
            danger = Color(0xFFDC2626),
            scrim = Color(0x800F172A),
            toastBackground = Color(0xFF0F172A),
            toastContent = Color(0xFFFFFFFF)
        )

        val Dark = NoteColors(
            isDark = true,
            background = Color(0xFF09090B),
            surface = Color(0xFF18181B),
            surfaceSubtle = Color(0xFF27272A),
            border = Color(0xFF27272A),
            primary = Color(0xFF10B981),
            primaryMuted = Color(0xFF064E3B),
            onPrimary = Color(0xFF052E16),
            textPrimary = Color(0xFFFAFAFA),
            textSecondary = Color(0xFFA1A1AA),
            textMuted = Color(0xFF9CA3AF),
            totalCardStart = Color(0xFF0F172A),
            totalCardEnd = Color(0xFF064E3B),
            totalCardText = Color(0xFFFFFFFF),
            totalCardWords = Color(0xFF6EE7B7),
            totalCardMuted = Color(0xFFCBD5E1),
            surplus = Color(0xFF34D399),
            surplusContainer = Color(0xFF064E3B),
            shortage = Color(0xFFF87171),
            shortageContainer = Color(0xFF450A0A),
            match = Color(0xFF6EE7B7),
            matchContainer = Color(0xFF065F46),
            danger = Color(0xFFEF4444),
            scrim = Color(0xB3000000),
            toastBackground = Color(0xFF27272A),
            toastContent = Color(0xFFFAFAFA)
        )

        /**
         * Pure Kotlin parser converting `#RRGGBB` hex strings into opaque ARGB `Long` values.
         * Explicitly rejects signs (`+`/`-`) and non-ASCII hex characters.
         */
        fun parseHexColorArgb(hex: String): Long {
            val cleaned = hex.trim().removePrefix(HEX_PREFIX)
            require(cleaned.length == HEX_RGB_LENGTH && cleaned.all(::isAsciiHexDigit)) {
                "Expected 6-digit hex color, got '$hex'"
            }
            return OPAQUE_ALPHA_MASK or cleaned.toLong(HEX_RADIX)
        }

        private fun isAsciiHexDigit(ch: Char): Boolean = ch in '0'..'9' || ch in 'a'..'f' || ch in 'A'..'F'
    }
}
