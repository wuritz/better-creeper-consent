/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.screens.widget

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import wuritz.bcc.screens.mechanics.Animation
import wuritz.bcc.utils.Constants
import java.awt.Color

class VersionText(val vtX: Int, val vtY: Int) {

    val text = "Better Creeper Consent - " + Constants.VERSION
    val font = Minecraft.getInstance().font

    var doRender = false
    var alpha = 0f

    /**
     * Main render
     */
    fun render(graphics: GuiGraphics, dt: Float) {
        alpha = if (doRender) Animation.ease(alpha, 255f, 15f, dt)
                    else Animation.ease(alpha, 0f, 15f, dt)

        graphics.drawString(
            font,
            text,
            vtX, vtY,
            Color(255, 255, 255, alpha.toInt()).rgb
        )
    }

    /**
     * Update every tick - is mouse hovered over?
     */
    fun canRender(mouseX: Int, mouseY: Int) {
        doRender = (mouseX >= vtX && mouseX <= font.width(text)
            && mouseY >= vtY && mouseY <= font.lineHeight)
    }

}