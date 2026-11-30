package com.prehistorica.machine.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.machine.PrehistoricaMachineMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * Playful, custom-illustrated GUI screen for all 5 Prehistorica paleontology & biotech machines.
 * Each machine uses its own bespoke 256x256 theme atlas containing:
 *   - (0, 0)     176x166 illustrated panel with baked themed slot wells, header ribbon & doodles
 *   - (176, 0)   16x14   lit fuel gauge sprite (clipped bottom-to-top)
 *   - (176, 16)  28/32x18 active progress gauge sprite (clipped left-to-right)
 *   - (176, 40)  16x16   ghost hint #0 (primary input)
 *   - (194, 40)  16x16   ghost hint #1 (secondary input or output star)
 *   - (212, 40)  16x16   ghost hint #2 (fuel)
 */
public class PrehistoricaMachineScreen<T extends PrehistoricaMachineMenu> extends AbstractContainerScreen<T> {
    public enum MachineTheme {
        FOSSIL_BENCH(
                "textures/gui/machine_fossil_bench.png",
                false,
                44, 36,
                72, 35, 28,
                0xFFFFF8E8, 0xFF5C3A1E, 0xFFFFD859,
                0, -1, 1, -1,
                "Brushing fossil matrix...",
                "Insert Coal, Wood, or Bio-Fuel"
        ),
        GENETIC_LAB(
                "textures/gui/machine_genetic_lab.png",
                false,
                44, 36,
                74, 35, 28,
                0xFFF0FFFC, 0xFF1F5457, 0xFF52F5D8,
                0, 1, 2, -1,
                "Extracting prehistoric DNA...",
                "Insert Coal, Blaze, or Bio-Fuel"
        ),
        BIO_SPLICER(
                "textures/gui/machine_bio_splicer.png",
                false,
                44, 36,
                74, 35, 28,
                0xFFFAF5FF, 0xFF3E266B, 0xFFFF82C6,
                0, 1, 2, -1,
                "Splicing genome sequence...",
                "Insert Coal, Blaze, or Bio-Fuel"
        ),
        INCUBATOR(
                "textures/gui/machine_incubator.png",
                true,
                56, 36,
                78, 35, 32,
                0xFFFFFBF0, 0xFF6E3818, 0xFFFFC94D,
                0, -1, 1, 2,
                "Warming embryo gently...",
                "Insert Coal, Blaze, or Heat Fuel"
        ),
        BOTANICAL_CULTIVATOR(
                "textures/gui/machine_cultivator.png",
                false,
                44, 36,
                72, 35, 28,
                0xFFF4FFF0, 0xFF28542B, 0xFF8EF570,
                0, -1, 1, -1,
                "Sprouting ancient flora...",
                "Insert Bone Meal or Organic Fuel"
        );

        final Identifier texture;
        final boolean incubatorLayout;
        final int fuelX;
        final int fuelY;
        final int progX;
        final int progY;
        final int progWidth;
        final int titleColor;
        final int invLabelColor;
        final int sparkleColor;
        final int ghostSlot0;
        final int ghostSlot1;
        final int ghostFuelSlot;
        final int ghostOutputSlot;
        final String workingHint;
        final String fuelHint;

        MachineTheme(
                String texturePath,
                boolean incubatorLayout,
                int fuelX, int fuelY,
                int progX, int progY, int progWidth,
                int titleColor, int invLabelColor, int sparkleColor,
                int ghostSlot0, int ghostSlot1, int ghostFuelSlot, int ghostOutputSlot,
                String workingHint, String fuelHint
        ) {
            this.texture = Prehistorica.id(texturePath);
            this.incubatorLayout = incubatorLayout;
            this.fuelX = fuelX;
            this.fuelY = fuelY;
            this.progX = progX;
            this.progY = progY;
            this.progWidth = progWidth;
            this.titleColor = titleColor;
            this.invLabelColor = invLabelColor;
            this.sparkleColor = sparkleColor;
            this.ghostSlot0 = ghostSlot0;
            this.ghostSlot1 = ghostSlot1;
            this.ghostFuelSlot = ghostFuelSlot;
            this.ghostOutputSlot = ghostOutputSlot;
            this.workingHint = workingHint;
            this.fuelHint = fuelHint;
        }
    }

    private final MachineTheme theme;

