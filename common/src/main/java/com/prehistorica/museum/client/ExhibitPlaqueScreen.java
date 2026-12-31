package com.prehistorica.museum.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.museum.ExhibitPlaqueBlockEntity;
import com.prehistorica.museum.UpdateExhibitPlaquePayload;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Brushed dark-slate and antique-brass editor screen for writing custom text onto Exhibit Info Plaques.
 */
public class ExhibitPlaqueScreen extends Screen {
    private static final int PANEL_W = 264;
    private static final int PANEL_H = 168;

    private static final int COL_BRASS_DARK = 0xFF6B5022;
    private static final int COL_BRASS_MID = 0xFFB89242;
    private static final int COL_BRASS_LIGHT = 0xFFE3C471;
    private static final int COL_SLATE_OUTER = 0xFF1A2026;
    private static final int COL_SLATE_INNER = 0xFF232B33;
    private static final int COL_LABEL = 0xFFB9C4CF;
    private static final int[] LINE_COLORS = {0xFFFFE29A, 0xFFE8EEF2, 0xFFDCE5EC, 0xFFC7D5E0};
    private static final int[] MAX_LENGTHS = {28, 36, 36, 36};

    private final BlockPos pos;
    private final EditBox[] lineBoxes = new EditBox[ExhibitPlaqueBlockEntity.LINE_COUNT];
    private final String[] initialValues = new String[]{"", "", "", ""};
    private boolean loadedInitialValues = false;
    @Nullable
    private ClientInput savedPlayerInput = null;
    @Nullable
    private ClientInput lockedPlayerInput = null;

    public ExhibitPlaqueScreen(BlockPos pos) {
        super(Component.translatable("gui.prehistorica.plaque.title"));
        this.pos = pos;
    }

