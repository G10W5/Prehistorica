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

        // Draw slot frames dynamically for machine slots so all 4 layouts look crisp
        for (int i = 0; i < this.menu.slots.size() - 36; i++) {
            var slot = this.menu.slots.get(i);
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF373737);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF8B8B8B);
        }

        // Fuel bar (amber/green biotech glow)
        int fuelX = incubatorLayout ? x + 81 : x + 57;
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
            int barX = x + 82;
            int barY = y + 38;
            graphics.fill(barX, barY, barX + 26, barY + 10, 0xFF2B2B2B);
            int w = Math.round(progress * 24.0f);
            if (w > 0) {
                graphics.fill(barX + 1, barY + 1, barX + 1 + w, barY + 9, 0xFF38C9B5);
            }
        }
    }
}
