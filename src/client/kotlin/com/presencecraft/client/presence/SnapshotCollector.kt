package com.presencecraft.client.presence

import com.presencecraft.client.DiscordManager
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.SharedConstants
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.PauseScreen

/** Reads the Minecraft client and produces a [GameSnapshot]. Must run on the client thread. */
object SnapshotCollector {

    private var cachedDay = 0L
    private var lastX = 0.0
    private var lastY = 0.0
    private var lastZ = 0.0
    private var lastYaw = 0f
    private var lastPitch = 0f
    private var lastActive = System.currentTimeMillis()

    fun collect(mc: Minecraft): GameSnapshot {
        val player = mc.player
        val level = mc.level
        val mcVersion = SharedConstants.getCurrentVersion().name()
        val username = mc.user.name
        val modCount = FabricLoader.getInstance().allMods.size

        if (player == null || level == null) {
            cachedDay = 0L
            lastActive = System.currentTimeMillis()
            return GameSnapshot(
                PlayMode.MENU, false, mc.gui.screen() != null, null, Dim.OVERWORLD, "", "", 0, 0f, 0f, 0, "",
                0, 0, 0, 0, 0, mcVersion, username, modCount, false, "menu"
            )
        }

        var mode = PlayMode.SINGLEPLAYER
        var serverIp: String? = null
        var players = 0
        var maxPlayers = 0
        var worldKey = "sp"

        if (mc.hasSingleplayerServer()) {
            val server = mc.singleplayerServer
            mode = if (server != null && server.isPublished) PlayMode.LAN_HOST else PlayMode.SINGLEPLAYER
            if (server != null) {
                players = server.playerCount
                maxPlayers = server.maxPlayers
                worldKey = "sp_${server.motd.hashCode()}"
            }
        } else {
            val server = mc.currentServer
            if (server != null) {
                val ip = server.ip
                serverIp = ip
                mode = when {
                    ip.lowercase().contains("realm") -> PlayMode.REALM
                    server.isLan -> PlayMode.LAN
                    else -> PlayMode.SERVER
                }
                players = mc.connection?.onlinePlayers?.size ?: 1
                worldKey = "mp_${ip.lowercase()}"
            }
        }

        // Dimension
        val rawDim = level.dimension().toString()
        val dim = when {
            rawDim.contains("the_nether") -> Dim.NETHER
            rawDim.contains("the_end") -> Dim.END
            rawDim.contains("overworld") -> Dim.OVERWORLD
            else -> Dim.OTHER
        }
        val dimName = if (dim != Dim.OTHER) dim.label else pretty(extractId(rawDim))

        // Biome
        val pos = player.blockPosition()
        val biome = try {
            level.getBiome(pos).unwrapKey().map { pretty(extractId(it.toString())) }.orElse("")
        } catch (_: Throwable) {
            ""
        }

        // Day counter (guards against a transient 0 right after respawning / changing dimension)
        val rawDay = level.overworldClockTime / 24000L
        if (!(rawDay == 0L && cachedDay > 0L && player.tickCount < 40)) cachedDay = rawDay

        // AFK detection
        val now = System.currentTimeMillis()
        if (player.x != lastX || player.y != lastY || player.z != lastZ ||
            player.yRot != lastYaw || player.xRot != lastPitch
        ) {
            lastActive = now
            lastX = player.x; lastY = player.y; lastZ = player.z
            lastYaw = player.yRot; lastPitch = player.xRot
        }
        val afk = DiscordManager.config.showAfkStatus &&
            now - lastActive > DiscordManager.config.afkTimeoutMinutes * 60_000L

        val held = player.mainHandItem
        val heldName = if (held.isEmpty) "" else held.hoverName.string

        val gameModeId = try { mc.gameMode?.playerMode?.toString()?.lowercase() ?: "" } catch (_: Throwable) { "" }
        val ping = try {
            if (mc.hasSingleplayerServer()) -1 else mc.connection?.getPlayerInfo(player.uuid)?.latency ?: -1
        } catch (_: Throwable) { -1 }
        val weather = try {
            when {
                level.isThundering -> "thunder"
                level.isRaining -> "rain"
                else -> "clear"
            }
        } catch (_: Throwable) { "clear" }

        return GameSnapshot(
            mode = mode,
            paused = mc.gui.screen() is PauseScreen,
            inScreen = mc.gui.screen() != null,
            serverIp = serverIp,
            dimension = dim,
            dimensionName = dimName,
            biome = biome,
            day = cachedDay,
            health = player.health,
            maxHealth = player.maxHealth,
            hunger = player.foodData.foodLevel,
            heldItem = heldName,
            x = pos.x, y = pos.y, z = pos.z,
            players = players,
            maxPlayers = maxPlayers,
            mcVersion = mcVersion,
            username = username,
            modCount = modCount,
            afk = afk,
            worldKey = worldKey,
            gameMode = gameModeId,
            ping = ping,
            xpLevel = player.experienceLevel,
            armor = player.armorValue,
            dayTicks = level.overworldClockTime,
            weather = weather
        )
    }

    /** "ResourceKey[minecraft:worldgen/biome / minecraft:old_growth_taiga]" -> "minecraft:old_growth_taiga" */
    private fun extractId(raw: String): String =
        raw.substringAfterLast("/ ", raw).trimEnd(']').trim()

    /** "minecraft:old_growth_taiga" -> "Old Growth Taiga" */
    private fun pretty(id: String): String =
        id.substringAfter(':').split('_', '/').filter { it.isNotEmpty() }
            .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
}
