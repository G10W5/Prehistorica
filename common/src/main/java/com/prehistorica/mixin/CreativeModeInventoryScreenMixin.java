package com.prehistorica.mixin;

import com.prehistorica.registry.PrehistoricaCreativeSections;
import com.prehistorica.registry.PrehistoricaCreativeTabAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin
        extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu>
        implements PrehistoricaCreativeTabAccess {

    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    @Final
    private static SimpleContainer CONTAINER;

    @Shadow
    private float scrollOffs;

    protected CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Unique
    private int prehistorica$getTopRow() {
        if (this.menu == null) {
            return 0;
        }
        int rowCount = Mth.positiveCeilDiv(this.menu.items.size(), 9) - 5;
        return Math.max((int) ((double) (this.scrollOffs * (float) rowCount) + 0.5D), 0);
    }

    @Unique
    private void prehistorica$applySectionedLayout() {
        if (this.menu == null || !PrehistoricaCreativeSections.isPrehistoricaTab(selectedTab)) {
            return;
        }
        this.menu.items.clear();
        this.menu.items.addAll(PrehistoricaCreativeSections.buildSectionedGrid());
        this.scrollOffs = Math.clamp(this.scrollOffs, 0.0f, 1.0f);
        this.menu.scrollTo(this.scrollOffs);
    }

    @Inject(method = "showTab", at = @At("TAIL"))
    private void prehistorica$onShowTab(CreativeModeTab tab, CallbackInfo ci) {
        if (PrehistoricaCreativeSections.isPrehistoricaTab(tab)) {
            this.scrollOffs = 0.0f;
            prehistorica$applySectionedLayout();
        }
    }

    @Inject(method = "refreshCurrentTabContents", at = @At("TAIL"))
    private void prehistorica$onRefreshContents(Collection<ItemStack> items, CallbackInfo ci) {
        prehistorica$applySectionedLayout();
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void prehistorica$onSlotClicked(SlotWidget slotWidget, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        if (slotWidget != null && prehistorica$isHeaderSlot(slotWidget.slot())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractLabels", at = @At("TAIL"))
    private void prehistorica$renderSectionHeaders(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!PrehistoricaCreativeSections.isPrehistoricaTab(selectedTab)) {
            return;
        }
        int topRow = prehistorica$getTopRow();
        for (int visRow = 0; visRow < 5; visRow++) {
            PrehistoricaCreativeSections.SectionHeader hdr = PrehistoricaCreativeSections.headerForRow(topRow + visRow);
            if (hdr == null) {
                continue;
            }
            // Exact pixel bounds covering all 9 recessed 18x18 slot frames on this row (8..170, 17+r*18..17+(r+1)*18)
            int bx = 8;
            int by = 17 + visRow * 18;
            int bw = 162;
            int bh = 18;

            // Crisp warm slate-leather banner covering empty slot boxes cleanly
            graphics.fill(bx, by, bx + bw, by + bh, 0xFF342C26);
            graphics.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, 0xFF4B3F35);
            // Subtle top highlight & bottom shadow bevel
            graphics.fill(bx + 1, by + 1, bx + bw - 1, by + 2, 0x33FFFFFF);
            graphics.fill(bx + 1, by + bh - 2, bx + bw - 1, by + bh - 1, 0x44000000);
            // Colored left category accent bar
            graphics.fill(bx + 1, by + 1, bx + 4, by + bh - 1, hdr.accentColor());

            // Compact scaled 12x12 section item icon
            if (!hdr.icon().isEmpty()) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(bx + 6.0f, by + 3.0f);
                graphics.pose().scale(0.75f, 0.75f);
                graphics.fakeItem(hdr.icon(), 0, 0);
                graphics.pose().popMatrix();
            }

            // Crisp shadow title + subtle accent rule extending to right edge
            String label = net.minecraft.client.resources.language.I18n.get(hdr.title());
            int textX = bx + 21;
            int textY = by + 5;
            graphics.text(this.font, label, textX, textY, 0xFFF7EBD2, true);

            int ruleX = textX + this.font.width(label) + 5;
            if (ruleX < bx + bw - 6) {
                int mutedAccent = (hdr.accentColor() & 0x00FFFFFF) | 0x99000000;
                graphics.fill(ruleX, by + 9, bx + bw - 5, by + 10, mutedAccent);
            }
        }
    }

    @Override
    public boolean prehistorica$isHeaderSlot(Slot slot) {
        if (slot == null || !PrehistoricaCreativeSections.isPrehistoricaTab(selectedTab)) {
            return false;
        }
        if (slot.container != CONTAINER) {
            return false;
        }
        int topRow = prehistorica$getTopRow();
        int visRow = slot.getContainerSlot() / 9;
        return PrehistoricaCreativeSections.headerForRow(topRow + visRow) != null;
    }
}
