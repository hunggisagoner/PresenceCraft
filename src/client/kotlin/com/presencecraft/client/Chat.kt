package com.presencecraft.client

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

/** Thread-safe helper for printing mod messages in the player's chat. */
object Chat {
    fun send(message: String, color: ChatFormatting = ChatFormatting.AQUA) {
        val mc = Minecraft.getInstance()
        mc.execute {
            val line = Component.literal(DiscordManager.config.chatPrefix.trimEnd() + " ").withStyle(ChatFormatting.BLUE)
                .append(Component.literal(message).withStyle(color))
            mc.player?.displayClientMessage(line, false)
        }
    }

    fun error(message: String) = send(message, ChatFormatting.RED)
}
