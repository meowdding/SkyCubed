package tech.thatgravyboat.skycubed.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skyblockapi.api.events.render.HudElement;
import tech.thatgravyboat.skycubed.config.Config;
import tech.thatgravyboat.skycubed.features.equipment.EquipmentManager;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<@NotNull InventoryMenu> {

    public InventoryScreenMixin(InventoryMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component);
    }

    @WrapMethod(method = "showsActiveEffects")
    private boolean showsActiveEffects(Operation<Boolean> original) {
        return !Config.INSTANCE.getHiddenHudElements().contains(HudElement.EFFECTS) && original.call();
    }

    // I dislike doing this but without it the offhand doesn't hide the first time you open the inventory
    //? if >=26.4 {
    @Inject(method = "<init>", at = @At("HEAD"))
    private static void skycubed$initReplaceSlot(CallbackInfo ci) {
        EquipmentManager.INSTANCE.initReplaceSlot();
    }
    //?}

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void extractBackground(
        //~ if >=26.4 'GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci' -> 'GuiGraphicsExtractor graphics, CallbackInfo ci'
        GuiGraphicsExtractor graphics, CallbackInfo ci
    ) {
        EquipmentManager.INSTANCE.onExtractScreen(
            (InventoryScreen) (Object) this,
            graphics,
            this.leftPos,
            this.topPos
            //? if <=26.3 {
                /*,mouseX,
                mouseY
                *///?}
        );
    }
}
