/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.screens.widget

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import wuritz.bcc.screens.Theme
import kotlin.math.exp

class Glow(val button: Button, val rgb: Int) {

    var alpha = Theme.GLOW_IDLE

    fun render(graphics: GuiGraphicsExtractor, dt: Float) {
        val target = if (button.isHovered || button.isFocused) Theme.GLOW_HOVER else Theme.GLOW_IDLE
        alpha += (target - alpha) * (1f - exp(-dt * 14f))

        val padding = Theme.GLOW_PAD
        graphics.fill(
            button.x - padding, button.y - padding,
            button.x + button.width + padding, button.y + button.height + padding,
            Theme.withAlpha(rgb, alpha)
        )
    }

}