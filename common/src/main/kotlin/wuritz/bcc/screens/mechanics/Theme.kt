/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.screens.mechanics

/**
 * Designed to have multiple themes
 */
object Theme {

    // Consent screen

    const val BACKDROP = 0xAA050A05.toInt()
    const val SEPARATOR = 0xFF646464.toInt()

    const val ALLOW = 0x57FF5C
    const val DENY = 0xFF6E6E
    const val GAMBLE = 0xF4FF6E

    const val GLOW_IDLE = 0.35f
    const val GLOW_HOVER = 0.90f
    const val GLOW_PAD = 2

    // Gamble screen

    const val PANEL_OUTER = 0x64282828          // old Color(40, 40, 40, 100)
    const val PANEL_INNER = 0x64666666          // old Color(102, 102, 102, 100)
    const val WHITE = 0xFFFFFF
    const val GOOD = 0x00FF00
    const val BAD = 0xFF0000

    const val PANEL_BG = 0xE0101410.toInt()
    const val TRACK = 0x40FFFFFF

    fun withAlpha(rgb: Int, alpha: Float): Int =
        ((alpha.coerceIn(0f, 1f) * 255f).toInt() shl 24) or (rgb and 0xFFFFFF)

    fun columnX(screenWidth: Int): Int = screenWidth / 2 + screenWidth / 16

    fun gray(v: Int): Int = 0xFF000000.toInt() or (v shl 16) or (v shl 8) or v

    // tomfoolery
    fun lerpRgb(a: Int, b: Int, t: Float): Int {
        fun ch(shift: Int): Int {
            val from = (a shr shift) and 0xFF
            val to = (b shr shift) and 0xFF
            return (from + (to - from) * t.coerceIn(0f, 1f)).toInt()
        }
        return 0xFF000000.toInt() or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }

}