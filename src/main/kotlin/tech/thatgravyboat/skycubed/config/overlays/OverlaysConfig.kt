package tech.thatgravyboat.skycubed.config.overlays

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import tech.thatgravyboat.skycubed.config.overlays.OverlaysConfig.baseTranslation

object OverlaysConfig : CategoryKt("overlays") {
    override val name: TranslatableValue = Translated("skycubed.config.overlays")
    override val baseTranslation: String = name.translation

    init {
        category(OverlayPositions)

        obj("info", InfoHudOverlayConfig) { translation = "${baseTranslation}.info" }
        obj("rpg", RpgOverlayConfig) { translation = "${baseTranslation}.rpg" }
        obj("text", TextOverlaysConfig) { translation = "${baseTranslation}.text" }
        obj("tablist", TabListOverlayConfig) { translation = "${baseTranslation}.tablist" }
        obj("sack", SackOverlayConfig) { translation = "${baseTranslation}.sacks" }
        obj("attribute", AttributeOverlayConfig) { translation = "${baseTranslation}.attributes" }
        obj("powerOrb", PowerOrbOverlayConfig) { translation = "${baseTranslation}.power_orb" }
        obj("trophyFish", TrophyFishOverlayConfig) { translation = "${baseTranslation}.trophy_fish" }
        obj("map", MapOverlayConfig) { translation = "${baseTranslation}.map" }
        obj("dungeonmap", DungeonMapOverlayConfig) { translation = "${baseTranslation}.dungeonmap" }
        obj("pickupLog", PickupLogOverlayConfig) { translation = "${baseTranslation}.pickuplog" }
        obj("commissions", CommissionOverlayConfig) { translation = "${baseTranslation}.commissions" }
        obj("npc", NpcOverlayConfig) { translation = "${baseTranslation}.npc" }
        obj("bossbar", BossbarOverlayConfig) { translation = "${baseTranslation}.bossbar" }
        obj("itemtext", ItemTextOverlayConfig) { translation = "${baseTranslation}.itemtext" }
    }

    var coldOverlay by int(80) {
        translation = "cold_overlay"
        range = 0..99
    }

    var movableHotbar by boolean(false) {
        translation = "movable_hotbar"
    }

    var windOverlay by boolean(false) {
        translation = "wind_overlay"
    }
}

enum class HealthDisplay : Translatable {
    DISABLED,
    NORMAL,
    EFFECTIVE;

    override fun getTranslationKey(): String = "${baseTranslation}.health.${name.lowercase()}"
}

enum class PlayerDisplay : Translatable {
    DISABLED,
    ARMORED,
    UNARMORED,
    ;

    override fun getTranslationKey(): String = "${baseTranslation}.rpg.player_display.${name.lowercase()}"
}
