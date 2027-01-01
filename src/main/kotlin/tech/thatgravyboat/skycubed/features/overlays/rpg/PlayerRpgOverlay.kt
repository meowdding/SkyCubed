package tech.thatgravyboat.skycubed.features.overlays.rpg

import earth.terrarium.olympus.client.ui.context.ContextMenu
import me.owdding.lib.overlays.ConfigPosition
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.effect.MobEffects
import tech.thatgravyboat.skyblockapi.api.area.mining.GlaciteAPI
import tech.thatgravyboat.skyblockapi.api.area.mining.HollowsAPI
import tech.thatgravyboat.skyblockapi.api.area.rift.RiftAPI
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.datatype.getData
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.api.profile.StatsAPI
import tech.thatgravyboat.skyblockapi.api.profile.profile.ProfileAPI
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.platform.drawSprite
import tech.thatgravyboat.skyblockapi.utils.extentions.nextCycling
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.overlays.OverlayPositions
import tech.thatgravyboat.skycubed.config.overlays.PlayerDisplay
import tech.thatgravyboat.skycubed.config.overlays.RpgOverlayConfig
import tech.thatgravyboat.skycubed.utils.BackgroundLessSkyCubedOverlay
import tech.thatgravyboat.skycubed.utils.RegisterOverlay
import tech.thatgravyboat.skycubed.utils.Utils
import tech.thatgravyboat.skycubed.utils.blitSpritePercent
import tech.thatgravyboat.skycubed.utils.drawScaledString
import kotlin.time.Duration

@RegisterOverlay
object PlayerRpgOverlay : BackgroundLessSkyCubedOverlay {

    private val BASE = SkyCubed.id("rpg/base")
    private val HEALTH_NORMAL = SkyCubed.id("rpg/health/normal")
    private val HEALTH_POISON = SkyCubed.id("rpg/health/poison")
    private val HEALTH_WITHER = SkyCubed.id("rpg/health/wither")
    private val ABSORPTION = SkyCubed.id("rpg/health/absorption")
    private val VITALITY = SkyCubed.id("rpg/vitality")
    private val RIFTTIME = SkyCubed.id("rpg/rift-time")
    private val MANA = SkyCubed.id("rpg/mana/normal")
    private val MANA_DEPLETED = SkyCubed.id("rpg/mana/depleted")
    private val MANA_NEEDED = SkyCubed.id("rpg/mana/needed")
    private val MANA_OVERFLOW = SkyCubed.id("rpg/mana/overflow")
    private val XP = SkyCubed.id("rpg/xp")
    private val SKYBLOCK_XP = SkyCubed.id("rpg/skyblock_xp")

    private val EXTRA_BASE = SkyCubed.id("rpg/extra/base")
    private val AIR = SkyCubed.id("rpg/extra/air")
    private val COLD = SkyCubed.id("rpg/extra/cold")
    private val HEAT = SkyCubed.id("rpg/extra/heat")

    override val name: Component = Text.of("Player RPG Hud")
    override val enabled: Boolean get() = LocationAPI.isOnSkyBlock && RpgOverlayConfig.enabled
    override val position: ConfigPosition = OverlayPositions.rpg
    override val actualBounds: Pair<Int, Int> get() = RpgOverlayPositionHandler.positions.base.let { it.width to it.height }

