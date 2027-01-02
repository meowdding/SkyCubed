package tech.thatgravyboat.skycubed.mixins;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skycubed.features.tablist.CompactTablist;
import org.jetbrains.annotations.Nullable;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    //? if >=26.4 {
    @Inject(method = "extractContents", at = @At("HEAD"), cancellable = true)
    private void render(GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective displayObjective, CallbackInfo ci) {
        //?} else {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void render(GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, @Nullable Objective displayObjective, CallbackInfo ci) {
        *///?}
        if (CompactTablist.INSTANCE.renderCompactTablist(graphics)) ci.cancel();
    }
}
