    /*
     * Copyright (c) 2026. wuritz
     * SPDX-License-Identifier: Apache-2.0
     */

    package wuritz.bcc.screens

    import net.minecraft.client.Minecraft
    import net.minecraft.client.gui.GuiGraphicsExtractor
    import net.minecraft.client.gui.components.ImageWidget
    import net.minecraft.client.gui.screens.Screen
    import net.minecraft.network.chat.Component
    import net.minecraft.resources.Identifier
    import net.minecraft.sounds.SoundEvents
    import wuritz.bcc.network.payloads.incoming.LuckyPayload
    import wuritz.bcc.network.payloads.incoming.ResponsePayload
    import wuritz.bcc.platform.Services
    import wuritz.bcc.screens.mechanics.Theme
    import wuritz.bcc.utils.RenderUtils
    import wuritz.bcc.utils.timer.CacheTimer
    import java.util.concurrent.TimeUnit
    import kotlin.math.exp
    import kotlin.math.roundToInt
    import kotlin.math.sin
    import kotlin.random.Random

    class GamblingScreen(val creeperId: Int, val creeperImage: Identifier, val creeperWidth: Int) : Screen(Component.literal("Consent Roll")) {

        private companion object {
            const val ROLL_MS = 5000
            const val PANEL_W = 130
            const val PANEL_H = 50
            const val PAD = 8
            val ROLLING = arrayOf("Rolling", "Rolling.", "Rolling..", "Rolling...")
        }

        var state = State.ALLOW

        val secTimer = CacheTimer()
        val rollTimer = CacheTimer()
        val endTimer = CacheTimer()
        val overTimer = CacheTimer()
        val rollTextTimer = CacheTimer()

        val steps = listOf( // 50, 100, 250, 500
            Random.nextInt(30, 80),
            Random.nextInt(80, 110),
            Random.nextInt(230, 280),
            Random.nextInt(380, 550)
        )

        var currentStep = 0
        var trigger = false
        var isOver = false
        val mcFont = Minecraft.getInstance().font

        var rtState = 0

        // Animation
        var lastFrame = System.nanoTime()
        var resultMix = 0f

        private val resultScale: Float = run {
            val widest = maxOf(
                mcFont.width("Allow"), mcFont.width("Deny"),
                mcFont.width("Allowed"), mcFont.width("Denied")
            )
            minOf(4f, (PANEL_W - PAD * 2) / widest.toFloat())
        }

        private fun panelX() = Theme.columnX(width)
        private fun panelY() = getRollingY() + 20
        private var panelH = PANEL_H.toFloat()
        private val compactH = (mcFont.lineHeight * resultScale).toInt() + PAD * 2 + 4

        override fun init() {
            secTimer.reset()
            rollTimer.reset()
            endTimer.reset()
            rollTextTimer.reset()

            panelH = PANEL_H.toFloat()

            val imageSize = calcImageSize()
            addRenderableWidget(ImageWidget.texture(imageSize, imageSize, creeperImage, imageSize, imageSize)
            ).setPosition(getPictureX(), getPictureY())

            if (Random.nextInt() % 2 == 0) trigger = true
            isOver = false
            resultMix = 0f
            lastFrame = System.nanoTime()
        }

        /**
         * Render functions
         */

        override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
            val dt = frameDelta()

            // Background
            graphics.fill(0, 0, width, height, Theme.BACKDROP)

            // Middle separator
            graphics.fill(width / 2 - 1, height / 4, width / 2 + 1, (height * 0.75).toInt(), Theme.SEPARATOR)

            // Roll mechanics
            if (!isOver) isRollOver() else shouldSendPacket()

            // Rolling text
            drawRollingText(graphics)

            // Result
            drawResultPanel(getResultString(), graphics, resultColor(dt), dt)

            super.extractRenderState(graphics, mouseX, mouseY, a)
        }

        private fun drawResultPanel(text: String, graphics: GuiGraphicsExtractor, color: Int, dt: Float) {
            panelH = ease(panelH, if (isOver) compactH.toFloat() else PANEL_H.toFloat(), 10f, dt)
            val h = panelH.toInt()

            val x = panelX()
            val y = panelY()

            // Border & body
            graphics.fill(x - 2, y - 2, x + PANEL_W + 2, y + h + 2, Theme.withAlpha(color, if (isOver) 0.9f else 0.5f))
            graphics.fill(x, y, x + PANEL_W, y + h, Theme.PANEL_BG)

            val barSpace = ((panelH - compactH) / (PANEL_H - compactH)).coerceIn(0f, 1f) * 1f

            val textW = (mcFont.width(text) * resultScale).toInt()
            val textH = (mcFont.lineHeight * resultScale).toInt() / 2
            val areaH = h - barSpace
            RenderUtils.renderScaledText(
                graphics, text,
                x + (PANEL_W - textW) / 2,
                y + ((areaH - textH) / 2).toInt() - 4,
                20, color, resultScale, isOver
            )

            // Slider
            if (isOver) return
            val barX = x + PAD
            val barW = PANEL_W - PAD * 2
            val barY = y + h - 8
            val progress = (endTimer.getElapsedTime(TimeUnit.MILLISECONDS) / ROLL_MS.toFloat()).coerceIn(0f, 1f)

            graphics.fill(barX, barY, barX + barW, barY + 3, Theme.TRACK)
            graphics.fill(barX, barY, barX + (barW * (1f - progress)).toInt(), barY + 3,
                Theme.lerpRgb(Theme.GOOD, Theme.WHITE, progress))
        }

        private fun frameDelta(): Float {
            val now = System.nanoTime()
            val dt = ((now - lastFrame) / 1e9f).coerceAtMost(0.1f)
            lastFrame = now
            return dt
        }

        // Ease magic
        private fun ease(current: Float, target: Float, speed: Float, dt: Float): Float =
            current + (target - current) * (1f - exp(-dt * speed))

        private fun drawRollingText(graphics: GuiGraphicsExtractor ) {
            val text = if (isOver) "Result:" else updateRollingText()

            RenderUtils.renderScaledText(
                graphics, text,
                getRollingX() - 5, getRollingY(), 10,
                Theme.gray(255), 1.5f, true
            )
        }

        private fun resultColor(dt: Float): Int {
            if (!isOver) return pulseGray()

            resultMix = ease(resultMix, 1f, 6f, dt)
            val target = if (state == State.ALLOW) Theme.GOOD else Theme.BAD
            return Theme.lerpRgb(Theme.WHITE, target, resultMix)
        }

        private fun pulseGray(): Int {
            val min = 100
            val max = 200
            val period = 2.5 // seconds per full cycle
            val t = System.nanoTime() / 1e9
            val g = ((min + max) / 2.0 + (max - min) / 2.0 * sin(2 * Math.PI * t / period)).roundToInt()
            return Theme.gray(g)
        }

        /**
         * Position helpers
         */

        private fun calcImageSize() : Int = creeperWidth

        private fun getRollingX() : Int = Theme.columnX(width) + 2
        private fun getRollingY() : Int = height / 2 - mcFont.lineHeight - 26

        private fun getPictureX() : Int =
            width / 2 - calcImageSize() - width / 16 + (calcImageSize() / 6)
        private fun getPictureY() : Int = height / 2 - calcImageSize() / 2

        /**
         * Logic
         */

        private fun getResultString() : String {
            return if (!isOver) getStateString()
            else if(state == State.ALLOW) "Allowed" else "Denied"
        }

        private fun updateRollingText() : String {
            val output = StringBuilder()
            output.append("Rolling")

            if (rollTextTimer.passed(250)) {
                rollTextTimer.reset()
                rtState++
                if (rtState > 3) rtState = 0
            }

            for (i in 0..<rtState) {
                output.append(".")
            }

            return output.toString()
        }

        private fun isRollOver() {
            if (!endTimer.passed(5000)) return
            isOver = true

            overTimer.reset()
            if (state == State.DENY) Minecraft.getInstance().player?.playSound(SoundEvents.PLAYER_LEVELUP)
            else {
                Minecraft.getInstance().player?.playSound(SoundEvents.CREEPER_PRIMED)
                Minecraft.getInstance().player?.playSound(SoundEvents.VILLAGER_NO)
            }
        }

        private fun shouldSendPacket() {
            if (!overTimer.passed(2000)) return

            if (state == State.DENY) Services.SEND_PAYLOAD.sendPayload(LuckyPayload(creeperId))
            Services.SEND_PAYLOAD.sendPayload(ResponsePayload(creeperId, state == State.ALLOW, playerInitialized = true))
            onClose()
        }

        private fun getStateString() : String {
            if (secTimer.passed(1000)) {
                if (currentStep != 3) currentStep += 1
                secTimer.reset()
            }

            if (rollTimer.passed(steps[currentStep])) {
                trigger = !trigger
                rollTimer.reset()

                Minecraft.getInstance().player?.playSound(SoundEvents.FLINTANDSTEEL_USE)
            }


            if (trigger) {
                state = State.ALLOW
                return "Allow"
            } else {
                state = State.DENY
                return "Deny"
            }
        }

        enum class State { ALLOW, DENY }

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