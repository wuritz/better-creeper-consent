/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.FabricUtil;
import wuritz.bcc.platform.Services;

public class Constants {

    public static final String MOD_ID = "better_creeper_consent";
    public static final String MOD_NAME = "Better Creeper Consent";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);
    public static final String VERSION = Services.INSTANCE.getVERSION().getVersion();

}