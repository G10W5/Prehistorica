package com.prehistorica.machine;

import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class FossilBenchBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_BONE_CHIP = 2;
    public static final int SLOT_SEDIMENT = 3;

    public FossilBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOSSIL_BENCH.get(), pos, state, 4, 160);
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
        ItemStack sedimentOut = items.get(SLOT_SEDIMENT);
        boolean sedimentSpace = sedimentOut.isEmpty() || (sedimentOut.is(ModItems.SEDIMENT_SAMPLE.get()) && sedimentOut.getCount() < sedimentOut.getMaxStackSize());
        ItemStack chipOut = items.get(SLOT_BONE_CHIP);
        boolean chipSpace = chipOut.isEmpty() || chipOut.getCount() < chipOut.getMaxStackSize();
        return sedimentSpace && chipSpace;
    }

    @Override
    protected void completeProcess() {
        ItemStack input = items.get(SLOT_INPUT);
        if (input.isEmpty() || level == null) {
            return;
        }
        input.shrink(1);

        List<SpeciesDefinition> allSpecies = new ArrayList<>(SpeciesRegistry.all());
        if (!allSpecies.isEmpty()) {
            SpeciesDefinition chosen = allSpecies.get(level.getRandom().nextInt(allSpecies.size()));
            Supplier<Item> chipItem = ModItems.boneChip(chosen.id());
            if (chipItem != null) {
                ItemStack chipStack = new ItemStack(chipItem.get());
                if (canInsertOutput(SLOT_BONE_CHIP, chipStack)) {
                    insertOutput(SLOT_BONE_CHIP, chipStack);
                }
            }
        }
        insertOutput(SLOT_SEDIMENT, new ItemStack(ModItems.SEDIMENT_SAMPLE.get()));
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
