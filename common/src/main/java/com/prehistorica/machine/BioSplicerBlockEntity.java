package com.prehistorica.machine;

import com.prehistorica.advancement.PrehistoricaAdvancements;
import com.prehistorica.genetic.DnaData;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

public class BioSplicerBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_INPUT_A = 0;
    public static final int SLOT_INPUT_B = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUT_START = 3;
    public static final int SLOT_OUT_COUNT = 9; // 3x3 output grid (slots 3..11)
    public static final int TOTAL_SLOTS = 12;

    private int selectedMorph = -1; // -1 = Auto/Random, 0..3 = Explicit morph

    private final ContainerData splicerData = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 4 ? selectedMorph : BioSplicerBlockEntity.this.data.get(index);
        }

        @Override
        public void set(int index, int value) {
            if (index == 4) {
                selectedMorph = (value >= 0 && value <= 3) ? value : -1;
                setChanged();
            } else {
                BioSplicerBlockEntity.this.data.set(index, value);
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public BioSplicerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIO_SPLICER.get(), pos, state, TOTAL_SLOTS, 160);
    }

    public void cycleSelectedMorph() {
        selectedMorph = selectedMorph >= 3 ? -1 : selectedMorph + 1;
        setChanged();
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    private static boolean isHostEgg(ItemStack stack) {
        return stack.is(ModItems.HOST_EGG.get()) || stack.is(ModItems.DODO_EGG.get());
    }

    public static boolean isValidInput(ItemStack stack) {
        return stack.is(ModItems.DNA_VIAL.get()) || isHostEgg(stack);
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
        if (a.is(ModItems.DNA_VIAL.get()) && isHostEgg(b)) {
            DnaData dna = DnaVialItem.getDna(a);
            return dna != null && dna.isViable();
        }
        if (b.is(ModItems.DNA_VIAL.get()) && isHostEgg(a)) {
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
                if (selectedMorph >= 0 && selectedMorph <= 3) {
                    spliced = spliced.withMorph(selectedMorph);
                }
                a.shrink(1);
                b.shrink(1);
                insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, DnaVialItem.createStack(spliced));
                if (spliced.quality() >= 100 && this.level instanceof ServerLevel sl) {
                    for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, new AABB(this.worldPosition).inflate(12.0))) {
                        PrehistoricaAdvancements.grant(sp, "perfect_sequence", "sequenced_100");
                    }
                }
            }
        } else if (isEggFertilization()) {
            DnaData dna = a.is(ModItems.DNA_VIAL.get()) ? DnaVialItem.getDna(a) : DnaVialItem.getDna(b);
            if (dna != null && dna.isViable()) {
                DnaData out = (selectedMorph >= 0 && selectedMorph <= 3) ? dna.withMorph(selectedMorph) : dna;
                a.shrink(1);
                b.shrink(1);
                insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, FertilizedEggItem.createStack(out));
                if (this.level instanceof ServerLevel sl) {
                    for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, new AABB(this.worldPosition).inflate(12.0))) {
                        PrehistoricaAdvancements.grant(sp, "perfect_sequence", "sequenced_100");
                        if (out.hasMorph()) {
                            PrehistoricaAdvancements.grant(sp, "designer_genetics", "spliced_morph");
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("SelectedMorph", selectedMorph);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int m = input.getIntOr("SelectedMorph", -1);
        selectedMorph = (m >= 0 && m <= 3) ? m : -1;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.prehistorica.bio_splicer");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BioSplicerMenu(containerId, playerInventory, this, this.splicerData);
    }
}
