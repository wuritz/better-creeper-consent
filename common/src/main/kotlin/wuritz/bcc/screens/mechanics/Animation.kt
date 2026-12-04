/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.screens.mechanics

import kotlin.math.exp

object Animation {

    fun ease(current: Float, target: Float, speed: Float, dt: Float): Float =
        current + (target - current) * (1f - exp(-dt * speed))

}