    private void lockPlayerMovement() {
        KeyMapping.releaseAll();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            if (lockedPlayerInput == null) {
                savedPlayerInput = mc.player.input;
                lockedPlayerInput = new ClientInput();
            }
            if (mc.player.input != lockedPlayerInput) {
                mc.player.input = lockedPlayerInput;
            }
        }
    }

    @Override
    protected void init() {
        lockPlayerMovement();
        if (!loadedInitialValues) {
            loadInitialText();
            loadedInitialValues = true;
        } else {
            for (int i = 0; i < ExhibitPlaqueBlockEntity.LINE_COUNT; i++) {
                if (lineBoxes[i] != null) {
                    initialValues[i] = lineBoxes[i].getValue();
                }
            }
        }

        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;
        int fieldX = px + 18;
        int fieldW = PANEL_W - 36;

        for (int i = 0; i < ExhibitPlaqueBlockEntity.LINE_COUNT; i++) {
            int fieldY = (i == 0) ? (py + 40) : (py + 76 + (i - 1) * 20);
            int maxLen = MAX_LENGTHS[i];
            Component hint = Component.translatable(i == 0
                    ? "gui.prehistorica.plaque.title_hint"
                    : "gui.prehistorica.plaque.line_hint");
            EditBox box = new EditBox(this.font, fieldX, fieldY, fieldW, 16, hint);
            box.setMaxLength(maxLen);
            box.setTextColor(LINE_COLORS[i]);
            box.setHint(hint);
            box.setValue(initialValues[i]);
            this.lineBoxes[i] = this.addRenderableWidget(box);
        }

        int btnY = py + PANEL_H - 26;
        int btnW = 72;
        int gap = 6;
        int totalBtnW = btnW * 3 + gap * 2;
        int bx = px + (PANEL_W - totalBtnW) / 2;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.prehistorica.plaque.clear"), btn -> {
            for (EditBox box : lineBoxes) {
                box.setValue("");
            }
            this.setFocused(lineBoxes[0]);
        }).bounds(bx, btnY, btnW, 18).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, btn -> this.onClose())
                .bounds(bx + btnW + gap, btnY, btnW, 18).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> saveAndClose())
                .bounds(bx + (btnW + gap) * 2, btnY, btnW, 18).build());

        this.setInitialFocus(lineBoxes[0]);
    }

    private void loadInitialText() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getBlockEntity(pos) instanceof ExhibitPlaqueBlockEntity be)) {
            return;
        }
        if (be.hasCustomText()) {
            String[] existing = be.getLinesCopy();
            for (int i = 0; i < ExhibitPlaqueBlockEntity.LINE_COUNT; i++) {
                initialValues[i] = existing[i];
            }
        } else if (be.hasSpecies()) {
            SpeciesDefinition def = SpeciesRegistry.byId(be.getSpeciesId());
            if (def != null) {
                initialValues[0] = ExhibitPlaqueBlockEntity.sanitizeLine(I18n.get("entity.prehistorica." + def.id()));
                initialValues[1] = ExhibitPlaqueBlockEntity.sanitizeLine(I18n.get("diet.prehistorica." + def.diet().name().toLowerCase()));
                initialValues[2] = ExhibitPlaqueBlockEntity.sanitizeLine(I18n.get("temperament.prehistorica." + def.temperament().name().toLowerCase()));
                initialValues[3] = ExhibitPlaqueBlockEntity.sanitizeLine(I18n.get("locomotion.prehistorica." + def.locomotion().name().toLowerCase()));
            }
        }
    }

    private void saveAndClose() {
        String l0 = ExhibitPlaqueBlockEntity.sanitizeLine(lineBoxes[0].getValue());
        String l1 = ExhibitPlaqueBlockEntity.sanitizeLine(lineBoxes[1].getValue());
        String l2 = ExhibitPlaqueBlockEntity.sanitizeLine(lineBoxes[2].getValue());
        String l3 = ExhibitPlaqueBlockEntity.sanitizeLine(lineBoxes[3].getValue());

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof ExhibitPlaqueBlockEntity be) {
            be.setLinesLocal(l0, l1, l2, l3);
        }
        Prehistorica.sendExhibitPlaqueUpdate(new UpdateExhibitPlaquePayload(pos, l0, l1, l2, l3));
        this.onClose();
    }

    private int focusedBoxIndex() {
        for (int i = 0; i < lineBoxes.length; i++) {
            if (lineBoxes[i] != null && lineBoxes[i].isFocused()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            this.onClose();
            return true;
        }
        int idx = focusedBoxIndex();
        if (event.isConfirmation()) {
            if (event.hasControlDown() || idx < 0 || idx >= lineBoxes.length - 1) {
                saveAndClose();
            } else {
                this.setFocused(lineBoxes[idx + 1]);
            }
            return true;
        }
        if (event.isDown() && idx >= 0 && idx < lineBoxes.length - 1) {
            this.setFocused(lineBoxes[idx + 1]);
            return true;
        }
        if (event.isUp() && idx > 0) {
            this.setFocused(lineBoxes[idx - 1]);
            return true;
        }
        super.keyPressed(event);
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        super.keyReleased(event);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        lockPlayerMovement();
    }

    @Override
    public void removed() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && lockedPlayerInput != null && mc.player.input == lockedPlayerInput && savedPlayerInput != null) {
            mc.player.input = savedPlayerInput;
        }
        savedPlayerInput = null;
        lockedPlayerInput = null;
        KeyMapping.releaseAll();
        super.removed();
    }

    @Override
    public boolean isInputCaptured() {
        return true;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        // Soft backdrop scrim
        graphics.fill(0, 0, this.width, this.height, 0x88080C10);

        // Antique brass outer bevel & slate interior
        graphics.fill(px - 2, py - 2, px + PANEL_W + 2, py + PANEL_H + 2, 0xCC0D1014);
        graphics.fill(px, py, px + PANEL_W, py + PANEL_H, COL_BRASS_DARK);
        graphics.fill(px + 1, py + 1, px + PANEL_W - 1, py + PANEL_H - 1, COL_BRASS_MID);
        graphics.fill(px + 2, py + 2, px + PANEL_W - 3, py + 3, COL_BRASS_LIGHT);
        graphics.fill(px + 2, py + 2, px + 3, py + PANEL_H - 3, COL_BRASS_LIGHT);
        graphics.fill(px + 4, py + 4, px + PANEL_W - 4, py + PANEL_H - 4, COL_SLATE_OUTER);
        graphics.fill(px + 6, py + 6, px + PANEL_W - 6, py + PANEL_H - 6, COL_SLATE_INNER);

        // Corner brass rivets
        drawRivet(graphics, px + 9, py + 9);
        drawRivet(graphics, px + PANEL_W - 12, py + 9);
        drawRivet(graphics, px + 9, py + PANEL_H - 12);
        drawRivet(graphics, px + PANEL_W - 12, py + PANEL_H - 12);

        // Header + gold divider
        graphics.centeredText(this.font, this.title, px + PANEL_W / 2, py + 12, 0xFFFFE29A);
        graphics.fill(px + 18, py + 24, px + PANEL_W - 18, py + 25, COL_BRASS_MID);

        // Field labels
        graphics.text(this.font, Component.translatable("gui.prehistorica.plaque.title_label"), px + 18, py + 30, COL_LABEL, false);
        graphics.text(this.font, Component.translatable("gui.prehistorica.plaque.lines_label"), px + 18, py + 65, COL_LABEL, false);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private static void drawRivet(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 3, y + 3, COL_BRASS_DARK);
        graphics.fill(x, y, x + 2, y + 2, COL_BRASS_MID);
        graphics.fill(x, y, x + 1, y + 1, COL_BRASS_LIGHT);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
