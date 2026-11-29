package com.prehistorica.machine;

import com.prehistorica.genetic.DnaData;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class BioSplicerBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_INPUT_A = 0;
    public static final int SLOT_INPUT_B = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUT_START = 3;
    public static final int SLOT_OUT_COUNT = 9; // 3x3 output grid (slots 3..11)
    public static final int TOTAL_SLOTS = 12;

    public BioSplicerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIO_SPLICER.get(), pos, state, TOTAL_SLOTS, 160);
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    public static boolean isValidInput(ItemStack stack) {
        return stack.is(ModItems.DNA_VIAL.get()) || stack.is(ModItems.HOST_EGG.get());
    }

    private boolean isVialSplice() {
        ItemStack a = items.get(SLOT_INPUT_A);
        ItemStack b = items.get(SLOT_INPUT_B);
        if (!a.is(ModItems.DNA_VIAL.get()) || !b.is(ModItems.DNA_VIAL.get())) {
            return false;
        }
        DnaData dnaA = DnaVialItem.getDna(a);
        DnaData dnaB = DnaVialItem.getDna(b);
        return dnaA != null && dnaB != null
                && dnaA.speciesId().equals(dnaB.speciesId())
                && (dnaA.quality() < 100 || dnaB.quality() < 100);
    }

    private boolean isEggFertilization() {
        ItemStack a = items.get(SLOT_INPUT_A);
        ItemStack b = items.get(SLOT_INPUT_B);
        if (a.is(ModItems.DNA_VIAL.get()) && b.is(ModItems.HOST_EGG.get())) {
            DnaData dna = DnaVialItem.getDna(a);
            return dna != null && dna.isViable();
        }
        if (b.is(ModItems.DNA_VIAL.get()) && a.is(ModItems.HOST_EGG.get())) {
            DnaData dna = DnaVialItem.getDna(b);
            return dna != null && dna.isViable();
        }
        return false;
    }

    @Override
    protected boolean canProcess() {
        if (!hasEmptySlotInRange(SLOT_OUT_START, SLOT_OUT_COUNT)) {
            return false;
        }
        return isVialSplice() || isEggFertilization();
    }

    @Override
    protected void completeProcess() {
        ItemStack a = items.get(SLOT_INPUT_A);
        ItemStack b = items.get(SLOT_INPUT_B);

        if (isVialSplice()) {
            DnaData dnaA = DnaVialItem.getDna(a);
            DnaData dnaB = DnaVialItem.getDna(b);
            if (dnaA != null && dnaB != null) {
                DnaData spliced = DnaData.splice(dnaA, dnaB);
                a.shrink(1);
                b.shrink(1);
                insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, DnaVialItem.createStack(spliced.speciesId(), spliced.quality()));
            }
        } else if (isEggFertilization()) {
            DnaData dna = a.is(ModItems.DNA_VIAL.get()) ? DnaVialItem.getDna(a) : DnaVialItem.getDna(b);
            if (dna != null && dna.isViable()) {
                a.shrink(1);
                b.shrink(1);
                insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, FertilizedEggItem.createStack(dna.speciesId(), dna.quality()));
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.prehistorica.bio_splicer");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BioSplicerMenu(containerId, playerInventory, this, this.data);
    }
}
