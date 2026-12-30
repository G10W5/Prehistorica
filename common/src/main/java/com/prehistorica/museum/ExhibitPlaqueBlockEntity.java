package com.prehistorica.museum;

import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ExhibitPlaqueBlockEntity extends AbstractExhibitBlockEntity {
    public static final int LINE_COUNT = 4;
    public static final int MAX_LINE_LENGTH = 36;

    private final String[] lines = new String[]{"", "", "", ""};

    public ExhibitPlaqueBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXHIBIT_PLAQUE.get(), pos, state);
    }

    public static String sanitizeLine(@Nullable String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), MAX_LINE_LENGTH));
        for (int i = 0; i < raw.length() && sb.length() < MAX_LINE_LENGTH; i++) {
            char c = raw.charAt(i);
            if (c >= 32 && c != 127) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public String getLine(int index) {
        if (index < 0 || index >= LINE_COUNT) {
            return "";
        }
        return lines[index];
    }

    public String[] getLinesCopy() {
        return new String[]{lines[0], lines[1], lines[2], lines[3]};
    }

    public boolean hasCustomText() {
        for (String line : lines) {
            if (!line.isBlank()) {
                return true;
            }
        }
        return false;
    }

    public void setLines(@Nullable String l0, @Nullable String l1, @Nullable String l2, @Nullable String l3) {
        this.lines[0] = sanitizeLine(l0);
        this.lines[1] = sanitizeLine(l1);
        this.lines[2] = sanitizeLine(l2);
        this.lines[3] = sanitizeLine(l3);
        setSpeciesIdQuiet("");
        syncToClients();
    }

    public void setLinesLocal(@Nullable String l0, @Nullable String l1, @Nullable String l2, @Nullable String l3) {
        this.lines[0] = sanitizeLine(l0);
        this.lines[1] = sanitizeLine(l1);
        this.lines[2] = sanitizeLine(l2);
        this.lines[3] = sanitizeLine(l3);
        setSpeciesIdQuiet("");
    }

    public void applySpeciesPreset(String speciesId) {
        for (int i = 0; i < LINE_COUNT; i++) {
            this.lines[i] = "";
        }
        setSpeciesId(speciesId);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < LINE_COUNT; i++) {
            if (!lines[i].isEmpty()) {
                output.putString("Line" + i, lines[i]);
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < LINE_COUNT; i++) {
            lines[i] = sanitizeLine(input.getStringOr("Line" + i, ""));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        List<String> stored = components.get(ModDataComponents.PLAQUE_LINES.get());
        if (stored != null) {
            for (int i = 0; i < LINE_COUNT; i++) {
                lines[i] = i < stored.size() ? sanitizeLine(stored.get(i)) : "";
            }
        } else {
            for (int i = 0; i < LINE_COUNT; i++) {
                lines[i] = "";
            }
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (hasCustomText()) {
            components.set(ModDataComponents.PLAQUE_LINES.get(), List.of(lines[0], lines[1], lines[2], lines[3]));
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        for (int i = 0; i < LINE_COUNT; i++) {
            output.discard("Line" + i);
        }
    }
}

