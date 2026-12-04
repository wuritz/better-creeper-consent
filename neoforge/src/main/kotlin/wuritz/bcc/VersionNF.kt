/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc

import net.neoforged.fml.ModList
import wuritz.bcc.utils.Constants
import wuritz.bcc.utils.IVersion

class VersionNF : IVersion {

    override fun getVersion(): String {
        val output = ModList.get()
            .getModContainerById(Constants.MOD_ID).get().modInfo.version.toString()

        return if (output == "" || output.isEmpty()) "unknown"
        else output
    }

}