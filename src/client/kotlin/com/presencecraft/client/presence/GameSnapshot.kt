package com.presencecraft.client.presence

import com.presencecraft.client.Tr

enum class PlayMode(val key: String) {
    MENU("menu"),
    SINGLEPLAYER("singleplayer"),
    LAN_HOST("lan_host"),
    LAN("lan"),
    SERVER("server"),
    REALM("realm");

    val label: String get() = Tr.t("presencecraft.mode.$key")
}

enum class Dim(val imageKey: String, val key: String) {
    OVERWORLD("overworld", "overworld"),
    NETHER("thenether", "nether"),
    END("theend", "end"),
    OTHER("overworld", "");

    val label: String get() = if (key.isEmpty()) "" else Tr.t("presencecraft.dim.$key")
}

/** Immutable picture of the game state, captured on the client thread. */
data class GameSnapshot(
    val mode: PlayMode,
    val paused: Boolean,
    val inScreen: Boolean,
    val serverIp: String?,
    val dimension: Dim,
    val dimensionName: String,
    val biome: String,
    val day: Long,
    val health: Float,
    val maxHealth: Float,
    val hunger: Int,
    val heldItem: String,
    val x: Int,
    val y: Int,
    val z: Int,
    val players: Int,
    val maxPlayers: Int,
    val mcVersion: String,
    val username: String,
    val modCount: Int,
    val afk: Boolean,
    /** Changes whenever the player switches world / server. */
    val worldKey: String,
    /** "survival", "creative", "adventure", "spectator" or "". */
    val gameMode: String = "",
    val ping: Int = -1,
    val xpLevel: Int = 0,
    val armor: Int = 0,
    val dayTicks: Long = 0,
    /** "clear", "rain" or "thunder". */
    val weather: String = "clear"
) {
    val inWorld get() = mode != PlayMode.MENU
    val isRemoteServer get() = mode == PlayMode.SERVER
}