    public PrehistoricaMachineScreen(T menu, Inventory playerInventory, Component title, MachineTheme theme) {
        super(menu, playerInventory, title, 176, 166);
        this.theme = theme;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 75;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Draw the bespoke illustrated machine panel (includes baked themed slot wells & doodles)
        graphics.blit(RenderPipelines.GUI_TEXTURED, theme.texture, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        // 2. Draw helpful faint ghost icons inside empty input/fuel slots
        drawGhostHint(graphics, x, y, theme.ghostSlot0, 176, 40);
        drawGhostHint(graphics, x, y, theme.ghostSlot1, 194, 40);
        drawGhostHint(graphics, x, y, theme.ghostFuelSlot, 212, 40);
        drawGhostHint(graphics, x, y, theme.ghostOutputSlot, 194, 40);

        // 3. Animated bottom-to-top Fuel Gauge
        if (this.menu.isLit()) {
            float burn = this.menu.getBurnProgress();
            int h = Math.max(2, Math.round(burn * 14.0f));
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    theme.texture,
                    x + theme.fuelX,
                    y + theme.fuelY + (14 - h),
                    176.0f,
                    (float) (14 - h),
                    16,
                    h,
                    256,
                    256
            );
        }

        // 4. Animated left-to-right Progress Gauge
        float progress = this.menu.getWorkProgress();
        if (progress > 0.0f) {
            int w = Math.max(1, Math.round(progress * theme.progWidth));
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    theme.texture,
                    x + theme.progX,
                    y + theme.progY,
                    176.0f,
                    16.0f,
                    w,
                    18,
                    256,
                    256
            );

            // Playful twinkling pixel sparkles floating gently above the active gauge!
            long ms = System.currentTimeMillis();
            float phase = (ms % 1400L) / 1400.0f;
            int sx1 = x + theme.progX + Math.min(theme.progWidth - 3, Math.max(2, w - 2));
            int sy1 = y + theme.progY - 2 - Mth.floor(Mth.sin(phase * Mth.TWO_PI) * 2.0f);
            graphics.fill(sx1, sy1, sx1 + 2, sy1 + 2, theme.sparkleColor);

            float phase2 = ((ms + 700L) % 1400L) / 1400.0f;
            int sx2 = x + theme.progX + Math.max(2, w / 2);
            int sy2 = y + theme.progY + 17 + Mth.floor(Mth.cos(phase2 * Mth.TWO_PI) * 1.5f);
            graphics.fill(sx2, sy2, sx2 + 2, sy2 + 1, theme.sparkleColor);
        }

        // 5. Incubator extra playful details: live thermometer glow + cute percentage pill
        if (theme.incubatorLayout) {
            if (this.menu.isLit()) {
                // Pulsing warm mercury rise inside the right-hand thermometer (x=152, y=36..44)
                int pulse = (int) ((System.currentTimeMillis() / 220L) % 3L);
                int mercH = Math.min(7, 3 + Math.round(this.menu.getBurnProgress() * 3.0f) + (pulse == 1 ? 1 : 0));
                graphics.fill(x + 152, y + 43 - mercH, x + 154, y + 43, 0xFFFF5A36);
                graphics.fill(x + 152, y + 43 - mercH, x + 153, y + 44 - mercH, 0xFFFFD86B);
            }
            int pct = Math.round(progress * 100.0f);
            String label = pct + "%";
            int textW = this.font.width(label);
            int pillX = x + theme.progX + (theme.progWidth - textW) / 2;
            int pillY = y + 22;
            graphics.fill(pillX - 3, pillY - 1, pillX + textW + 3, pillY + 9, 0xFFEDD4A4);
            graphics.fill(pillX - 2, pillY, pillX + textW + 2, pillY + 8, 0xFFFFF8E8);
            graphics.text(this.font, label, pillX, pillY, progress > 0.0f ? 0xFFC24D19 : 0xFF8C6239, false);
        }
    }

    private void drawGhostHint(GuiGraphicsExtractor graphics, int baseX, int baseY, int slotIdx, int u, int v) {
        if (slotIdx < 0 || slotIdx >= this.menu.slots.size()) {
            return;
        }
        var slot = this.menu.slots.get(slotIdx);
        if (!slot.hasItem()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, theme.texture, baseX + slot.x, baseY + slot.y, (float) u, (float) v, 16, 16, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // Crisp white/cream title cleanly positioned inside the colorful header ribbon (y=5)
        int titleX = 23;
        graphics.text(this.font, this.title, titleX, 5, theme.titleColor, true);

        // Warm matching "Inventory" label neatly tucked above the player inventory slots
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, theme.invLabelColor, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (!this.menu.getCarried().isEmpty() || this.hoveredSlot != null) {
            return;
        }

        int relX = mouseX - this.leftPos;
        int relY = mouseY - this.topPos;

        // Fuel gauge hover tooltip
        if (relX >= theme.fuelX && relX < theme.fuelX + 16 && relY >= theme.fuelY && relY < theme.fuelY + 14) {
            if (this.menu.isLit()) {
                int pct = Math.round(this.menu.getBurnProgress() * 100.0f);
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.literal("Power Active: " + pct + "%").withStyle(ChatFormatting.GOLD),
                        Component.literal("Machine is energized and ready!").withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            } else {
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.literal("No Power").withStyle(ChatFormatting.YELLOW),
                        Component.literal(theme.fuelHint).withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            }
            return;
        }

        // Progress gauge hover tooltip
        if (relX >= theme.progX && relX < theme.progX + theme.progWidth && relY >= theme.progY && relY < theme.progY + 18) {
            float progress = this.menu.getWorkProgress();
            int pct = Math.round(progress * 100.0f);
            if (progress > 0.0f) {
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.literal("Progress: " + pct + "%").withStyle(ChatFormatting.AQUA),
                        Component.literal(theme.workingHint).withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            } else {
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.literal("Idle (0%)").withStyle(ChatFormatting.WHITE),
                        Component.literal("Add ingredients and fuel to begin!").withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            }
        }
    }
}
