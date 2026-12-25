package com.prehistorica.machine.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.machine.PrehistoricaMachineMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * Custom-illustrated GUI screen for all 5 Prehistorica paleontology & biotech machines:
 *   - Fossil Bench: weathered oak & slate craftsman workbench
 *   - Genetic Lab, Bio-Splicer, Incubator, Botanical Cultivator: modern brushed-steel lab consoles with OLED readouts
 *
 * Each machine uses its own 256x256 texture atlas containing:
 *   - (0, 0)     176x166 main machine panel with baked recessed slots & OLED panels
 *   - (176, 0)   16x14   lit fuel / power gauge sprite (clipped bottom-to-top)
 *   - (176, 16)  28/32x18 active progress gauge sprite (clipped left-to-right)
 *   - (176, 40)  16x16   ghost hint #0 (primary input)
 *   - (194, 40)  16x16   ghost hint #1 (secondary input or output hint)
 *   - (212, 40)  16x16   ghost hint #2 (fuel)
 */
public class PrehistoricaMachineScreen<T extends PrehistoricaMachineMenu> extends AbstractContainerScreen<T> {
    public enum MachineTheme {
        FOSSIL_BENCH(
                "textures/gui/machine_fossil_bench.png",
                false, false,
                44, 36,
                72, 35, 28,
                0xFFF5EBDC, 0xFF423A30, 0xFFE6A432,
                0, -1, 1, -1,
                "gui.prehistorica.machine.fossil_bench.working",
                "gui.prehistorica.machine.fossil_bench.fuel"
        ),
        GENETIC_LAB(
                "textures/gui/machine_genetic_lab.png",
                true, false,
                44, 36,
                74, 35, 28,
                0xFFF0F4F8, 0xFF3A4048, 0xFF2ED1BA,
                0, 1, 2, -1,
                "gui.prehistorica.machine.genetic_lab.working",
                "gui.prehistorica.machine.genetic_lab.fuel"
        ),
        BIO_SPLICER(
                "textures/gui/machine_bio_splicer.png",
                true, false,
                44, 36,
                74, 35, 28,
                0xFFF0F4F8, 0xFF3A4048, 0xFF4DA6FF,
                0, 1, 2, -1,
                "gui.prehistorica.machine.bio_splicer.working",
                "gui.prehistorica.machine.bio_splicer.fuel"
        ),
        INCUBATOR(
                "textures/gui/machine_incubator.png",
                true, true,
                56, 36,
                78, 35, 32,
                0xFFF4EFE8, 0xFF423D37, 0xFFE89B35,
                0, -1, 1, 2,
                "gui.prehistorica.machine.incubator.working",
                "gui.prehistorica.machine.incubator.fuel"
        ),
        BOTANICAL_CULTIVATOR(
                "textures/gui/machine_cultivator.png",
                true, false,
                44, 36,
                72, 35, 28,
                0xFFF0F5F1, 0xFF39423B, 0xFF4CC76A,
                0, -1, 1, -1,
                "gui.prehistorica.machine.cultivator.working",
                "gui.prehistorica.machine.cultivator.fuel"
        );

        final Identifier texture;
        final boolean techConsole;
        final boolean incubatorLayout;
        final int fuelX;
        final int fuelY;
        final int progX;
        final int progY;
        final int progWidth;
        final int titleColor;
        final int invLabelColor;
        final int accentColor;
        final int ghostSlot0;
        final int ghostSlot1;
        final int ghostFuelSlot;
        final int ghostOutputSlot;
        final String workingHint;
        final String fuelHint;

        MachineTheme(
                String texturePath,
                boolean techConsole,
                boolean incubatorLayout,
                int fuelX, int fuelY,
                int progX, int progY, int progWidth,
                int titleColor, int invLabelColor, int accentColor,
                int ghostSlot0, int ghostSlot1, int ghostFuelSlot, int ghostOutputSlot,
                String workingHint, String fuelHint
        ) {
            this.texture = Prehistorica.id(texturePath);
            this.techConsole = techConsole;
            this.incubatorLayout = incubatorLayout;
            this.fuelX = fuelX;
            this.fuelY = fuelY;
            this.progX = progX;
            this.progY = progY;
            this.progWidth = progWidth;
            this.titleColor = titleColor;
            this.invLabelColor = invLabelColor;
            this.accentColor = accentColor;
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
    protected void init() {
        super.init();
        if (this.menu instanceof com.prehistorica.machine.BioSplicerMenu) {
            this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    morphButtonLabel(),
                    btn -> {
                        if (this.minecraft != null && this.minecraft.gameMode != null) {
                            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                        }
                    }
            ).bounds(this.leftPos + 70, this.topPos + 55, 34, 14).build());
        }
    }

