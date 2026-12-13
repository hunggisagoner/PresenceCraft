package com.presencecraft.client.presence

import com.presencecraft.client.Tr
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Tiny `{placeholder}` engine used by the custom templates, button labels and image texts. */
object Template {
    private val token = Regex("\\{(\\w+)}")
    private val clock = DateTimeFormatter.ofPattern("HH:mm")

    val placeholders = listOf(
        "mode", "server", "dimension", "biome", "day", "health", "maxhealth", "hunger", "item",
        "x", "y", "z", "players", "maxplayers", "version", "username", "mods",
        "gamemode", "ping", "xplevel", "armor", "time", "weather", "realtime"
    )

    /** Minecraft day time (ticks, 0 = 06:00) as HH:mm. */
    fun gameClock(ticks: Long): String {
        val t = ((ticks % 24000L) + 24000L) % 24000L
        val hour = ((t / 1000L) + 6L) % 24L
        val minute = (t % 1000L) * 60L / 1000L
        return "%02d:%02d".format(hour, minute)
    }

    fun gameModeLabel(mode: String) = if (mode.isEmpty()) "" else Tr.t("presencecraft.gamemode.$mode")
    fun weatherLabel(w: String) = Tr.t("presencecraft.weather.$w")

    fun values(s: GameSnapshot, showServer: Boolean, showCoords: Boolean): Map<String, String> = mapOf(
        "mode" to s.mode.label,
        "server" to if (showServer) (s.serverIp ?: "") else "",
        "dimension" to s.dimensionName,
        "biome" to s.biome,
        "day" to s.day.toString(),
        "health" to s.health.toInt().toString(),
        "maxhealth" to s.maxHealth.toInt().toString(),
        "hunger" to s.hunger.toString(),
        "item" to s.heldItem,
        "x" to if (showCoords) s.x.toString() else "?",
        "y" to if (showCoords) s.y.toString() else "?",
        "z" to if (showCoords) s.z.toString() else "?",
        "players" to s.players.toString(),
        "maxplayers" to s.maxPlayers.toString(),
        "version" to s.mcVersion,
        "username" to s.username,
        "mods" to s.modCount.toString(),
        "gamemode" to gameModeLabel(s.gameMode),
        "ping" to if (s.ping >= 0) s.ping.toString() else "",
        "xplevel" to s.xpLevel.toString(),
        "armor" to s.armor.toString(),
        "time" to gameClock(s.dayTicks),
        "weather" to weatherLabel(s.weather),
        "realtime" to LocalTime.now().format(clock)
    )

    fun render(template: String, values: Map<String, String>): String =
        token.replace(template) { values[it.groupValues[1]] ?: it.value }
            .replace(Regex("\\s+"), " ")
            .replace(Regex("^[\\s|•\\-]+|[\\s|•\\-]+$"), "")
            .trim()
}
