/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc

import net.fabricmc.loader.api.FabricLoader
import wuritz.bcc.utils.Constants
import wuritz.bcc.utils.IVersion

class VersionF : IVersion {

    override fun getVersion(): String {
        val output = FabricLoader.getInstance().getModContainer(Constants.MOD_ID)
            .get().metadata.version.friendlyString

        return if (output == null || output == "" ) "unknown"
        else output
    }

}