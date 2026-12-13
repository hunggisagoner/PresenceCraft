package com.presencecraft.client.config

import com.google.gson.GsonBuilder
import com.presencecraft.client.Log
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files

object PresenceCraftConfigStore {
    private val configPath = FabricLoader.getInstance().configDir.resolve("presencecraft.json")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    val config: PresenceCraftConfig by lazy(::load)

    fun save(config: PresenceCraftConfig) {
        try {
            Files.createDirectories(configPath.parent)
            Files.newBufferedWriter(configPath).use { writer -> gson.toJson(config, writer) }
        } catch (exception: Exception) {
            Log.warn("Could not save PresenceCraft configuration", exception)
        }
    }

    private fun load(): PresenceCraftConfig {
        if (!Files.exists(configPath)) return PresenceCraftConfig()
        return try {
            Files.newBufferedReader(configPath).use { reader ->
                (gson.fromJson(reader, PresenceCraftConfig::class.java) ?: PresenceCraftConfig()).also {
                    it.validatePostLoad()
                }
            }
        } catch (exception: Exception) {
            Log.warn("Could not load PresenceCraft configuration; using defaults", exception)
            PresenceCraftConfig()
        }
    }
}