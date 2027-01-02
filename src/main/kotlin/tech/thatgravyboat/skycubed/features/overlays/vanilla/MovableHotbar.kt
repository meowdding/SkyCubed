package tech.thatgravyboat.skycubed.features.overlays.vanilla

import me.owdding.lib.overlays.ConfigPosition
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skycubed.config.overlays.OverlayPositions
import tech.thatgravyboat.skycubed.config.overlays.OverlaysConfig
import tech.thatgravyboat.skycubed.utils.BackgroundLessSkyCubedOverlay
import tech.thatgravyboat.skycubed.utils.RegisterOverlay

@RegisterOverlay
object MovableHotbar : BackgroundLessSkyCubedOverlay {
    override val name: Component = Text.of("Moveable Hotbar")
    override val enabled: Boolean get() = OverlaysConfig.movableHotbar && LocationAPI.isOnSkyBlock
    override val position: ConfigPosition = OverlayPositions.hotbar
    override val actualBounds: Pair<Int, Int> = 182 to 22

    /**
     * Handling happens in [tech.thatgravyboat.skycubed.mixins.HudMixin]
     */
    override fun extractWithBackground(graphics: GuiGraphicsExtractor/*, mouseX, mouseY*/) {
    }

}
