package com.prehistorica.park.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.park.AbstractPowerNodeBlockEntity.GridSource;
import com.prehistorica.park.CoalGeneratorMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * Brushed-steel technical console UI for the Coal Backup Generator.
 * Displays live fuel burn flame gauge, active/standby Solar mode, fence load count, and burn timer.
 */
public class CoalGeneratorScreen extends AbstractContainerScreen<CoalGeneratorMenu> {
    private static final Identifier TEXTURE = Prehistorica.id("textures/gui/machine_coal_generator.png");

    public CoalGeneratorScreen(CoalGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 75;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Main console chassis + recessed OLED readout monitor + fuel slot
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        // 2. Ghost coal silhouette inside empty fuel slot
        if (!this.menu.slots.get(0).hasItem()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 28, y + 43, 176.0f, 40.0f, 16, 16, 256, 256);
        }

        // 3. Animated bottom-to-top combustion flame gauge at (28, 24)
        boolean burning = this.menu.isBurning();
        if (burning) {
            float prog = this.menu.getBurnProgress();
            int h = Math.max(2, Math.round(prog * 14.0f));
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x + 28,
                    y + 24 + (14 - h),
                    176.0f,
                    (float) (14 - h),
                    16,
                    h,
                    256,
                    256
            );
        }

        // 4. Header LEDs (LED1: Status power, LED2: Active burn blink or Standby Solar hold)
        int statusId = this.menu.getStatusId(); // 0=OFF, 1=ACTIVE, 2=STANDBY
        if (statusId == 1) {
            graphics.fill(x + 157, y + 7, x + 160, y + 10, 0xFFFFA838);
            if (((System.currentTimeMillis() / 420L) % 2L) == 0L) {
                graphics.fill(x + 162, y + 7, x + 165, y + 10, 0xFFFFA838);
            }
        } else if (statusId == 2) {
            graphics.fill(x + 157, y + 7, x + 160, y + 10, 0xFF42DCFF);
            graphics.fill(x + 162, y + 7, x + 165, y + 10, 0xFF42DCFF);
        }

        // 5. Crisp OLED telemetry readouts inside monitor bezel (x=56..164, y=20..65)
        int tx = x + 60;
        String modeLine;
        int modeColor;
        if (statusId == 1) {
            modeLine = net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.mode_active");
            modeColor = 0xFFFFA838;
        } else if (statusId == 2) {
            modeLine = net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.mode_standby");
            modeColor = 0xFF42DCFF;
        } else {
            modeLine = net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.mode_offline");
            modeColor = 0xFF8C96A4;
        }
        graphics.text(this.font, modeLine, tx, y + 22, modeColor, false);

        GridSource src = this.menu.getGridSource();
        String srcLabel = net.minecraft.client.resources.language.I18n.get(switch (src) {
            case SOLAR -> "gui.prehistorica.grid.solar_paused";
            case COAL -> "gui.prehistorica.grid.coal_backup";
            case REDSTONE -> "gui.prehistorica.grid.redstone";
            case OFF -> "gui.prehistorica.grid.unpowered";
        });
        graphics.text(this.font, net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.grid", srcLabel), tx, y + 33, 0xFFD5DCE4, false);

        int poles = this.menu.getConnectedPoles();
        graphics.text(this.font, net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.load", poles), tx, y + 44, 0xFFA6B6C8, false);

        if (burning) {
            int totalSecs = Math.max(1, this.menu.getBurnTime() / 20);
            String timer = String.format("%d:%02d", totalSecs / 60, totalSecs % 60);
            graphics.text(this.font, net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.burn", timer), tx, y + 55, 0xFFE6C878, false);
        } else if (this.menu.hasFuelStored()) {
            graphics.text(this.font, net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.ready"), tx, y + 55, 0xFF6CD4A0, false);
        } else {
            graphics.text(this.font, net.minecraft.client.resources.language.I18n.get("gui.prehistorica.coal_gen.no_fuel"), tx, y + 55, 0xFFE06868, false);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, 23, 5, 0xFFF4EFE8, true);
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF423D37, false);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractContents(graphics, mouseX, mouseY, partialTick);
        if (!this.menu.getCarried().isEmpty() || this.hoveredSlot != null) {
            return;
        }
        int relX = mouseX - this.leftPos;
        int relY = mouseY - this.topPos;
        if (relX >= 28 && relX < 44 && relY >= 23 && relY < 39) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(
                    Component.translatable("gui.prehistorica.coal_gen.tooltip1").withStyle(ChatFormatting.GOLD),
                    Component.translatable("gui.prehistorica.coal_gen.tooltip2").withStyle(ChatFormatting.GRAY),
                    Component.translatable("gui.prehistorica.coal_gen.tooltip3").withStyle(ChatFormatting.AQUA)
            ), mouseX, mouseY);
        }
    }
}
