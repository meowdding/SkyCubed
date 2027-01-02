package tech.thatgravyboat.skycubed.utils

import com.mojang.authlib.SignatureState
import com.mojang.authlib.minecraft.MinecraftProfileTexture
import com.mojang.authlib.minecraft.MinecraftProfileTextures
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.resources.SkinManager
import net.minecraft.util.TriState
import net.minecraft.util.Util
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.platform.PlayerSkin
import tech.thatgravyboat.skycubed.mixins.SkinManagerInvoker
import java.util.concurrent.CompletableFuture

object Utils {

    fun drawRpgPlayer(
        graphics: GuiGraphicsExtractor,
        entity: AbstractClientPlayer,
        x: Int, y: Int, width: Int, height: Int, scale: Float,
    ) {
        RpgPlayerRenderer.draw(graphics, entity, x, y, width, height, scale)
    }

    fun Screen.fullyRender(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) {
        //~ if >=26.4 'graphics, mouseX, mouseY, partialTicks' -> 'graphics/*, mouseX, mouseY, partialTicks*/'
        this.extractRenderStateWithTooltipAndSubtitles(graphics/*, mouseX, mouseY, partialTicks*/)
    }

    fun PlayerInfo.toSkin(): PlayerSkin = this.skin

    fun tristate(boolean: Boolean?): TriState = when (boolean) {
        true -> TriState.TRUE
        false -> TriState.FALSE
        null -> TriState.DEFAULT
    }
}

fun SkinManager.getSkin(texture: String): CompletableFuture<PlayerSkin> {
    val result = runCatching {
        val manager = McClient.self.skinManager as SkinManagerInvoker
        manager.callRegisterTextures(
            Util.NIL_UUID,
            MinecraftProfileTextures(
                MinecraftProfileTexture(texture, emptyMap()),
                null,
                null,
                SignatureState.SIGNED,
            ),
        )
    }

    return result.getOrNull() ?: CompletableFuture.failedFuture(result.exceptionOrNull()!!)
}
