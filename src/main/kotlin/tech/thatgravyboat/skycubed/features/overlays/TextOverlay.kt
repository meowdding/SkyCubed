package tech.thatgravyboat.skycubed.features.overlays

import me.owdding.lib.extensions.round
import me.owdding.lib.overlays.ConfigPosition
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.ai.attributes.Attributes
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.api.profile.StatsAPI
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.platform.drawString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextProperties.width
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.overlays.HealthDisplay
import tech.thatgravyboat.skycubed.config.overlays.OverlayPositions
import tech.thatgravyboat.skycubed.config.overlays.TextOverlaysConfig
import kotlin.math.roundToInt
import me.owdding.lib.overlays.TextOverlay as MeowddingTextOverlay

class TextOverlay(
    override val name: Component,
    override val position: ConfigPosition,
    private val isEnabled: () -> Boolean,
    private val text: () -> Component,
) : MeowddingTextOverlay(SkyCubed.MOD_ID, name, position, isEnabled, text) {

    override val bounds: Pair<Int, Int> get() = text().width to 10
    override val enabled: Boolean get() = LocationAPI.isOnSkyBlock && this.isEnabled()

    //~ if >= 26.4 ', mouseX: Int, mouseY: Int' -> '/*, mouseX, mouseY*/'
    override fun extract(graphics: GuiGraphicsExtractor/*, mouseX, mouseY*/) {
        graphics.drawString(text(), 0, 1, shadow = true)
    }

    companion object {

        val overlays = listOf(
            TextOverlay(
                Text.of("Health"), OverlayPositions.health, { TextOverlaysConfig.healthDisplay != HealthDisplay.DISABLED },
                {
                    if (TextOverlaysConfig.healthDisplay == HealthDisplay.EFFECTIVE) {
                        val health = (StatsAPI.health * (1 + StatsAPI.defense / 100.0)).roundToInt()
                        val maxHealth = (StatsAPI.maxHealth * (1 + StatsAPI.defense / 100.0)).roundToInt()
                        Text.of("\uE010 $health/$maxHealth", TextColor.GREEN)
                    } else {
                        Text.of("\uE010 ${StatsAPI.health}/${StatsAPI.maxHealth}", TextColor.RED)
                    }
                },
            ),
            TextOverlay(
                Text.of("Mana"), OverlayPositions.mana, { TextOverlaysConfig.manaEnabled },
                {
                    Text.of("\uE003 ${StatsAPI.mana}/${StatsAPI.maxMana}") {
                        color = TextColor.AQUA
                        if (StatsAPI.overflowMana > 0) {
                            append(" \uE017 ${StatsAPI.overflowMana}", TextColor.DARK_AQUA)
                        }
                    }
                },
            ),
            TextOverlay(
                Text.of("Defense"), OverlayPositions.defense, { TextOverlaysConfig.defenseEnabled },
                {
                    Text.of("\uE008 ${StatsAPI.defense}", TextColor.GREEN)
                },
            ),
            TextOverlay(
                Text.of("Speed"), OverlayPositions.speed, { TextOverlaysConfig.speedEnabled },
                {
                    val speed = McPlayer.self?.getAttribute(Attributes.MOVEMENT_SPEED)?.baseValue ?: 0.0
                    Text.of("\uE022 ${speed.times(1000).round()}", TextColor.WHITE)
                },
            ),
            TextOverlay(
                Text.of("Vitality"), OverlayPositions.vitality, { TextOverlaysConfig.vitalityEnabled && !SkyBlockIsland.THE_RIFT.inIsland() },
                {
                    Text.of("\ue028 ${StatsAPI.vitality}/${StatsAPI.maxVitality}", TextColor.RED)
                },
            ),
            TextOverlay(
                Text.of("Air"),
                OverlayPositions.air,
                { TextOverlaysConfig.airEnabled && (TextOverlaysConfig.showAirWhenFull || McPlayer.air < McPlayer.maxAir) },
                {
                    Text.of("○ ${McPlayer.air.coerceAtLeast(0)}/${McPlayer.maxAir}", TextColor.WHITE)
                },
            ),
        )
    }
}
