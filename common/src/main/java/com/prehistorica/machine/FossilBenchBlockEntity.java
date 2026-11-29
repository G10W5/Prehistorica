package com.prehistorica.machine;

import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class FossilBenchBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUT_START = 2;
    public static final int SLOT_OUT_COUNT = 9; // 3x3 output grid (slots 2..10)
    public static final int TOTAL_SLOTS = 11;

    public FossilBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOSSIL_BENCH.get(), pos, state, TOTAL_SLOTS, 140);
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    @Override
    protected boolean canProcess() {
        ItemStack input = items.get(SLOT_INPUT);
        if (!input.is(ModItems.FOSSIL_BONES.get())) {
            return false;
        }
        // Stop automatically when the 3x3 output grid has no empty slot remaining
        return hasEmptySlotInRange(SLOT_OUT_START, SLOT_OUT_COUNT);
    }

    @Override
    protected void completeProcess() {
        ItemStack input = items.get(SLOT_INPUT);
        if (input.isEmpty() || level == null) {
            return;
        }
        input.shrink(1);

        RandomSource rand = level.getRandom();
        int roll = rand.nextInt(100);

        if (roll < 45) {
            // 45%: Viable Species Bone Chip (+ 35% bonus sediment sample)
            List<SpeciesDefinition> allSpecies = new ArrayList<>(SpeciesRegistry.all());
            if (!allSpecies.isEmpty()) {
                SpeciesDefinition chosen = allSpecies.get(rand.nextInt(allSpecies.size()));
                Supplier<Item> chipItem = ModItems.boneChip(chosen.id());
                if (chipItem != null) {
                    insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(chipItem.get()));
                }
            }
            if (rand.nextInt(100) < 35) {
                insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(ModItems.SEDIMENT_SAMPLE.get()));
            }
        } else if (roll < 65) {
            // 20%: Sediment Sample (still extractable in Genetic Lab)
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(ModItems.SEDIMENT_SAMPLE.get()));
        } else if (roll < 77) {
            // 12%: Regular Bone
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(Items.BONE));
        } else if (roll < 87) {
            // 10%: Flint
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(Items.FLINT));
        } else if (roll < 95) {
            // 8%: Gravel
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(Items.GRAVEL));
        } else {
            // 5%: Sand
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(Items.SAND));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.prehistorica.fossil_bench");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FossilBenchMenu(containerId, playerInventory, this, this.data);
    }
}
