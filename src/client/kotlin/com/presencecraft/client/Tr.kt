package com.presencecraft.client

import net.minecraft.client.resources.language.I18n

/**
 * Localised strings that end up in the Discord presence. They follow the game language
 * (assets/presencecraft/lang files) unless "Use game language" is off, then English is used.
 */
object Tr {
    val en: Map<String, String> = mapOf(
        "presencecraft.mode.menu" to "Main Menu",
        "presencecraft.mode.singleplayer" to "Singleplayer",
        "presencecraft.mode.lan_host" to "Multiplayer (Hosting LAN)",
        "presencecraft.mode.lan" to "Multiplayer (LAN)",
        "presencecraft.mode.server" to "Multiplayer (Server)",
        "presencecraft.mode.realm" to "Multiplayer (Realm)",
        "presencecraft.mode.private" to "Multiplayer (Private)",
        "presencecraft.dim.overworld" to "Overworld",
        "presencecraft.dim.nether" to "The Nether",
        "presencecraft.dim.end" to "The End",
        "presencecraft.text.playing" to "Playing Minecraft",
        "presencecraft.text.browsing" to "Browsing Menus",
        "presencecraft.text.paused" to "Game Paused",
        "presencecraft.text.afk" to "AFK",
        "presencecraft.text.surviving" to "Surviving: Day %s",
        "presencecraft.text.on_server" to "On %s",
        "presencecraft.text.holding" to "Holding %s",
        "presencecraft.text.hp" to "HP %s/%s",
        "presencecraft.text.mods" to "%s mods",
        "presencecraft.text.ping" to "%s ms",
        "presencecraft.text.xp" to "Level %s",
        "presencecraft.weather.clear" to "Clear",
        "presencecraft.weather.rain" to "Rain",
        "presencecraft.weather.thunder" to "Thunderstorm",
        "presencecraft.gamemode.survival" to "Survival",
        "presencecraft.gamemode.creative" to "Creative",
        "presencecraft.gamemode.adventure" to "Adventure",
        "presencecraft.gamemode.spectator" to "Spectator"
    )

    fun t(key: String, vararg args: Any): String {
        val useGame = try { DiscordManager.config.useGameLanguage } catch (_: Throwable) { true }
        return if (useGame) {
            I18n.get(key, *args)
        } else {
            val raw = en[key] ?: return key
            if (args.isEmpty()) raw else String.format(raw, *args)
        }
    }
}
