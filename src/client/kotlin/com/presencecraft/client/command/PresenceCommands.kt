package com.presencecraft.client.command

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.context.CommandContext
import com.presencecraft.client.DiscordManager
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.network.chat.Component

/** /presencecraft (alias /pc) - status and rich-presence controls. */
object PresenceCommands {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ -> build(dispatcher) }
    }

    private fun reply(ctx: CommandContext<FabricClientCommandSource>, text: String): Int {
        ctx.source.sendFeedback(Component.literal("${DiscordManager.config.chatPrefix.trimEnd()} $text"))
        return 1
    }

    private fun build(d: CommandDispatcher<FabricClientCommandSource>) {
        val root = literal("presencecraft")
            .executes { reply(it, DiscordManager.describe()) }
            .then(literal("status").executes { reply(it, DiscordManager.describe()) })
            .then(literal("toggle").executes {
                val cfg = DiscordManager.config
                cfg.enableRPC = !cfg.enableRPC
                reply(it, "Rich presence ${if (cfg.enableRPC) "enabled" else "disabled"} (until the config is saved again)")
            })
            .then(literal("privacy").executes {
                val cfg = DiscordManager.config
                cfg.privacyMode = !cfg.privacyMode
                DiscordManager.requestUpdate()
                reply(it, "Privacy mode ${if (cfg.privacyMode) "ON" else "OFF"}")
            })
            .then(literal("reconnect").executes {
                DiscordManager.reconnect()
                reply(it, "Reconnecting to Discord...")
            })
            .then(literal("refresh").executes {
                DiscordManager.requestUpdate()
                reply(it, "Presence refresh requested")
            })
        val node = d.register(root)
        d.register(literal("pc").redirect(node))
    }
}
