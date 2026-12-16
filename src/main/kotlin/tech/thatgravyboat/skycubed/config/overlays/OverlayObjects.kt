package tech.thatgravyboat.skycubed.config.overlays

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import com.teamresourceful.resourcefulconfigkt.api.ConfigDelegateProvider
import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import com.teamresourceful.resourcefulconfigkt.api.ObservableEntry
import com.teamresourceful.resourcefulconfigkt.api.RConfigKtEntry
import me.owdding.lib.displays.Alignment
import net.minecraft.util.ARGB
import tech.thatgravyboat.skycubed.features.dungeonmap.DungeonDoorType
import tech.thatgravyboat.skycubed.features.dungeonmap.DungeonRoomType
import tech.thatgravyboat.skycubed.features.info.InfoLocation
import tech.thatgravyboat.skycubed.features.info.InfoProvider
import tech.thatgravyboat.skycubed.features.map.screen.MapShape
import tech.thatgravyboat.skycubed.features.overlays.AttributeOverlay.AttributeElements
import tech.thatgravyboat.skycubed.features.overlays.map.MinimapOverlay
import tech.thatgravyboat.skycubed.features.overlays.pickuplog.PickUpLogComponents
import tech.thatgravyboat.skycubed.features.tablist.CompactTablist
import tech.thatgravyboat.skycubed.features.tablist.CompactTablistSorting
import tech.thatgravyboat.skycubed.utils.OverlayBackgroundConfig

// This is because we need to use the property delegate in the init block
private val EMPTY_PROPERTY = object {}

open class OverlayConfig(private val title: String) : ObjectKt(), Translatable {

    override fun getTranslationKey(): String = title
}

object InfoHudOverlayConfig : OverlayConfig("Edit Info Hud Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.info"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var enabledLocations by select(*InfoLocation.entries.toTypedArray()) {
        translation = "enabled_positions"
    }

    var formatting by enum(InfoProvider.Companion.InfoFormatting.LONG) {
        translation = "formatting"
    }

    var showWeatherInLocation by boolean(true) {
        translation = "weather_in_location"
    }
}

object RpgOverlayConfig : OverlayConfig("Edit RPG Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.rpg"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var skyblockLevel by boolean(false) {
        translation = "skyblock_level"
    }

    var playerDisplay by enum(PlayerDisplay.DISABLED) {
        translation = "player_display"
    }
}

object TextOverlaysConfig : OverlayConfig("Edit Text Overlays") {
    override val baseTranslation: String = "skycubed.config.overlays"

    var healthDisplay by enum<HealthDisplay>(HealthDisplay.NORMAL) {
        translation = "health_display"
    }

    var manaEnabled by boolean(true) {
        translation = "mana_enabled"
    }

    var defenseEnabled by boolean(false) {
        translation = "defense_enabled"
    }

    var speedEnabled by boolean(false) {
        translation = "speed_enabled"
    }

    var vitalityEnabled by boolean(false) {
        translation = "vitality_enabled"
    }

    var airEnabled by boolean(false) {
        translation = "air_enabled"
    }

    var showAirWhenFull by boolean(false) {
        translation = "show_air_when_full"
    }
}

object SackOverlayConfig : OverlayConfig("Edit Sack Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.sacks"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var background by enum(OverlayBackgroundConfig.TRANSLUCENT) {
        translation = "background"
    }

    var sackItems by strings {
        condition = { false }
    }
}

object AttributeOverlayConfig : OverlayConfig("Edit Attribute Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.attributes"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var background by enum(OverlayBackgroundConfig.TRANSLUCENT) {
        translation = "background"
    }

    var elements by draggable(*AttributeElements.DEFAULT.toTypedArray()) {
        translation = "elements"
    }

    var attributes by strings {
        condition = { false }
    }
}

object PowerOrbOverlayConfig : OverlayConfig("Edit Power Orb Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.power_orb"

    var enabled by boolean(false) {
        translation = "enabled"
    }

    var background by enum(OverlayBackgroundConfig.TRANSLUCENT) {
        translation = "background"
    }

    var spinningItem by boolean(true) {
        translation = "spinning_item"
    }

    var nameAndRange by boolean(true) {
        translation = "name_and_range"
    }

    var arrow by boolean(true) {
        translation = "arrow"
    }
}

object TrophyFishOverlayConfig : OverlayConfig("Edit Trophy Fish Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.trophy_fish"

    var enabled by boolean(false) {
        translation = "enabled"
    }

    var background by enum(OverlayBackgroundConfig.TRANSLUCENT) {
        translation = "background"
    }

    var showNumbers by boolean(true) {
        translation = "show_numbers"
    }

    var showTotal by boolean(true) {
        translation = "show_total"
    }

    var hideUnlocked by boolean(false) {
        translation = "hide_unlocked"
    }

}

