/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

object RenderUtils {

    /**
     * @return array of scaled width & height
     */
    fun renderScaledText(graphics: GuiGraphics, text: String, textX: Int, textY: Int, textWidth: Int, color: Int, scale: Float, dropShadow: Boolean) {
        val pose = graphics.pose()

        pose.pushPose()
        pose.scale(scale, scale, 1f)

        graphics.drawString(
            Minecraft.getInstance().font,
            Component.literal(text),
            (textX / scale).toInt(), (textY / scale).toInt(),
            color, dropShadow
        )

        pose.popPose()
    }

    fun getTextWidth(text: String): Int {
        return Minecraft.getInstance().font.width(text)
    }

}