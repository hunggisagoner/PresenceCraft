package com.presencecraft.client.presence

import com.presencecraft.client.Tr
import com.presencecraft.client.config.AvatarStyle
import com.presencecraft.client.config.PresenceCraftConfig
import hunggisagoner.discordipc.RichPresence

/** Pure function from game state + config to a rich presence payload. */
object PresenceBuilder {

    fun isBlacklisted(cfg: PresenceCraftConfig, ip: String?): Boolean {
        if (ip == null) return false
        val lower = ip.lowercase()
        return cfg.serverBlacklist.any { it.isNotBlank() && lower.contains(it.trim().lowercase()) }
    }

    private fun pick(custom: String, fallback: String) = if (custom.isBlank()) fallback else custom

    fun build(s: GameSnapshot, cfg: PresenceCraftConfig, startEpoch: Long): RichPresence {
        val rpc = RichPresence()
        rpc.setType(cfg.activityType)
        rpc.setStatusDisplayType(cfg.statusDisplayType)
        if (cfg.showElapsedTime) rpc.setStart(startEpoch)

        val hidden = cfg.privacyMode || isBlacklisted(cfg, s.serverIp)
        val showIp = cfg.showServerIP && !hidden
        val values = Template.values(s, showIp, cfg.showCoordinates && !hidden)

        // ---- text ----
        var details: String
        var state: String

        if (cfg.privacyMode) {
            details = if (cfg.privacyDetails.isNotBlank()) Template.render(cfg.privacyDetails, values)
            else if (s.inWorld) Tr.t("presencecraft.text.playing") else Tr.t("presencecraft.mode.menu")
            state = ""
        } else if (cfg.useCustomTemplates) {
            val (d, st) = when {
                !s.inWorld -> cfg.customMenuDetails to cfg.customMenuState
                s.mode == PlayMode.SINGLEPLAYER -> pick(cfg.customSingleplayerDetails, cfg.customDetails) to
                    pick(cfg.customSingleplayerState, cfg.customState)
                else -> pick(cfg.customMultiplayerDetails, cfg.customDetails) to
                    pick(cfg.customMultiplayerState, cfg.customState)
            }
            details = Template.render(d, values)
            state = Template.render(st, values)
            val rot = cfg.rotatingStates.filter { it.isNotBlank() }
            if (rot.isNotEmpty() && s.inWorld) {
                val idx = ((System.currentTimeMillis() / 1000L) / cfg.rotateSeconds.coerceAtLeast(5) % rot.size).toInt()
                state = Template.render(rot[idx], values)
            }
        } else {
            details = if (hidden && s.isRemoteServer) Tr.t("presencecraft.mode.private") else s.mode.label
            state = defaultState(s, cfg, showIp, hidden, values)
        }
        if (s.afk && s.inWorld && !s.inScreen) {
            val afkText = pick(cfg.afkText, Tr.t("presencecraft.text.afk"))
            state = if (state.isEmpty()) afkText else "$afkText - $state"
        }

        rpc.setDetails(details)
        rpc.setState(state)

        // ---- images ----
        val dim = if (cfg.showDimension && !hidden) s.dimension else Dim.OVERWORLD
        val hover = if (cfg.largeImageText.isNotBlank()) Template.render(cfg.largeImageText, values) else buildString {
            append(if (cfg.showMinecraftVersion) "Minecraft ${s.mcVersion}" else "Minecraft")
            if (cfg.showDimension && !hidden && s.inWorld && s.dimensionName.isNotEmpty()) append(" - ${s.dimensionName}")
            if (cfg.showModCount && !cfg.privacyMode) append(" (${Tr.t("presencecraft.text.mods", s.modCount)})")
        }
        // The official Minecraft application id has no custom asset keys, so only a user-supplied
        // https URL is used as the large image; otherwise Discord shows the app's own icon.
        val largeUrl = when (dim) {
            Dim.NETHER -> cfg.netherImageUrl
            Dim.END -> cfg.endImageUrl
            else -> cfg.overworldImageUrl
        }.trim()
        if (largeUrl.startsWith("https://")) rpc.setLargeImage(largeUrl, hover)

        if (cfg.showPlayerFace && !cfg.privacyMode) {
            val url = if (cfg.avatarUrlTemplate.trim().startsWith("https://"))
                cfg.avatarUrlTemplate.trim().replace("{username}", s.username)
            else "https://minotar.net/${cfg.avatarStyle.path}/${s.username}/128.png"
            val smallText = Template.render(cfg.smallImageText, values).ifEmpty { s.username }
            rpc.setSmallImage(url, smallText)
        }

        // ---- link buttons ----
        if (!cfg.privacyMode) {
            addButton(rpc, Template.render(cfg.button1Label, values), Template.render(cfg.button1Url, values))
            addButton(rpc, Template.render(cfg.button2Label, values), Template.render(cfg.button2Url, values))
        }
        return rpc
    }

    private fun defaultState(
        s: GameSnapshot, cfg: PresenceCraftConfig, showIp: Boolean, hidden: Boolean, values: Map<String, String>
    ): String {
        val browsing = pick(cfg.textBrowsingMenus, Tr.t("presencecraft.text.browsing"))
        if (!s.inWorld) return browsing
        if (s.inScreen) return if (s.paused) pick(cfg.textGamePaused, Tr.t("presencecraft.text.paused")) else browsing

        val parts = mutableListOf<String>()
        if (s.serverIp != null) {
            if (showIp) parts += Tr.t("presencecraft.text.on_server", s.serverIp.lowercase())
        } else if (cfg.showSurvivalDay) {
            parts += if (cfg.textSurviving.isNotBlank()) Template.render(cfg.textSurviving, values)
            else Tr.t("presencecraft.text.surviving", s.day)
        }
        if (!hidden) {
            if (cfg.showGamemode && s.gameMode.isNotEmpty()) parts += Template.gameModeLabel(s.gameMode)
            if (cfg.showBiome && s.biome.isNotEmpty()) parts += s.biome
            if (cfg.showTimeOfDay) parts += Template.gameClock(s.dayTicks)
            if (cfg.showWeather) parts += Template.weatherLabel(s.weather)
            if (cfg.showHealth && s.maxHealth > 0) parts += Tr.t("presencecraft.text.hp", s.health.toInt(), s.maxHealth.toInt())
            if (cfg.showXpLevel) parts += Tr.t("presencecraft.text.xp", s.xpLevel)
            if (cfg.showPing && s.ping >= 0) parts += Tr.t("presencecraft.text.ping", s.ping)
            if (cfg.showHeldItem && s.heldItem.isNotEmpty()) parts += Tr.t("presencecraft.text.holding", s.heldItem)
            if (cfg.showCoordinates) parts += "${s.x}, ${s.y}, ${s.z}"
        }
        return parts.joinToString(cfg.stateSeparator)
    }

    private fun addButton(rpc: RichPresence, label: String, url: String) {
        if (label.isBlank() || !(url.startsWith("https://") || url.startsWith("http://"))) return
        rpc.addButton(label, url)
    }
}
