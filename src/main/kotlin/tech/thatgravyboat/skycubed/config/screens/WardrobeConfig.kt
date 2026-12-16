package tech.thatgravyboat.skycubed.config.screens

import tech.thatgravyboat.skycubed.config.overlays.OverlayConfig
import tech.thatgravyboat.skycubed.features.equipment.wardobe.WardrobeScreen

object WardrobeConfig : OverlayConfig("Edit Wardrobe Config") {
    override val baseTranslation: String = "skycubed.config.screens.wardrobe"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var textured by boolean("textures", false) {
        translation = "textures"
    }

    var tooltipType by enum(WardrobeScreen.WardrobeTooltipType.MINIMAL) {
        translation = "tooltip_type"
    }
}
