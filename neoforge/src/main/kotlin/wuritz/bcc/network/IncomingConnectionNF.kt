/*
 * Copyright (c) 2026. wuritz
 * SPDX-License-Identifier: Apache-2.0
 */

package wuritz.bcc.network

import net.minecraft.client.Minecraft
import net.minecraft.server.level.ServerPlayer
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.network.ClientPacketDistributor
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.registration.PayloadRegistrar
import wuritz.bcc.network.handling.ClientPayloadHandler
import wuritz.bcc.network.payloads.incoming.LuckyPayload
import wuritz.bcc.network.payloads.incoming.ResponsePayload
import wuritz.bcc.network.payloads.outgoing.OpenConsentPayload
import wuritz.bcc.screens.ConsentScreen
import wuritz.bcc.utils.Constants

object IncomingConnectionNF {

    @SubscribeEvent
    fun init(event: RegisterPayloadHandlersEvent) {
        registerClient(event.registrar("1"))
        registerServer(event.registrar("1"))
    }

    fun registerServer(registrar: PayloadRegistrar) {
        registrar.playToServer(
            ResponsePayload.TYPE,
            ResponsePayload.CODEC
        ) { payload, context ->
            context.enqueueWork {
                if (context.player() !is ServerPlayer) return@enqueueWork
                ClientPayloadHandler.handleResponse(context.player() as ServerPlayer, payload.creeperId, payload.allowed, payload.playerInitialized)
            }
        }

        registrar.playToServer(
            LuckyPayload.TYPE,
            LuckyPayload.CODEC
        ) { payload, context ->
            context.enqueueWork {
                if (context.player() !is ServerPlayer) return@enqueueWork
                ClientPayloadHandler.handleLucky(context.player() as ServerPlayer, payload.creeperId)
            }
        }
    }

    fun registerClient(registrar: PayloadRegistrar) {
        Constants.LOG.info("Registering client...")
        registrar.playToClient(
            OpenConsentPayload.TYPE,
            OpenConsentPayload.CODEC
        ) { payload, context ->
            context.enqueueWork {
                val mc = Minecraft.getInstance()
                if (mc.player == null) return@enqueueWork

                val creeperId = payload.creeperId

                if (mc.screen != null) {
                    ClientPacketDistributor.sendToServer(
                        ResponsePayload(creeperId,
                            false,
                            playerInitialized = false
                        ))
                } else {
                    mc.setScreen(ConsentScreen(creeperId))
                }
            }
        }
        Constants.LOG.info("Client registered!")
    }

}