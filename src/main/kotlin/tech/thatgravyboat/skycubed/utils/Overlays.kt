package tech.thatgravyboat.skycubed.utils

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import me.owdding.ktmodules.AutoCollect
import me.owdding.lib.overlays.Overlay
import net.minecraft.client.gui.GuiGraphicsExtractor
import tech.thatgravyboat.skyblockapi.platform.drawSprite
import tech.thatgravyboat.skyblockapi.utils.extentions.translated
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.overlays.OverlaysConfig

@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS)
@AutoCollect("RegisteredOverlays")
annotation class RegisterOverlay

interface SkyCubedOverlay : Overlay {
    override val modId: String get() = SkyCubed.MOD_ID
    val background: OverlayBackgroundConfig get() = OverlayBackgroundConfig.TEXTURED
    val actualBounds: Pair<Int, Int>
    override val bounds: Pair<Int, Int>
        get() {
            if (background == OverlayBackgroundConfig.NO_BACKGROUND) return actualBounds
            val [width, height] = actualBounds
            return (width + 8) to (height + 8)
        }

    override fun extract(graphics: GuiGraphicsExtractor/*, mouseX, mouseY, partialTicks*/) {
        val offset = when (background) {
            OverlayBackgroundConfig.TEXTURED -> {
                graphics.drawSprite(SkyCubedTextures.backgroundBox, 0, 0, bounds.first, bounds.second)
                4
            }

            OverlayBackgroundConfig.TRANSLUCENT -> {
                graphics.fill(0, 0, bounds.first, bounds.second, 0x50000000)
                4
            }

            OverlayBackgroundConfig.NO_BACKGROUND -> 0
        }

        graphics.translated(offset, offset) {
            val partialTick = graphics.partialTicks()
            val mouseX = graphics.mouseX()
            val mouseY = graphics.mouseY()
            
            extractWithBackground(graphics, mouseX - offset, mouseY - offset, partialTick)
        }
    }

    //~ if >=26.4 'extractWithBackground(graphics, mouseX, mouseY)' -> 'extractWithBackground(graphics)'
    fun extractWithBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) = extractWithBackground(graphics)

    //? if >= 26.4 {
    fun extractWithBackground(graphics: GuiGraphicsExtractor) = extract(graphics)
    //?} else {
    /*fun extractWithBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) = extract(graphics, mouseX, mouseY)
    *///?}
}

interface BackgroundLessSkyCubedOverlay : SkyCubedOverlay {
    override val bounds: Pair<Int, Int> get() = actualBounds
    override val background: OverlayBackgroundConfig get() = OverlayBackgroundConfig.NO_BACKGROUND
}

enum class OverlayBackgroundConfig : Translatable {
    TEXTURED,
    TRANSLUCENT,
    NO_BACKGROUND;

    override fun getTranslationKey(): String = "${OverlaysConfig.baseTranslation}.background.${this.name.lowercase()}"
}
