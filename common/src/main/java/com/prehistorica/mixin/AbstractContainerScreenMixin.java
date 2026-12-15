package com.prehistorica.mixin;

import com.prehistorica.registry.PrehistoricaCreativeTabAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    @Final
    private Slot slot;

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(method = "extractSlotHighlight", at = @At("HEAD"), cancellable = true)
    private void prehistorica$suppressHeaderHover(GuiGraphicsExtractor graphics, Identifier sprite, CallbackInfo ci) {
        if (this.minecraft != null && this.minecraft.gui.screen() instanceof PrehistoricaCreativeTabAccess access
                && access.prehistorica$isHeaderSlot(this.slot)) {
            ci.cancel();
        }
    }
}
