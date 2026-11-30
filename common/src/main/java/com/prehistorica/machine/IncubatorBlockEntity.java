package com.prehistorica.machine;

import com.prehistorica.genetic.DnaData;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class IncubatorBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_EGG = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int TOTAL_SLOTS = 3;

    public IncubatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INCUBATOR.get(), pos, state, TOTAL_SLOTS, 400);
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    private void syncEggBlockState() {
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            if (state.hasProperty(IncubatorBlock.HAS_EGG)) {
                boolean hasEgg = !items.get(SLOT_EGG).isEmpty() || !items.get(SLOT_OUTPUT).isEmpty();
                if (state.getValue(IncubatorBlock.HAS_EGG) != hasEgg) {
                    level.setBlock(worldPosition, state.setValue(IncubatorBlock.HAS_EGG, hasEgg), Block.UPDATE_ALL);
                }
            }
        }
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (slot == SLOT_EGG || slot == SLOT_OUTPUT) {
            syncEggBlockState();
        }
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = super.removeItem(slot, amount);
        if (slot == SLOT_EGG || slot == SLOT_OUTPUT) {
            syncEggBlockState();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = super.removeItemNoUpdate(slot);
        if (slot == SLOT_EGG || slot == SLOT_OUTPUT) {
            syncEggBlockState();
        }
        return removed;
    }

    @Override
    protected boolean canProcess() {
        syncEggBlockState();
        if (!items.get(SLOT_OUTPUT).isEmpty()) {
            return false;
        }
        ItemStack egg = items.get(SLOT_EGG);
        if (!egg.is(ModItems.FERTILIZED_EGG.get())) {
            return false;
        }
        DnaData dna = FertilizedEggItem.getDna(egg);
        return dna != null && ModEntities.bySpecies(dna.speciesId()) != null;
    }

    @Override
    protected int computeProcessDuration() {
        ItemStack egg = items.get(SLOT_EGG);
        DnaData dna = FertilizedEggItem.getDna(egg);
        if (dna == null) {
            return 400;
        }
        SpeciesDefinition def = SpeciesRegistry.byId(dna.speciesId());
        int base = def != null ? Math.max(300, def.gestationTicks() / 8) : 400;
        float speedBonus = 1.0f - ((dna.quality() - 50) * 0.004f);
        return Math.max(200, Math.round(base * speedBonus));
    }

    @Override
    protected void completeProcess() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack egg = items.get(SLOT_EGG);
        DnaData dna = FertilizedEggItem.getDna(egg);
        if (dna == null || !items.get(SLOT_OUTPUT).isEmpty()) {
            return;
        }
        if (ModEntities.bySpecies(dna.speciesId()) == null) {
            return;
        }

        egg.shrink(1);
        items.set(SLOT_OUTPUT, IncubatedEggItem.createStack(dna.speciesId(), dna.quality()));
        syncEggBlockState();

        serverLevel.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.9f, 1.15f);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5,
                10, 0.35, 0.35, 0.35, 0.04);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.prehistorica.incubator");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new IncubatorMenu(containerId, playerInventory, this, this.data);
    }
}
