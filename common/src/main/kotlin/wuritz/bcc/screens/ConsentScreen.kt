/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.screens

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import wuritz.bcc.BCCCommon
import wuritz.bcc.utils.creeper.Creepers
import wuritz.bcc.network.payloads.incoming.ResponsePayload
import wuritz.bcc.platform.Services
import wuritz.bcc.screens.widget.Glow
import wuritz.bcc.screens.widget.VersionText
import wuritz.bcc.utils.Constants

class ConsentScreen(val creeperId: Int) : Screen(Component.literal("Consent")) {

    val creeper = Creepers().getRandomCreeper()
    val creeperVisual = Creepers().getImage(creeper.imagePath)
    val signId = BCCCommon.id("others/sign.png")

    val BUTTON_HEIGHT = 20

    var allowedToClose = false

    val totalButtonWidth = 130
    lateinit var allowButton: Button

    lateinit var versionText: VersionText
    val vtX = 5
    val vtY = 5

    private val glows = ArrayList<Glow>(3)
    private var lastFrame = System.nanoTime()

    override fun init() {
        glows.clear()

        val font = Minecraft.getInstance().font

        val allow = makeButton(creeper.answers.allow, creeper.tooltips.allow, ChatFormatting.GREEN)
        { pressedAllow() }
        val deny = makeButton(creeper.answers.deny, creeper.tooltips.deny, ChatFormatting.RED)
        { pressedDeny() }
        val gamble = makeButton(creeper.answers.gambling, creeper.tooltips.gambling, ChatFormatting.YELLOW)
        { pressedGambling() }
        allowButton = allow

        glows += Glow(allow, Theme.ALLOW)
        glows += Glow(deny, Theme.DENY)
        glows += Glow(gamble, Theme.GAMBLE)

        val column = LinearLayout.vertical().spacing(10)
        column.addChild(MultiLineTextWidget(
            Component.literal("A creeper is asking for permission to explode."), font).setMaxWidth(totalButtonWidth)
        )
        column.addChild(StringWidget(Component.literal("Make your decision!"), font))
        column.addChild(allow)
        column.addChild(deny)
        column.addChild(gamble)
        column.arrangeElements()

        //FrameLayout.centerInRectangle(column, width / 2, 0, width / 2, height)
        column.setPosition(
            width / 2 + width / 16,
            height / 2 - BUTTON_HEIGHT - 55
        )
        column.visitWidgets { addRenderableWidget(it) }

        /**
         * Pictures
         */
        val imageSize = calcImageSize()
        val picX = getPictureX()
        val picY = getPictureY()
        addRenderableOnly(Renderable { graphics, i, i1, f ->
            RenderUtils.drawBlendedImage(graphics, creeperVisual, picX, picY, imageSize, imageSize)
        })

        val signX = calcSignX()
        val signY = calcSignY()
        val signW = calcSignSize()
        val signH = signW / 2

        addRenderableOnly(Renderable { graphics, i, i1, f ->
            RenderUtils.drawBlendedImage(graphics, signId, signX, signY, signW, signH)
        })

        //val signTextScale = width / 960f * guiScale / 2
        val signTextW = MultiLineTextWidget(Component.literal(creeper.question), Minecraft.getInstance().font)

        signTextW.setMaxWidth(90)
                .setCentered(true)

        val signWidgetWidth = signTextW.width
        val signWidgetHeight = signTextW.height

        signTextW.setPosition(signX + (signW / 2) - signWidgetWidth / 2, signY + (signH / 2) - signWidgetHeight / 2) // genius shit
        addRenderableWidget(signTextW)

        versionText = VersionText(5, 5)
    }

    private fun makeButton(label: String, tooltip: String, color: ChatFormatting, onPress: () -> Unit): Button =
        Button.builder(Component.literal(label)) { onPress() }
            .size(totalButtonWidth, BUTTON_HEIGHT)
            .tooltip(Tooltip.create(Component.literal(tooltip).withStyle(color)))
            .build()

    /**
     * Render
     */
    override fun renderBackground(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        // Leave this line out for no blur (matches GamblingScreen).
        // Uncomment it ONLY if you want the 3D world behind the screen blurred while keeping the UI crisp:
        // renderBlurredBackground(partialTick)

        // Backdrop and separator
        graphics.fill(0, 0, width, height, Theme.BACKDROP)
        graphics.fill(width / 2 - 1, height / 4, width / 2 + 1, (height * 0.75).toInt(), Theme.SEPARATOR)

        val now = System.nanoTime()
        val dt = ((now - lastFrame) / 1e9f).coerceAtMost(0.1f)
        lastFrame = now
        for (glow in glows) glow.render(graphics, dt)

        versionText.canRender(mouseX, mouseY)
        versionText.render(graphics, dt)

        super.extractRenderState(graphics, mouseX, mouseY, a)
    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        // Runs renderBackground() first, then renders all widgets (buttons, images, text) on top
        super.render(graphics, mouseX, mouseY, partialTick)
    }

    /**
     * Click handlers
     */
    fun pressedAllow() {
        Services.SEND_PAYLOAD.sendPayload(ResponsePayload(creeperId, true, playerInitialized = true))
        allowedToClose = true
        onClose()
    }

    fun pressedDeny() {
        Services.SEND_PAYLOAD.sendPayload(ResponsePayload(creeperId, false, playerInitialized = true))
        allowedToClose = true
        onClose()
    }

    fun pressedGambling() {
        allowedToClose = true
        onClose()
        Minecraft.getInstance().setScreen(GamblingScreen(creeperId, creeperVisual, allowButton.width))
    }

    override fun onClose() {
        if (!allowedToClose) Services.SEND_PAYLOAD.sendPayload(ResponsePayload(creeperId, false, playerInitialized = true))
        super.onClose()
    }

    /**
     * Position helpers
     */


    private fun calcImageSize() : Int {
        //return width / 6 * (minecraft.window.guiScale / 2)
        return allowButton.width
    }

    private fun getPictureX() : Int {
        return width / 2 - calcImageSize() - width / 16 + (calcImageSize() / 6)
    }

    private fun getPictureY() : Int {
        return height / 2 - calcImageSize() / 2 - height / 16
    }

    private fun calcSignX() : Int {
        return getPictureX() + (calcImageSize() / 2 - calcSignSize() / 2)
    }

    private fun calcSignY() : Int {
        return (height * 0.75 - height / 6).toInt()
    }

    private fun calcSignSize() : Int {
        return (calcImageSize() * 0.8).toInt()
    }

    /**
     * Necessary overrides
     */
    override fun shouldCloseOnEsc(): Boolean {
        return false
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

}