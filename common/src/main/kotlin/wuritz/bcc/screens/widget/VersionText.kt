/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.screens.widget

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import wuritz.bcc.utils.Constants
import java.awt.Color
import kotlin.math.exp

class VersionText(val vtX: Int, val vtY: Int) {

    val text = "Better Creeper Consent - " + Constants.VERSION
    val font = Minecraft.getInstance().font

    var doRender = false
    var alpha = 0f

    fun render(graphics: GuiGraphicsExtractor, dt: Float) {
        alpha = if (doRender) ease(alpha, 255f, 15f, dt)
                    else ease(alpha, 0f, 15f, dt)

        graphics.text(
            font,
            text,
            vtX, vtY,
            Color(255, 255, 255, alpha.toInt()).rgb
        )
    }

    fun canRender(mouseX: Int, mouseY: Int) {
        doRender = (mouseX >= vtX && mouseX <= font.width(text)
            && mouseY >= vtY && mouseY <= font.lineHeight)
    }

    private fun ease(current: Float, target: Float, speed: Float, dt: Float): Float =
        current + (target - current) * (1f - exp(-dt * speed))

}