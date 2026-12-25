package com.prehistorica.machine;

import com.prehistorica.flora.PrehistoricFlora;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.SporeDishItem;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class GeneticLabBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_SAMPLE = 0;
    public static final int SLOT_VIAL = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUT_START = 3;
    public static final int SLOT_OUT_COUNT = 9; // 3x3 output grid (slots 3..11)
    public static final int TOTAL_SLOTS = 12;

    public GeneticLabBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENETIC_LAB.get(), pos, state, TOTAL_SLOTS, 180);
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    public static boolean isValidSample(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModItems.SEDIMENT_SAMPLE.get())
                || stack.is(ModItems.AMBER_CHUNK.get())
                || stack.is(ModItems.PLANT_FOSSIL.get())) {
            return true;
        }
        return ModItems.speciesForBoneChip(stack.getItem()) != null;
    }

    public static boolean isValidContainer(ItemStack stack) {
        return stack.is(ModItems.EMPTY_VIAL.get()) || stack.is(ModItems.PETRI_DISH.get());
    }

    private boolean isPlantExtraction(ItemStack sample, ItemStack container) {
        return container.is(ModItems.PETRI_DISH.get())
                && (sample.is(ModItems.PLANT_FOSSIL.get()) || sample.is(ModItems.SEDIMENT_SAMPLE.get()));
    }

    private boolean isDinoExtraction(ItemStack sample, ItemStack container) {
        return container.is(ModItems.EMPTY_VIAL.get())
                && (sample.is(ModItems.SEDIMENT_SAMPLE.get())
                || sample.is(ModItems.AMBER_CHUNK.get())
                || ModItems.speciesForBoneChip(sample.getItem()) != null);
    }

    /**
     * Weighted DNA purity roll:
     *   - 82% typical:       10% - 25% (bell-centered around ~17%)
     *   -  8% rare degraded:  4% -  9%
     *   - 10% rare pristine: 26% - 35%
     * Amber chunks grant +4% bonus (clamped 4..35%), Sediment leans -2% (clamped 4..35%).
     */
    private static int rollBalancedDnaPurity(RandomSource random, int modifier) {
        float bucket = random.nextFloat();
        int base;
        if (bucket < 0.08f) {
            base = 4 + random.nextInt(6); // rare low: 4..9%
        } else if (bucket < 0.90f) {
            // Triangular bell curve over 10..25% (average 17.5%)
            base = 10 + random.nextInt(9) + random.nextInt(8);
        } else {
            base = 26 + random.nextInt(10); // rare high: 26..35%
        }
        return Math.clamp(base + modifier, 4, 35);
    }

    @Override
    protected boolean canProcess() {
        ItemStack sample = items.get(SLOT_SAMPLE);
        ItemStack container = items.get(SLOT_VIAL);
        if (!hasEmptySlotInRange(SLOT_OUT_START, SLOT_OUT_COUNT)) {
            return false;
        }
        return isDinoExtraction(sample, container) || isPlantExtraction(sample, container);
    }

    @Override
    protected void completeProcess() {
        if (level == null) {
            return;
        }
        ItemStack sample = items.get(SLOT_SAMPLE);
        ItemStack container = items.get(SLOT_VIAL);
        if (!canProcess()) {
            return;
        }

        RandomSource random = level.getRandom();
        if (isPlantExtraction(sample, container)) {
            PrehistoricFlora flora = PrehistoricFlora.random(random);
            sample.shrink(1);
            container.shrink(1);
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, SporeDishItem.createStack(flora.id()));
            return;
        }

        String boneSpecies = ModItems.speciesForBoneChip(sample.getItem());
        String speciesId;
        int quality;

        if (boneSpecies != null) {
            speciesId = boneSpecies;
            quality = rollBalancedDnaPurity(random, 0);
        } else {
            List<SpeciesDefinition> all = new ArrayList<>(SpeciesRegistry.all());
            speciesId = all.get(random.nextInt(all.size())).id();
            if (sample.is(ModItems.AMBER_CHUNK.get())) {
                quality = rollBalancedDnaPurity(random, 4);
            } else {
                quality = rollBalancedDnaPurity(random, -2);
            }
        }

        sample.shrink(1);
        container.shrink(1);
        insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, DnaVialItem.createStack(speciesId, quality));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.prehistorica.genetic_lab");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new GeneticLabMenu(containerId, playerInventory, this, this.data);
    }
}
