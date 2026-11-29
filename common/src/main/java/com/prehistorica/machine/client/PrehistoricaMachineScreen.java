package com.prehistorica.machine.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.machine.PrehistoricaMachineMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class PrehistoricaMachineScreen<T extends PrehistoricaMachineMenu> extends AbstractContainerScreen<T> {
    private static final Identifier TEXTURE = Prehistorica.id("textures/gui/machine_base.png");
    private final boolean incubatorLayout;

    public PrehistoricaMachineScreen(T menu, Inventory playerInventory, Component title, boolean incubatorLayout) {
        super(menu, playerInventory, title, 176, 166);
        this.incubatorLayout = incubatorLayout;
    }

    public static <M extends PrehistoricaMachineMenu> PrehistoricaMachineScreen<M> standard(M menu, Inventory inv, Component title) {
        return new PrehistoricaMachineScreen<>(menu, inv, title, false);
    }

    public static <M extends PrehistoricaMachineMenu> PrehistoricaMachineScreen<M> incubator(M menu, Inventory inv, Component title) {
        return new PrehistoricaMachineScreen<>(menu, inv, title, true);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        // Draw crisp beveled slot frames dynamically for all machine slots (including 3x3 output grid!)
        int machineSlots = this.menu.getMachineSlotCount();
        for (int i = 0; i < machineSlots; i++) {
            var slot = this.menu.slots.get(i);
            int sx = x + slot.x;
            int sy = y + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            graphics.fill(sx, sy + 16, sx + 17, sy + 17, 0xFFFFFFFF);
            graphics.fill(sx + 16, sy, sx + 17, sy + 17, 0xFFFFFFFF);
            graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }

        // Fuel bar (amber/green biotech glow)
        int fuelX = incubatorLayout ? x + 81 : x + 45;
        int fuelY = y + 36;
        graphics.fill(fuelX, fuelY, fuelX + 14, fuelY + 14, 0xFF2B2B2B);
        if (this.menu.isLit()) {
            int h = Math.max(1, Math.round(this.menu.getBurnProgress() * 14.0f));
            graphics.fill(fuelX, fuelY + (14 - h), fuelX + 14, fuelY + 14, 0xFF44D16A);
        }

        // Progress bar
        float progress = this.menu.getWorkProgress();
        if (incubatorLayout) {
            int barX = x + 106;
            int barY = y + 22;
            graphics.fill(barX, barY, barX + 54, barY + 10, 0xFF2B2B2B);
            int w = Math.round(progress * 52.0f);
            if (w > 0) {
                graphics.fill(barX + 1, barY + 1, barX + 1 + w, barY + 9, 0xFFE6B422);
            }
            String pct = Math.round(progress * 100.0f) + "%";
            graphics.text(this.font, pct, barX + 16, barY + 14, 0xFF404040, false);
        } else {
            int barX = x + 76;
            int barY = y + 38;
            graphics.fill(barX, barY, barX + 24, barY + 10, 0xFF2B2B2B);
            int w = Math.round(progress * 22.0f);
            if (w > 0) {
                graphics.fill(barX + 1, barY + 1, barX + 1 + w, barY + 9, 0xFF38C9B5);
            }
        }
    }
}
