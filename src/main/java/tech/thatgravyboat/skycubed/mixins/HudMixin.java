package tech.thatgravyboat.skycubed.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.owdding.lib.overlays.Position;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.thatgravyboat.skyblockapi.api.area.mining.GlaciteAPI;
import tech.thatgravyboat.skycubed.config.overlays.OverlayPositions;
import tech.thatgravyboat.skycubed.config.overlays.OverlaysConfig;
import tech.thatgravyboat.skycubed.features.overlays.vanilla.MovableHotbar;

@Mixin(Hud.class)
public class HudMixin {

    @ModifyExpressionValue(method = "extractCameraOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getTicksFrozen()I"))
    private int modifyCameraOverlays(int ticks) {
        var cold = GlaciteAPI.INSTANCE.getCold();
        var coldStart = OverlaysConfig.INSTANCE.getColdOverlay();
        if (cold > coldStart && coldStart != 0) {
            return 1;
        }
        return ticks;
    }

    @WrapOperation(
        method = "extractCameraOverlays",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V",
            ordinal = 1
        )
    )
    private void wrapRenderCameraOverlays(Hud instance, GuiGraphicsExtractor graphics, Identifier texture, float alpha, Operation<Void> original) {
        var cold = GlaciteAPI.INSTANCE.getCold();
        var coldStart = OverlaysConfig.INSTANCE.getColdOverlay();
        if (cold > coldStart && coldStart != 0) {
            var percent = (cold - coldStart) / (100f - coldStart);
            original.call(instance, graphics, texture, percent);
        } else {
            original.call(instance, graphics, texture, alpha);
        }
    }

    @WrapMethod(method = "extractItemHotbar")
    //~ if >=26.4 'graphics, DeltaTracker deltaTracker, Operation' -> 'graphics, Operation'
    private void wrapRenderItemHotbar(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!MovableHotbar.INSTANCE.getEnabled()) {
            //~ if >= 26.4 'graphics, deltaTracker)' -> 'graphics)'
            original.call(graphics);
            return;
        }

        var stack = graphics.pose();
        stack.pushMatrix();

        Position position = OverlayPositions.INSTANCE.getHotbar();
        float scale = position.getScale();

        stack.translate(position.component1(), position.component2());
        stack.scale(scale, scale);

        // Reset the Hotbar to top left
        stack.translate(-((float) graphics.guiWidth() / 2 - 91), -(graphics.guiHeight() - 22));

        //~ if >= 26.4 'graphics, deltaTracker)' -> 'graphics)'
        original.call(graphics);

        stack.popMatrix();
    }

}