    private Component morphButtonLabel() {
        if (this.menu instanceof com.prehistorica.machine.BioSplicerMenu bm) {
            int m = bm.getSelectedMorph();
            return m < 0
                    ? Component.translatable("gui.prehistorica.bio_splicer.morph_auto")
                    : Component.translatable("gui.prehistorica.bio_splicer.morph_num", m + 1);
        }
        return Component.empty();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Draw the bespoke machine panel (includes baked recessed slot wells & OLED bezels)
        graphics.blit(RenderPipelines.GUI_TEXTURED, theme.texture, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        // 2. Draw subtle ghost icons inside empty input/fuel slots
        drawGhostHint(graphics, x, y, theme.ghostSlot0, 176, 40);
        drawGhostHint(graphics, x, y, theme.ghostSlot1, 194, 40);
        drawGhostHint(graphics, x, y, theme.ghostFuelSlot, 212, 40);
        drawGhostHint(graphics, x, y, theme.ghostOutputSlot, 194, 40);

        // 3. Animated bottom-to-top Fuel / Power Gauge
        boolean isLit = this.menu.isLit();
        if (isLit) {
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
        }

        // 5. Modern Tech Console Hardware Status LEDs in the dark header bar (LED2 = Powered, LED3 = Active pulse)
        if (theme.techConsole) {
            if (isLit) {
                graphics.fill(x + 157, y + 7, x + 160, y + 10, theme.accentColor);
            }
            if (progress > 0.0f) {
                boolean pulseOn = ((System.currentTimeMillis() / 450L) % 2L) == 0L;
                if (pulseOn) {
                    graphics.fill(x + 162, y + 7, x + 165, y + 10, theme.accentColor);
                }
            }
        }

        // 6. Incubator OLED Thermometer + Digital Percentage Readout
        if (theme.incubatorLayout) {
            if (isLit) {
                // Live mercury column inside the right-hand OLED thermometer (x=152..154, y=30..45)
                int pulse = (int) ((System.currentTimeMillis() / 280L) % 3L);
                int mercH = Math.min(13, 4 + Math.round(this.menu.getBurnProgress() * 8.0f) + (pulse == 1 ? 1 : 0));
                graphics.fill(x + 152, y + 45 - mercH, x + 154, y + 45, 0xFFE65A30);
                graphics.fill(x + 152, y + 45 - mercH, x + 154, y + 46 - mercH, 0xFFFFCA59);
            }
            int pct = Math.round(progress * 100.0f);
            String label = pct + "%";
            int textW = this.font.width(label);
            int pillX = x + theme.progX + (theme.progWidth - textW) / 2;
            int pillY = y + 22;
            // Recessed dark OLED percentage display matching the console bezel
            graphics.fill(pillX - 3, pillY - 2, pillX + textW + 3, pillY + 9, 0xFF484642);
            graphics.fill(pillX - 2, pillY + 8, pillX + textW + 3, pillY + 9, 0xFFEAE6E0);
            graphics.fill(pillX + textW + 2, pillY - 1, pillX + textW + 3, pillY + 9, 0xFFEAE6E0);
            graphics.fill(pillX - 2, pillY - 1, pillX + textW + 2, pillY + 8, 0xFF1B1917);
            graphics.text(this.font, label, pillX, pillY, progress > 0.0f ? 0xFFF2A83B : 0xFF7D7469, false);
        }

        // Keep Bio-Splicer morph button label live as ContainerData syncs
        if (this.menu instanceof com.prehistorica.machine.BioSplicerMenu) {
            for (var child : this.children()) {
                if (child instanceof net.minecraft.client.gui.components.Button btn) {
                    btn.setMessage(morphButtonLabel());
                }
            }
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
        // Crisp title positioned cleanly inside the top header plaque
        int titleX = 23;
        graphics.text(this.font, this.title, titleX, 5, theme.titleColor, true);

        // Clean matching "Inventory" label above the player inventory slots
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, theme.invLabelColor, false);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractContents(graphics, mouseX, mouseY, partialTick);
        if (!this.menu.getCarried().isEmpty() || this.hoveredSlot != null) {
            return;
        }

        int relX = mouseX - this.leftPos;
        int relY = mouseY - this.topPos;

        // Bio-Splicer morph selector hover tooltip
        if (this.menu instanceof com.prehistorica.machine.BioSplicerMenu && relX >= 70 && relX < 104 && relY >= 55 && relY < 69) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(
                    Component.translatable("gui.prehistorica.bio_splicer.morph_tooltip").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.prehistorica.bio_splicer.morph_hint").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }

        // Fuel gauge hover tooltip
        if (relX >= theme.fuelX && relX < theme.fuelX + 16 && relY >= theme.fuelY && relY < theme.fuelY + 14) {
            if (this.menu.isLit()) {
                int pct = Math.round(this.menu.getBurnProgress() * 100.0f);
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.translatable("gui.prehistorica.machine.power_active", pct).withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.prehistorica.machine.energized").withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            } else {
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.translatable("gui.prehistorica.machine.no_power").withStyle(ChatFormatting.YELLOW),
                        Component.translatable(theme.fuelHint).withStyle(ChatFormatting.GRAY)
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
                        Component.translatable("gui.prehistorica.machine.progress", pct).withStyle(ChatFormatting.AQUA),
                        Component.translatable(theme.workingHint).withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            } else {
                graphics.setComponentTooltipForNextFrame(this.font, List.of(
                        Component.translatable("gui.prehistorica.machine.idle").withStyle(ChatFormatting.WHITE),
                        Component.translatable("gui.prehistorica.machine.idle_hint").withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
            }
        }
    }
}
