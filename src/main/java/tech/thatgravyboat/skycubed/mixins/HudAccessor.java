package tech.thatgravyboat.skycubed.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.client.gui.Hud.class)
public interface HudAccessor {

    @Accessor("toolHighlightTimer")
    void setToolHighlightTimer(int ticks);
}