object TabListOverlayConfig : OverlayConfig("Edit Tab List Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.tablist"

    var enabled by boolean(true) {
        translation = "enabled"
    }.update()

    var sorting by enum(CompactTablistSorting.NORMAL) {
        translation = "sorting"
    }.update()

    var backgroundColor by color(0xC0000000u.toInt()) {
        translation = "background_color"
        allowAlpha = true
    }.update()

    var minColumns by int(3) {
        translation = "min_columns"
        range = 1..9
        slider = true
    }.update()

    var maxColumns by int(5) {
        translation = "max_columns"
        range = 1..9
        slider = true
    }.update()

    var targetColumnSize by int(20) {
        translation = "target_column_size"
        range = 1..30
    }.update()

    var margin by int(3) {
        translation = "margin"
    }.update()

    var sectionBackground by boolean(false) {
        translation = "section_background"
    }.update()

    var columnColor by color(0x66191919u.toInt()) {
        translation = "column_color"
        allowAlpha = true
    }.update()

    var widgetColor by color(0x602D2D2Du.toInt()) {
        translation = "widget_color"
        allowAlpha = true
    }.update()

    private fun <T> ConfigDelegateProvider<RConfigKtEntry<T>>.update() = ObservableEntry(this) { _, _ -> CompactTablist.update() }
}

object MapOverlayConfig : OverlayConfig("Edit Map Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.map"

    var enabled by boolean(false) {
        translation = "enabled"
    }

    var rotateAroundPlayer by boolean(false) {
        translation = "rotate"
    }

    var mapShape by observable(
        enum(MapShape.SQUARE) {
            translation = "shape"
        },
    ) { _, _ ->
        MinimapOverlay.updateDisplay()
    }

}

object DungeonMapOverlayConfig : OverlayConfig("Edit Dungeon Map Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.dungeonmap"

    var enabled by boolean(false) {
        translation = "enabled"
    }

    init {
        separator {
            title = "room_colors"
            description = "room_colors.desc"
        }

        for (type in DungeonRoomType.entries) {
            val id = type.name.lowercase()
            observable(
                color("${id}_room", ARGB.opaque(type.defaultDisplayColor)) {
                    presets = DungeonRoomType.DEFAULT_ROOM_COLORS
                    name = Translated("room_colors.$id")
                },
            ) { _, new ->
                type.displayColor = new
            }.provideDelegate(this, ::EMPTY_PROPERTY)
        }

        separator {
            title = "door_colors"
            description = "door_colors.desc"
        }

        for (type in DungeonDoorType.entries) {
            val id = type.name.lowercase()
            observable(
                color("${id}_door", ARGB.opaque(type.defaultDisplayColor)) {
                    presets = DungeonRoomType.DEFAULT_ROOM_COLORS
                    name = Translated("door_colors.$id")
                },
            ) { _, new ->
                type.displayColor = new
            }.provideDelegate(this, ::EMPTY_PROPERTY)
        }
    }
}

object PickupLogOverlayConfig : OverlayConfig("Edit Pickup Log Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.pickuplog"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var compact by boolean(true) {
        translation = "compact"
    }

    var time by int(5) {
        translation = "time"
        range = 1..60
        slider = true
    }

    var sackItems by boolean(false) {
        translation = "sack_items"
    }

    var appearance by draggable<PickUpLogComponents>(*PickUpLogComponents.entries.toTypedArray()) {
        translation = "appearance"
    }
}

object CommissionOverlayConfig : OverlayConfig("Edit Commissions Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.commissions"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var title by boolean(false) {
        translation = "title"
    }

    var format by boolean(true) {
        translation = "format"
    }

    var background by enum(OverlayBackgroundConfig.TRANSLUCENT) {
        translation = "background"
    }
}

object NpcOverlayConfig : OverlayConfig("Edit NPC Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.npc"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var messageWordsPerMinute by int(180) {
        translation = "message_words_per_minute"
    }

    var minimumDurationPerMessage by float(0.75f) {
        translation = "message_minimum_duration"
    }

    var durationForActionMessage by float(10f) {
        translation = "duration_for_action_message"
    }

    var hideChatMessage by boolean(true) {
        translation = "hide_chat_message"
    }

    var hideSelectAnOptionMessage by boolean(false) {
        translation = "hide_select_an_option_message"
    }
}

object BossbarOverlayConfig : OverlayConfig("Vanilla Bossbar Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.bossbar"

    var removeWhenFull by boolean(false) {
        translation = "remove_bar_when_full"
    }

    var removeBarWhenObjective by boolean(false) {
        translation = "remove_bar_when_objective"
    }
}

object ItemTextOverlayConfig : OverlayConfig("Vanilla Item Text Overlay") {
    override val baseTranslation: String = "skycubed.config.overlays.itemtext"

    var moveable by boolean(false) {
        translation = "moveable"
    }

    var hidden by boolean(false) {
        translation = "hidden"
    }

    var alignment by enum(Alignment.CENTER) {
        translation = "alignment"
    }

    var color by color(0) {
        translation = "background_color"
        allowAlpha = true
    }

    var radius by int(0) {
        translation = "radius"
        range = 0..100
        slider = true
    }
}
