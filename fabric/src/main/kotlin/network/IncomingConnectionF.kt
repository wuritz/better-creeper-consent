/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.network

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.world.entity.monster.Creeper
import wuritz.bcc.network.handling.ClientPayloadHandler
import wuritz.bcc.network.payloads.incoming.LuckyPayload
import wuritz.bcc.network.payloads.incoming.ResponsePayload
import wuritz.bcc.network.payloads.outgoing.OpenConsentPayload
import wuritz.bcc.network.payloads.outgoing.OpenOptionsScreenPayload

object IncomingConnectionF {

    fun init() {
        PayloadTypeRegistry.playS2C().register(OpenConsentPayload.TYPE, OpenConsentPayload.CODEC)
        PayloadTypeRegistry.playS2C().register(OpenOptionsScreenPayload.TYPE, OpenOptionsScreenPayload.CODEC)
        PayloadTypeRegistry.playC2S().register(ResponsePayload.TYPE, ResponsePayload.CODEC)
        PayloadTypeRegistry.playC2S().register(LuckyPayload.TYPE, LuckyPayload.CODEC)

        ServerPlayNetworking.registerGlobalReceiver(
            ResponsePayload.TYPE
        ) { payload, context ->
            context.server().execute { ClientPayloadHandler.handleResponse(context.player(), payload.creeperId, payload.allowed, payload.playerInitialized) }
        }

        ServerPlayNetworking.registerGlobalReceiver(
            LuckyPayload.TYPE
        ) { payload, context ->
            context.server().execute { ClientPayloadHandler.handleLucky(context.player(), payload.creeperId) }
        }

        ServerLivingEntityEvents.AFTER_DEATH.register { entity, _ ->
            if (entity is Creeper) CreeperQueue.clearEntry(entity.uuid)
        }
    }
}