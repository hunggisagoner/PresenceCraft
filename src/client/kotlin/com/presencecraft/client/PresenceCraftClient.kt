package com.presencecraft.client

import com.presencecraft.client.command.PresenceCommands
import net.fabricmc.api.ClientModInitializer

class PresenceCraftClient : ClientModInitializer {

    override fun onInitializeClient() {
        Log.info("Initialized!")
        DiscordManager.init()
        PresenceCommands.register()
    }
}
