package tech.thatgravyboat.skycubed.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import tech.thatgravyboat.skycubed.config.overlays.ItemTextOverlayConfig;
import tech.thatgravyboat.skycubed.config.overlays.OverlayPositions;
import tech.thatgravyboat.skycubed.features.overlays.vanilla.MovableItemText;
import tech.thatgravyboat.skycubed.utils.ExtensionsKt;

@Mixin(Hud.class)
public abstract class MoveableItemTextMixin {

    @Unique
    private void drawBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int color) {
        var radius = ItemTextOverlayConfig.INSTANCE.getRadius();
        int bg = ARGB.multiply(ItemTextOverlayConfig.INSTANCE.getColor(), color);
        if (bg != 0) {
            ExtensionsKt.fillRect(graphics, x - 3, y - 3, width + 6, 15, bg, bg, 0, radius);
        }
    }

    @WrapOperation(method = "extractSelectedItemName", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void wrapRenderSelectedItemName(GuiGraphicsExtractor graphics, Font font, Component str, int textX, int textY, int textWidth, int textColor, Operation<Void> original) {
        if (ItemTextOverlayConfig.INSTANCE.getHidden()) {
            return;
        }

        if (!MovableItemText.INSTANCE.getEnabled()) {
            this.drawBackground(graphics, textX, textY, textWidth, textColor);
            graphics.text(font, str, textX, textY, textColor, true);
        } else {

            var stack = graphics.pose();
            stack.pushMatrix();

            var position = OverlayPositions.INSTANCE.getItemtext();
            float scale = position.getScale();

            stack.translate(position.component1(), position.component2());
            stack.scale(scale, scale);

            int alignment = switch (ItemTextOverlayConfig.INSTANCE.getAlignment()) {
                case END -> MovableItemText.WIDTH - textWidth;
                case CENTER -> (MovableItemText.WIDTH - textWidth) / 2;
                case START -> 0;
            };

            this.drawBackground(graphics, alignment, 0, textWidth, textColor);

            graphics.text(font, str, alignment, 0, textColor, true);

            stack.popMatrix();
        }
    }

}
