package com.prehistorica.mixin;

import com.prehistorica.registry.PrehistoricaCreativeTabAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @Inject(method = "extractSlotHighlightBack", at = @At("HEAD"), cancellable = true)
    private void prehistorica$suppressHeaderHoverBack(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if ((Object) this instanceof PrehistoricaCreativeTabAccess access
                && access.prehistorica$isHeaderSlot(this.hoveredSlot)) {
            ci.cancel();
        }
    }

    @Inject(method = "extractSlotHighlightFront", at = @At("HEAD"), cancellable = true)
    private void prehistorica$suppressHeaderHoverFront(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if ((Object) this instanceof PrehistoricaCreativeTabAccess access
                && access.prehistorica$isHeaderSlot(this.hoveredSlot)) {
            ci.cancel();
        }
    }
}