    override fun extract(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        val (baseWidth, baseHeight) = RpgOverlayPositionHandler.positions.base.let { it.width to it.height }

        val healthPercent = StatsAPI.health.toFloat() / StatsAPI.maxHealth.toFloat()
        val absorptionPercent = healthPercent - 1f

        val totalManaPool = StatsAPI.maxMana.toFloat() + StatsAPI.overflowMana
        val overflowPercent = StatsAPI.overflowMana.toFloat() / totalManaPool
        val manaPercent = (StatsAPI.mana.toFloat() + StatsAPI.overflowMana) / totalManaPool
        val manaUsePercent = (McPlayer.heldItem.getData(DataTypes.RIGHT_CLICK_MANA_ABILITY)?.second?.toFloat() ?: 0f) / totalManaPool

        val xpPercent = McPlayer.xpLevelProgress
        val skyblockLevelPercent = ProfileAPI.sbLevelProgress / 100f

        val (extraPercent, extraSprite, showExtra) = when {
            GlaciteAPI.inGlaciteTunnels() && GlaciteAPI.cold > 0 -> ExtraElement(GlaciteAPI.cold / 100f, COLD)
            SkyBlockIsland.CRYSTAL_HOLLOWS.inIsland() -> {
                when {
                    HollowsAPI.immuneToHeat -> ExtraElement(1f, HEAT, true)
                    (HollowsAPI.heat ?: 0) > 0 -> ExtraElement((HollowsAPI.heat ?: 0) / 100f, HEAT)
                    else -> ExtraElement(0f, HEAT, false)
                }
            }

            else -> ExtraElement(McPlayer.air.toFloat() / McPlayer.maxAir.toFloat(), AIR)
        }

        val healthSprite = when {
            McPlayer.self?.hasEffect(MobEffects.POISON) == true -> HEALTH_POISON
            McPlayer.self?.hasEffect(MobEffects.WITHER) == true -> HEALTH_WITHER
            else -> HEALTH_NORMAL
        }
        val positions = RpgOverlayPositionHandler.positions

        graphics.drawSprite(BASE, 0, 0, baseWidth, baseHeight)

        val player = McPlayer.self as? AbstractClientPlayer
        if (RpgOverlayConfig.playerDisplay != PlayerDisplay.DISABLED && player != null && positions.player != null) {
            val playerConfig = positions.player
            Utils.drawRpgPlayer(graphics, player, playerConfig.x, playerConfig.y, playerConfig.width, playerConfig.height, playerConfig.scale)
        }

        if (positions.health != null) {
            graphics.blitSpritePercent(healthSprite, positions.health, healthPercent)
            graphics.blitSpritePercent(ABSORPTION, positions.health, absorptionPercent)
        }

        if (SkyBlockIsland.THE_RIFT.inIsland()) {
            if (positions.riftTime != null) {
                val maxTime = RiftAPI.maxTime ?: return
                val riftTimePercent = (RiftAPI.time ?: Duration.ZERO).inWholeMilliseconds.toFloat() / maxTime.inWholeMilliseconds
                graphics.blitSpritePercent(RIFTTIME, positions.riftTime, riftTimePercent)
            }
        } else {
            if (positions.vitality != null) {
                val vitalityPercent = StatsAPI.vitality.toFloat() / StatsAPI.maxVitality.toFloat()
                graphics.blitSpritePercent(VITALITY, positions.vitality, vitalityPercent)
            }
        }

        if (positions.mana != null) {
            graphics.blitSpritePercent(MANA_DEPLETED, positions.mana, manaUsePercent)
            graphics.blitSpritePercent(MANA, positions.mana, manaPercent)
            graphics.blitSpritePercent(MANA_OVERFLOW, positions.mana, overflowPercent)
            graphics.blitSpritePercent(MANA_NEEDED, positions.mana, manaUsePercent.coerceAtMost(manaPercent))
        }

        if (positions.xpBar != null && positions.xpText != null) {
            if (RpgOverlayConfig.skyblockLevel) {
                graphics.blitSpritePercent(SKYBLOCK_XP, positions.xpBar, skyblockLevelPercent)
                graphics.drawScaledString("${ProfileAPI.sbLevel}", positions.xpText.x, positions.xpText.y, 16, 0x55FFFF)
            } else {
                graphics.blitSpritePercent(XP, positions.xpBar, xpPercent)
                graphics.drawScaledString("${McPlayer.xpLevel}", positions.xpText.x, positions.xpText.y, 16, 0x78EC20)
            }
        }

        if (showExtra && positions.extraBase != null && positions.extraBar != null) {
            graphics.drawSprite(EXTRA_BASE, positions.extraBase)
            graphics.blitSpritePercent(extraSprite, positions.extraBar, extraPercent)
        }
    }

    private fun GuiGraphicsExtractor.drawSprite(sprite: Identifier, element: RpgOverlayPositionHandler.RpgOverlayElement) {
        drawSprite(sprite, element.x, element.y, element.width, element.height)
    }

    private fun GuiGraphicsExtractor.blitSpritePercent(sprite: Identifier, element: RpgOverlayPositionHandler.RpgOverlayElement, percent: Float) {
        blitSpritePercent(sprite, element.x, element.y, element.width, element.height, percent.coerceIn(0f, 1f), element.direction)
    }

    override fun onRightClick() = ContextMenu.open {
        val text = when (RpgOverlayConfig.playerDisplay) {
            PlayerDisplay.DISABLED -> "Show Armored Player"
            PlayerDisplay.ARMORED -> "Show Unarmored Player"
            PlayerDisplay.UNARMORED -> "Hide Player"
        }
        it.button(Text.of(text)) {
            RpgOverlayConfig.playerDisplay = RpgOverlayConfig.playerDisplay.nextCycling()
        }
        it.divider()
        it.dangerButton(Text.of("Reset Position")) {
            position.resetPosition()
        }
    }

    private data class ExtraElement(val percent: Float, val sprite: Identifier, val show: Boolean) {
        constructor(percent: Float, sprite: Identifier) : this(percent, sprite, percent < 1f)
    }
}
