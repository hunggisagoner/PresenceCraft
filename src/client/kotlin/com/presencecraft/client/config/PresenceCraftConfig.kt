package com.presencecraft.client.config

import hunggisagoner.discordipc.ActivityType
import hunggisagoner.discordipc.StatusDisplayType

enum class AvatarStyle(val path: String) { HELM("helm"), AVATAR("avatar"), BUST("bust") }

class PresenceCraftConfig {

    // ---- Main -------------------------------------------------------------
    var enableRPC: Boolean = true
    var activityType: ActivityType = ActivityType.PLAYING
    var statusDisplayType: StatusDisplayType = StatusDisplayType.NAME
    var showElapsedTime: Boolean = true
    var resetTimerOnWorldChange: Boolean = false

    /** Use the Minecraft language for the text sent to Discord (off = always English). */
    var useGameLanguage: Boolean = true

    /** Off = nothing is shown on your Discord profile while you are on the main menu. */
    var showInMenu: Boolean = true

    var updateIntervalSeconds: Int = 10

    // ---- Privacy ----------------------------------------------------------
    var privacyMode: Boolean = false

    /** Text shown as details while privacy mode is on (templates allowed). Empty = default. */
    var privacyDetails: String = ""

    var showServerIP: Boolean = false

    var showPlayerFace: Boolean = true

    var showCoordinates: Boolean = false

    var serverBlacklist: MutableList<String> = mutableListOf()

    // ---- Display ----------------------------------------------------------
    var showMinecraftVersion: Boolean = true

    var showDimension: Boolean = true

    var showSurvivalDay: Boolean = true

    var showBiome: Boolean = false

    var showHealth: Boolean = false

    var showHeldItem: Boolean = false

    var showModCount: Boolean = false

    /** Optional https image URLs for the large image (leave empty to use the app icon). */
    var overworldImageUrl: String = ""

    var netherImageUrl: String = ""

    var endImageUrl: String = ""

    var showGamemode: Boolean = false

    var showTimeOfDay: Boolean = false

    var showWeather: Boolean = false

    var showXpLevel: Boolean = false

    var showPing: Boolean = false

    var stateSeparator: String = " • "

    var avatarStyle: AvatarStyle = AvatarStyle.HELM

    /** https URL with {username}; empty = minotar. */
    var avatarUrlTemplate: String = ""

    var largeImageText: String = ""

    var smallImageText: String = "{username}"

    var afkText: String = ""

    var showAfkStatus: Boolean = true

    var afkTimeoutMinutes: Int = 5

    // ---- Templates & buttons ---------------------------------------------
    var useCustomTemplates: Boolean = false

    var customDetails: String = "{mode} - {dimension}"

    var customState: String = "Day {day} | {biome}"

    var customMenuDetails: String = "{mode}"

    var customMenuState: String = ""

    /** Empty = use the general details/state template above. */
    var customSingleplayerDetails: String = ""

    var customSingleplayerState: String = ""

    var customMultiplayerDetails: String = ""

    var customMultiplayerState: String = ""

    /** When not empty (and custom templates are on) the state line cycles through these. */
    var rotatingStates: MutableList<String> = mutableListOf()

    var rotateSeconds: Int = 15

    var button1Label: String = ""

    var button1Url: String = ""

    var button2Label: String = ""

    var button2Url: String = ""

    // ---- Texts (empty = localised default) ------------------------------
    var textBrowsingMenus: String = ""

    var textGamePaused: String = ""

    var textSurviving: String = ""

    // ---- Advanced ---------------------------------------------------------
    var chatPrefix: String = "[PresenceCraft]"

    var debugLogging: Boolean = false

    fun validatePostLoad() {
        if (updateIntervalSeconds < 5) updateIntervalSeconds = 5
        if (afkTimeoutMinutes < 1) afkTimeoutMinutes = 1
        if (rotateSeconds < 5) rotateSeconds = 5
        if (chatPrefix.isBlank()) chatPrefix = "[PresenceCraft]"
        button1Label = button1Label.trim(); button2Label = button2Label.trim()
        button1Url = button1Url.trim(); button2Url = button2Url.trim()
    }
}
