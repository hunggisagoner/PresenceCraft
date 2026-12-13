package com.presencecraft.client.config

import com.presencecraft.client.DiscordManager
import com.presencecraft.client.gui.DiscordCardPreviewScreen
import dev.isxander.yacl3.api.Binding
import dev.isxander.yacl3.api.ButtonOption
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.ListOption
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.StateManager
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder
import dev.isxander.yacl3.api.controller.StringControllerBuilder
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import hunggisagoner.discordipc.ActivityType
import hunggisagoner.discordipc.StatusDisplayType
import net.minecraft.client.Minecraft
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
        main.option(
            ButtonOption.createBuilder()
                .name(Component.literal("Preview Discord Card"))
                .description(OptionDescription.of(Component.literal("Preview the activity generated from your current game and settings.")))
                .action { yaclScreen, _ ->
                    Minecraft.getInstance().setScreen(DiscordCardPreviewScreen(yaclScreen))
                }
                .build()
        )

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

    private fun description(key: String) = OptionDescription.of(Component.translatable("$key.@Tooltip"))

    private fun booleanOption(config: PresenceCraftConfig, field: Field, key: String): Option<Boolean> =
        Option.createBuilder<Boolean>()
            .name(Component.translatable(key))
            .description(description(key))
            .stateManager(instantState(config, field, field.get(config) as Boolean))
            .controller(TickBoxControllerBuilder::create)
            .build()

    private fun integerOption(config: PresenceCraftConfig, field: Field, key: String): Option<Int> {
        val range = when (field.name) {
            "updateIntervalSeconds" -> 5..60
            "afkTimeoutMinutes" -> 1..60
            "rotateSeconds" -> 5..120
            else -> error("No slider range for PresenceCraft setting '${field.name}'")
        }
        return Option.createBuilder<Int>()
            .name(Component.translatable(key))
            .description(description(key))
            .stateManager(instantState(config, field, field.get(config) as Int))
            .controller { option -> IntegerSliderControllerBuilder.create(option).range(range.first, range.last).step(1) }
            .build()
    }

    private fun stringOption(config: PresenceCraftConfig, field: Field, key: String): Option<String> =
        Option.createBuilder<String>()
            .name(Component.translatable(key))
            .description(description(key))
            .stateManager(instantState(config, field, field.get(config) as String))
            .controller(StringControllerBuilder::create)
            .build()

    private fun <T> instantState(config: PresenceCraftConfig, field: Field, defaultValue: T): StateManager<T> =
        StateManager.createInstant(Binding.generic(defaultValue, { field.get(config) as T }, { field.set(config, it) }))

    private fun listOption(config: PresenceCraftConfig, field: Field, key: String): ListOption<String> =
        ListOption.createBuilder<String>()
            .name(Component.translatable(key))
            .description(description(key))
            .binding(
                field.get(config) as MutableList<String>,
                { field.get(config) as MutableList<String> },
                { field.set(config, it.toMutableList()) }
            )
            .controller(StringControllerBuilder::create)
            .initial("")
            .listener { _, values -> field.set(config, values.toMutableList()) }
            .build()

    private fun <T : Enum<T>> enumOption(
        config: PresenceCraftConfig,
        field: Field,
        key: String,
        enumClass: Class<T>
    ): Option<T> = Option.createBuilder<T>()
        .name(Component.translatable(key))
        .description(description(key))
        .stateManager(instantState(config, field, enumClass.cast(field.get(config))))
        .controller { option ->
            EnumControllerBuilder.create(option)
                .enumClass(enumClass)
                .valueFormatter { value -> Component.translatable("$key.${value.name}") }
        }
        .build()
}