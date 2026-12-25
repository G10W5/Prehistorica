package com.prehistorica.machine;

import com.prehistorica.flora.PrehistoricFlora;
import com.prehistorica.item.SporeDishItem;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BotanicalCultivatorBlockEntity extends AbstractPrehistoricaMachineBlockEntity {
    public static final int SLOT_SPORE = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUT_START = 2;
    public static final int SLOT_OUT_COUNT = 9; // 3x3 output grid (slots 2..10)
    public static final int TOTAL_SLOTS = 11;

    public BotanicalCultivatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOTANICAL_CULTIVATOR.get(), pos, state, TOTAL_SLOTS, 180);
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    public static int getCultivatorFuelTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(ModItems.NUTRIENT_PASTE.get())) {
            return 600;
        }
        if (stack.is(Items.BONE_MEAL)) {
            return 360;
        }
        return getFuelBurnTicks(stack);
    }

    public static boolean isCultivatorFuel(ItemStack stack) {
        return getCultivatorFuelTicks(stack) > 0;
    }

    @Override
    protected int fuelBurnTicks(ItemStack stack) {
        return getCultivatorFuelTicks(stack);
    }

    private void syncPlantBlockState() {
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            if (state.hasProperty(BotanicalCultivatorBlock.HAS_PLANT)) {
                boolean hasPlant = !items.get(SLOT_SPORE).isEmpty();
                if (state.getValue(BotanicalCultivatorBlock.HAS_PLANT) != hasPlant) {
                    level.setBlock(worldPosition, state.setValue(BotanicalCultivatorBlock.HAS_PLANT, hasPlant), Block.UPDATE_ALL);
                }
            }
        }
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (slot == SLOT_SPORE) {
            syncPlantBlockState();
        }
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = super.removeItem(slot, amount);
        if (slot == SLOT_SPORE) {
            syncPlantBlockState();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = super.removeItemNoUpdate(slot);
        if (slot == SLOT_SPORE) {
            syncPlantBlockState();
        }
        return removed;
    }

    @Override
    protected boolean canProcess() {
        syncPlantBlockState();
        ItemStack spore = items.get(SLOT_SPORE);
        if (!spore.is(ModItems.SPORE_DISH.get())) {
            return false;
        }
        PrehistoricFlora flora = PrehistoricFlora.byId(SporeDishItem.getPlantId(spore));
        if (flora == null) {
            return false;
        }
        return hasEmptySlotInRange(SLOT_OUT_START, SLOT_OUT_COUNT);
    }

    @Override
    protected void completeProcess() {
        ItemStack spore = items.get(SLOT_SPORE);
        if (!spore.is(ModItems.SPORE_DISH.get()) || level == null) {
            return;
        }
        PrehistoricFlora flora = PrehistoricFlora.byId(SporeDishItem.getPlantId(spore));
        if (flora == null) {
            return;
        }
        spore.shrink(1);
        syncPlantBlockState();

        insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, flora.createCultivatedOutput());
        // 50% chance to salvage the clean Petri Dish back!
        if (level.getRandom().nextBoolean()) {
            insertIntoRange(SLOT_OUT_START, SLOT_OUT_COUNT, new ItemStack(ModItems.PETRI_DISH.get()));
        }
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, worldPosition, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.8f, 1.15f);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.85, worldPosition.getZ() + 0.5,
                    8, 0.3, 0.25, 0.3, 0.02);
            for (var sp : serverLevel.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, new net.minecraft.world.phys.AABB(worldPosition).inflate(12.0))) {
                com.prehistorica.advancement.PrehistoricaAdvancements.grant(sp, "paleobotanist", "cultivated_flora");
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.prehistorica.botanical_cultivator");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BotanicalCultivatorMenu(containerId, playerInventory, this, this.data);
    }
}
