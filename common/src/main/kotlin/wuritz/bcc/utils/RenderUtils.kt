/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.utils

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object RenderUtils {

    /**
     * @return array of scaled width & height
     */
    fun renderScaledText(graphics: GuiGraphics, text: String, textX: Int, textY: Int, textWidth: Int, color: Int, scale: Float, dropShadow: Boolean) {
        val pose = graphics.pose()

        pose.pushMatrix()
        pose.scale(scale, scale)

        graphics.drawString(
            Minecraft.getInstance().font,
            Component.literal(text),
            (textX / scale).toInt(), (textY / scale).toInt(),
            color, dropShadow
        )

        pose.popMatrix()
    }

    fun drawBlendedImage(
        graphics: GuiGraphics,
        texture: Identifier,
        x: Int,
        y: Int,
        width: Int,
        height: Int
    ) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            texture,
            x, y,
            0f, 0f,
            width, height,
            width, height
        )
    }

    fun getTextWidth(text: String): Int {
        return Minecraft.getInstance().font.width(text)
    }

}