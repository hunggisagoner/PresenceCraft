package com.presencecraft.client

import com.presencecraft.client.config.PresenceCraftConfig
import com.presencecraft.client.config.PresenceCraftConfigStore
import com.presencecraft.client.presence.GameSnapshot
import com.presencecraft.client.presence.PresenceBuilder
import com.presencecraft.client.presence.SnapshotCollector
import com.google.gson.JsonObject
import hunggisagoner.discordipc.DiscordIPC
import hunggisagoner.discordipc.IPCListener
import hunggisagoner.discordipc.IPCUser
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import java.time.Instant

object DiscordManager {

    private const val APP_ID = 1402418491272986635L // Discord application id

    private var ticks = 0
    private var reconnectTicks = 0
    private var failedAttempts = 0
    private var startTime = Instant.now().epochSecond
    private var lastWorldKey = ""
    @Volatile private var forceUpdate = true
    @Volatile private var lastSnapshot: GameSnapshot? = null

    val config: PresenceCraftConfig get() = PresenceCraftConfigStore.config

    val isConnected get() = DiscordIPC.isReady()
    val discordUser: String? get() = DiscordIPC.getUser()?.displayName()

    fun init() {
        DiscordIPC.addListener(object : IPCListener {
            override fun onReady(user: IPCUser?) {
                failedAttempts = 0
                Log.info("Connected to Discord as ${user?.displayName()}")
                forceUpdate = true
            }

            override fun onDisconnect(code: Int, message: String?) {
                Log.info("Discord connection closed ($code): $message")
            }

            override fun onError(code: Int, message: String?) = Log.warn("Discord error $code: $message")

        })

        connect()

        Runtime.getRuntime().addShutdownHook(Thread {
            if (DiscordIPC.isConnected()) DiscordIPC.stop()
        })

        ClientTickEvents.END_CLIENT_TICK.register { mc -> tick(mc) }
    }

    /** Asks the next tick to push a fresh presence regardless of the update interval. */
    fun requestUpdate() {
        forceUpdate = true
    }

    fun previewActivity(): JsonObject {
        val snapshot = lastSnapshot ?: SnapshotCollector.collect(Minecraft.getInstance())
        return PresenceBuilder.build(snapshot, config, startTime).toJson()
    }

    fun reconnect() {
        DiscordIPC.stop()
        failedAttempts = 0
        reconnectTicks = 0
        connect()
    }

    fun describe(): String {
        val snap = lastSnapshot
        return buildString {
            append(if (isConnected) "Connected to Discord as $discordUser" else "Not connected to Discord")
            append(if (config.enableRPC) " | RPC enabled" else " | RPC disabled")
            if (snap != null) append(" | ${snap.mode.label}")
        }
    }

    // ---------------------------------------------------------------- connection / tick

    private fun connect() {
        if (!DiscordIPC.start(APP_ID) {}) {
            failedAttempts++
            Log.debug("Discord not reachable (attempt $failedAttempts)")
        }
    }

    private fun tick(mc: Minecraft) {
        if (!config.enableRPC) {
            if (DiscordIPC.isConnected()) {
                DiscordIPC.stop()
                Log.info("RPC disabled in config")
            }
            return
        }

        if (!DiscordIPC.isConnected()) {
            // exponential backoff: 5s, 10s, 20s ... capped at 60s
            val wait = (100 shl failedAttempts.coerceAtMost(4)).coerceAtMost(1200)
            if (++reconnectTicks >= wait) {
                reconnectTicks = 0
                Log.debug("Attempting to reconnect to Discord...")
                connect()
            }
            return
        }

        ticks++
        if (!DiscordIPC.isReady()) return
        if (!forceUpdate && ticks < config.updateIntervalSeconds * 20) return
        ticks = 0
        forceUpdate = false
        updatePresence(mc)
    }

    private fun updatePresence(mc: Minecraft) {
        val snap = SnapshotCollector.collect(mc)
        lastSnapshot = snap

        if (snap.worldKey != lastWorldKey) {
            lastWorldKey = snap.worldKey
            if (config.resetTimerOnWorldChange && snap.inWorld) startTime = Instant.now().epochSecond
        }

        if (!config.showInMenu && !snap.inWorld) {
            DiscordIPC.clearActivity()
            return
        }

        val rpc = PresenceBuilder.build(snap, config, startTime)
        DiscordIPC.setActivity(rpc)
        Log.debug("RPC updated: ${rpc.toJson()}")
    }
}
