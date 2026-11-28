package com.prehistorica.machine;

import com.prehistorica.item.DnaVialItem;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class GeneticLabBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_SAMPLE = 0;
    public static final int SLOT_VIAL = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUTPUT = 3;

    public GeneticLabBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENETIC_LAB.get(), pos, state, 4, 200);
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    private boolean isValidSample(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModItems.SEDIMENT_SAMPLE.get()) || stack.is(ModItems.AMBER_CHUNK.get())) {
            return true;
        }
        return ModItems.speciesForBoneChip(stack.getItem()) != null;
    }

    @Override
    protected boolean canProcess() {
        ItemStack sample = items.get(SLOT_SAMPLE);
        ItemStack vial = items.get(SLOT_VIAL);
        ItemStack output = items.get(SLOT_OUTPUT);
        return isValidSample(sample) && vial.is(ModItems.EMPTY_VIAL.get()) && output.isEmpty();
    }

    @Override
    protected void completeProcess() {
        if (level == null) {
            return;
        }
        ItemStack sample = items.get(SLOT_SAMPLE);
        ItemStack vial = items.get(SLOT_VIAL);
        if (!canProcess()) {
            return;
        }

        RandomSource random = level.getRandom();
        String boneSpecies = ModItems.speciesForBoneChip(sample.getItem());
        String speciesId;
        int quality;

        if (boneSpecies != null) {
            speciesId = boneSpecies;
            quality = 35 + random.nextInt(31); // 35..65%
        } else {
            List<SpeciesDefinition> all = new ArrayList<>(SpeciesRegistry.all());
            speciesId = all.get(random.nextInt(all.size())).id();
            if (sample.is(ModItems.AMBER_CHUNK.get())) {
                quality = 55 + random.nextInt(31); // 55..85%
            } else {
                quality = 30 + random.nextInt(31); // 30..60%
            }
        }

        sample.shrink(1);
        vial.shrink(1);
        items.set(SLOT_OUTPUT, DnaVialItem.createStack(speciesId, quality));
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
