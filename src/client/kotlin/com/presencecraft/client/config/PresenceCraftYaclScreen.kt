package com.presencecraft.client.config

import com.presencecraft.client.DiscordManager
import dev.isxander.yacl.api.ConfigCategory
import dev.isxander.yacl.api.Option
import dev.isxander.yacl.api.YetAnotherConfigLib
import dev.isxander.yacl.gui.controllers.TickBoxController
import dev.isxander.yacl.gui.controllers.cycling.EnumController
import dev.isxander.yacl.gui.controllers.slider.IntegerSliderController
import dev.isxander.yacl.gui.controllers.string.StringController
import dev.isxander.yacl.api.ListOption
import hunggisagoner.discordipc.ActivityType
import hunggisagoner.discordipc.StatusDisplayType
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.lang.reflect.Field

object PresenceCraftYaclScreen {
    private const val OPTION_KEY_PREFIX = "text.autoconfig.presencecraft.option."
    private const val CATEGORY_KEY_PREFIX = "text.autoconfig.presencecraft.category."

    fun create(parent: Screen): Screen {
        val config = DiscordManager.config
        val main = category(config, "default", listOf(
            "enableRPC", "activityType", "statusDisplayType", "showElapsedTime", "resetTimerOnWorldChange",
            "useGameLanguage", "showInMenu", "updateIntervalSeconds"
        ))
        return YetAnotherConfigLib.createBuilder()
            .title(Component.translatable("text.autoconfig.presencecraft.title"))
            .category(main.build())
            .category(category(config, "privacy", listOf(
                "privacyMode", "privacyDetails", "showServerIP", "showPlayerFace", "showCoordinates", "serverBlacklist"
            )).build())
            .category(category(config, "display", listOf(
                "showMinecraftVersion", "showDimension", "showSurvivalDay", "showBiome", "showHealth", "showHeldItem",
                "showModCount", "overworldImageUrl", "netherImageUrl", "endImageUrl", "showGamemode", "showTimeOfDay",
                "showWeather", "showXpLevel", "showPing", "stateSeparator", "avatarStyle", "avatarUrlTemplate",
                "largeImageText", "smallImageText", "afkText", "showAfkStatus", "afkTimeoutMinutes"
            )).build())
            .category(category(config, "templates", listOf(
                "useCustomTemplates", "customDetails", "customState", "customMenuDetails", "customMenuState",
                "customSingleplayerDetails", "customSingleplayerState", "customMultiplayerDetails",
                "customMultiplayerState", "rotatingStates", "rotateSeconds", "button1Label", "button1Url",
                "button2Label", "button2Url"
            )).build())
            .category(category(config, "texts", listOf(
                "textBrowsingMenus", "textGamePaused", "textSurviving"
            )).build())
            .category(category(config, "advanced", listOf("chatPrefix", "debugLogging")).build())
            .save {
                config.validatePostLoad()
                PresenceCraftConfigStore.save(config)
                DiscordManager.requestUpdate()
            }
            .build()
            .generateScreen(parent)
    }

    private fun category(config: PresenceCraftConfig, name: String, fields: List<String>): ConfigCategory.Builder {
        val category = ConfigCategory.createBuilder()
            .name(Component.translatable(CATEGORY_KEY_PREFIX + name))
        fields.forEach {
            when (val option = option(config, it)) {
                is ListOption<*> -> category.group(option)
                else -> category.option(option)
            }
        }
        return category
    }

    private fun option(config: PresenceCraftConfig, name: String): Option<*> {
        val field = PresenceCraftConfig::class.java.getDeclaredField(name).apply { isAccessible = true }
        val labelKey = OPTION_KEY_PREFIX + name
        return when {
            field.type == Boolean::class.javaPrimitiveType -> booleanOption(config, field, labelKey)
            field.type == Int::class.javaPrimitiveType -> integerOption(config, field, labelKey)
            field.type == String::class.java -> stringOption(config, field, labelKey)
            java.util.List::class.java.isAssignableFrom(field.type) -> listOption(config, field, labelKey)
            field.type == ActivityType::class.java -> enumOption(config, field, labelKey, ActivityType::class.java)
            field.type == StatusDisplayType::class.java -> enumOption(config, field, labelKey, StatusDisplayType::class.java)
            field.type == AvatarStyle::class.java -> enumOption(config, field, labelKey, AvatarStyle::class.java)
            else -> error("No YACL option for PresenceCraft setting '$name'")
        }
    }

    private fun tooltip(key: String): Component = Component.translatable("$key.@Tooltip")

    private fun <T : Any> simple(
        config: PresenceCraftConfig,
        field: Field,
        key: String,
        type: Class<T>,
        value: T
    ): Option.Builder<T> = Option.createBuilder(type)
        .name(Component.translatable(key))
        .tooltip(tooltip(key))
        .binding(value, { field.get(config) as T }, { field.set(config, it) })
        .instant(true)

    private fun booleanOption(config: PresenceCraftConfig, field: Field, key: String): Option<Boolean> =
        simple(config, field, key, Boolean::class.javaObjectType, field.get(config) as Boolean)
            .controller { TickBoxController(it) }
            .build()

    private fun integerOption(config: PresenceCraftConfig, field: Field, key: String): Option<Int> {
        val range = when (field.name) {
            "updateIntervalSeconds" -> 5..60
            "afkTimeoutMinutes" -> 1..60
            "rotateSeconds" -> 5..120
            else -> error("No slider range for PresenceCraft setting '${field.name}'")
        }
        return simple(config, field, key, Int::class.javaObjectType, field.get(config) as Int)
            .controller { IntegerSliderController(it, range.first, range.last, 1) }
            .build()
    }

    private fun stringOption(config: PresenceCraftConfig, field: Field, key: String): Option<String> =
        simple(config, field, key, String::class.java, field.get(config) as String)
            .controller { StringController(it) }
            .build()

    private fun listOption(config: PresenceCraftConfig, field: Field, key: String): ListOption<String> =
        ListOption.createBuilder(String::class.java)
            .name(Component.translatable(key))
            .tooltip(tooltip(key))
            .binding(
                field.get(config) as MutableList<String>,
                { field.get(config) as MutableList<String> },
                { field.set(config, it.toMutableList()) }
            )
            .controller { StringController(it) }
            .initial("")
            .build()

    private fun <T : Enum<T>> enumOption(
        config: PresenceCraftConfig,
        field: Field,
        key: String,
        enumClass: Class<T>
    ): Option<T> = simple(config, field, key, enumClass, enumClass.cast(field.get(config)))
        .controller { option -> EnumController(option) { value: T -> Component.translatable("$key.${value.name}") } }
        .build()
}
