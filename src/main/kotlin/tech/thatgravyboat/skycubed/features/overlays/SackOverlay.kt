package tech.thatgravyboat.skycubed.features.overlays

import earth.terrarium.olympus.client.ui.context.ContextMenu
import me.owdding.lib.builder.DisplayFactory
import me.owdding.lib.displays.Alignment
import me.owdding.lib.displays.Displays
import me.owdding.lib.overlays.ConfigPosition
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.profile.items.sacks.SacksAPI
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.extentions.nextCycling
import tech.thatgravyboat.skyblockapi.utils.extentions.toFormattedString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import tech.thatgravyboat.skycubed.api.repo.SackCodecs
import tech.thatgravyboat.skycubed.config.overlays.OverlayPositions
import tech.thatgravyboat.skycubed.config.overlays.SackOverlayConfig
import tech.thatgravyboat.skycubed.features.screens.SackHudEditScreen
import tech.thatgravyboat.skycubed.utils.CachedValue
import tech.thatgravyboat.skycubed.utils.OverlayBackgroundConfig
import tech.thatgravyboat.skycubed.utils.RegisterOverlay
import tech.thatgravyboat.skycubed.utils.SkyCubedOverlay
import tech.thatgravyboat.skycubed.utils.invalidateCache
import kotlin.time.Duration.Companion.seconds

@RegisterOverlay
object SackOverlay : SkyCubedOverlay {

    override val name: Component = Text.of("Sack Overlay")
    override val position: ConfigPosition get() = OverlayPositions.sack
    override val actualBounds get() = display.getWidth() to display.getHeight()
    override val enabled: Boolean get() = LocationAPI.isOnSkyBlock && SackOverlayConfig.enabled && SackOverlayConfig.sackItems.isNotEmpty()
    override val background: OverlayBackgroundConfig get() = SackOverlayConfig.background

    private val display by CachedValue(1.seconds) {
        if (SackOverlayConfig.sackItems.isEmpty()) return@CachedValue Displays.empty(0, 0)

        DisplayFactory.vertical {
            SackOverlayConfig.sackItems.forEach { item ->
                val stack = SackCodecs.sackItems[item]?.create() ?: return@forEach
                val id = SkyBlockId.item(item)
                horizontal(5, Alignment.CENTER) {
                    display(Displays.item(stack))
                    string(stack.hoverName)

                    val sackItems = SacksAPI.items[id] ?: 0
                    string(Text.of("x${sackItems.toFormattedString()}") { color = TextColor.PINK })
                }
            }
        }
    }

    override fun extractWithBackground(graphics: GuiGraphicsExtractor/*, mouseX, mouseY*/) {
        display.extract(graphics)
    }

    override fun onRightClick() = ContextMenu.open {
        it.button(Text.of("Open Sack Edit Screen")) {
            McClient.setScreenAsync { SackHudEditScreen() }
        }
        val text = when (SackOverlayConfig.background) {
            OverlayBackgroundConfig.TEXTURED -> "Textured Background"
            OverlayBackgroundConfig.TRANSLUCENT -> "Translucent Background"
            OverlayBackgroundConfig.NO_BACKGROUND -> "No Background"
        }
        it.button(Text.of(text)) {
            SackOverlayConfig.background = SackOverlayConfig.background.nextCycling()
            this::display.invalidateCache()
        }
        it.divider()
        it.dangerButton(Text.of("Reset Position")) {
            position.resetPosition()
        }
    }
}
