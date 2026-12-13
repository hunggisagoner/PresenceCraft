package com.presencecraft.client.gui

import com.google.gson.JsonObject
import com.presencecraft.client.DiscordManager
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import java.util.Locale

class DiscordCardPreviewScreen(private val parent: Screen) : Screen(Component.literal("Discord Presence Preview")) {
    override fun init() {
        addRenderableWidget(
            Button.builder(Component.literal("Back to settings")) { Minecraft.getInstance().setScreen(parent) }
                .bounds(width / 2 - 70, height - 34, 140, 20)
                .build()
        )
    }

    override fun render(gui: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        gui.fill(0, 0, width, height, 0xFF15171A.toInt())
        gui.drawCenteredString(font, title, width / 2, 26, 0xFFFFFFFF.toInt())
        gui.drawCenteredString(
            font,
            Component.literal("Preview of the activity PresenceCraft builds for Discord"),
            width / 2,
            43,
            0xFFB9BBBE.toInt()
        )

        val activity = DiscordManager.previewActivity()
        val cardWidth = (width - 32).coerceAtMost(360)
        val cardHeight = (cardWidth * 0.37f).toInt().coerceAtLeast(104)
        val left = (width - cardWidth) / 2
        val top = (height - cardHeight) / 2
        val right = left + cardWidth
        val bottom = top + cardHeight

        roundedCard(gui, left, top, right, bottom, 0xFF1E2230.toInt())
        val activityType = DiscordManager.config.activityType.name.lowercase().replaceFirstChar { it.uppercase() }
        gui.drawString(font, activityType, left + 10, top + 8, 0xFFB9BBBE.toInt())
        gui.drawString(font, "•••", right - 25, top + 8, 0xFFB9BBBE.toInt())

        val imageX = left + 10
        val imageY = top + 28
        gui.pose().pushMatrix()
        gui.pose().translate(imageX.toFloat(), imageY.toFloat())
        gui.pose().scale(3f, 3f)
        gui.renderItem(ItemStack(Items.GRASS_BLOCK), 0, 0)
        gui.pose().popMatrix()

        val textX = left + 70
        val textWidth = cardWidth - 82
        val state = activity.text("state")
        val details = activity.text("details")
        gui.drawString(font, Component.literal("Minecraft").withStyle(ChatFormatting.BOLD), textX, top + 29, 0xFFFFFFFF.toInt())
        var nextTextY = top + 45
        if (details.isNotBlank()) {
            gui.drawString(font, fit(details, textWidth), textX, nextTextY, 0xFFFFFFFF.toInt())
            nextTextY += 15
        }
        if (state.isNotBlank()) {
            gui.drawString(font, fit(state, textWidth), textX, nextTextY, 0xFFB9BBBE.toInt())
            nextTextY += 15
        }

        if (activity.has("timestamps")) {
            val elapsed = activity.elapsedTime()
            if (elapsed.isNotBlank()) {
                drawController(gui, textX, nextTextY + 1, 0xFF43B581.toInt(), 0xFF1E2230.toInt())
                gui.drawString(font, elapsed, textX + 19, nextTextY, 0xFF43B581.toInt())
            }
        }

        val status = if (DiscordManager.isConnected) "Discord connected" else "Preview only — Discord is not connected"
        gui.drawCenteredString(font, Component.literal(status), width / 2, bottom + 12, 0xFFB9BBBE.toInt())
        super.render(gui, mouseX, mouseY, delta)
    }

    override fun onClose() {
        Minecraft.getInstance().setScreen(parent)
    }

    private fun fit(value: String, maxWidth: Int): String {
        var result = value
        while (result.isNotEmpty() && font.width(result) > maxWidth) result = result.dropLast(1)
        return if (result.length < value.length) "${result.trimEnd()}…" else result
    }

    private fun roundedCard(gui: GuiGraphics, left: Int, top: Int, right: Int, bottom: Int, color: Int) {
        gui.fill(left + 4, top, right - 4, bottom, color)
        gui.fill(left + 2, top + 2, right - 2, bottom - 2, color)
        gui.fill(left, top + 4, right, bottom - 4, color)
    }

    private fun drawController(gui: GuiGraphics, x: Int, y: Int, color: Int, cutout: Int) {
        gui.fill(x + 3, y, x + 12, y + 5, color)
        gui.fill(x + 1, y + 2, x + 4, y + 7, color)
        gui.fill(x + 11, y + 2, x + 14, y + 7, color)
        gui.fill(x + 3, y + 4, x + 12, y + 6, color)
        gui.fill(x + 4, y + 1, x + 5, y + 4, cutout)
        gui.fill(x + 3, y + 2, x + 6, y + 3, cutout)
        gui.fill(x + 10, y + 2, x + 11, y + 3, cutout)
        gui.fill(x + 12, y + 3, x + 13, y + 4, cutout)
    }

    private fun JsonObject.text(name: String): String = get(name)?.takeUnless { it.isJsonNull }?.asString.orEmpty()

    private fun JsonObject.elapsedTime(): String {
        val start = getAsJsonObject("timestamps")?.get("start")?.takeUnless { it.isJsonNull }?.asLong ?: return ""
        val seconds = (System.currentTimeMillis() / 1000L - start).coerceAtLeast(0)
        return "Elapsed: ${String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)}"
    }
}