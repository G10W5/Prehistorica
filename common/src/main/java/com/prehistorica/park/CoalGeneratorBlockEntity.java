package com.prehistorica.park;

import com.prehistorica.park.CoalGeneratorBlock.GeneratorStatus;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Backup Fuel Generator BlockEntity supporting Hoppers + automatic standby pausing when Solar/Redstone is active.
 */
public class CoalGeneratorBlockEntity extends AbstractPowerNodeBlockEntity implements Container {
    private final NonNullList<ItemStack> fuel = NonNullList.withSize(1, ItemStack.EMPTY);
    private int burnTime = 0;
    private boolean standby = false;
    private int syncCounter = 0;

    public CoalGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COAL_GENERATOR.get(), pos, state);
        this.syncCounter = Math.abs(pos.hashCode()) % 10;
    }

    @Override
    public NodeKind nodeKind() {
        return NodeKind.COAL_GEN;
    }

    @Override
    public Vec3 getTerminalOffset() {
        return new Vec3(0.5, 0.96, 0.5);
    }

    public static int getGeneratorFuelTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(ModItems.BIOTECH_FUEL.get())) {
            return 3200;
        }
        if (stack.is(Items.COAL_BLOCK)) {
            return 16000;
        }
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
            return 1600;
        }
        return 0;
    }

    public boolean hasActivePower() {
        return burnTime > 0 || getGeneratorFuelTicks(fuel.get(0)) > 0;
    }

    public int getFuelCount() {
        return fuel.get(0).getCount();
    }

    public boolean isStandby() {
        return standby;
    }

    public void setStandbyMode(boolean standby, boolean consumeReadyFuel) {
        this.standby = standby;
        if (!standby && consumeReadyFuel && burnTime <= 0 && !fuel.get(0).isEmpty()) {
            int ticks = getGeneratorFuelTicks(fuel.get(0));
            if (ticks > 0) {
                fuel.get(0).shrink(1);
                burnTime = ticks;
                setChanged();
            }
        }
    }

    public int insertFuel(ItemStack source, int maxCount) {
        int ticks = getGeneratorFuelTicks(source);
        if (ticks <= 0 || source.isEmpty()) {
            return 0;
        }
        ItemStack slot = fuel.get(0);
        int amount = Math.min(maxCount, source.getCount());
        if (slot.isEmpty()) {
            ItemStack copy = source.copy();
            copy.setCount(Math.min(amount, copy.getMaxStackSize()));
            fuel.set(0, copy);
            setChanged();
            return copy.getCount();
        }
        if (ItemStack.isSameItemSameComponents(slot, source)) {
            int space = slot.getMaxStackSize() - slot.getCount();
            int add = Math.min(space, amount);
            if (add > 0) {
                slot.grow(add);
                setChanged();
            }
            return add;
        }
        return 0;
    }

    public void syncStatusBlockState() {
        if (level == null || level.isClientSide()) {
            return;
        }
        GeneratorStatus desired;
        if (!hasActivePower()) {
            desired = GeneratorStatus.OFF;
        } else if (standby || !gridPowered) {
            desired = GeneratorStatus.STANDBY;
        } else {
            desired = GeneratorStatus.ACTIVE;
        }
        BlockState st = getBlockState();
        if (st.getBlock() instanceof CoalGeneratorBlock && st.getValue(CoalGeneratorBlock.STATUS) != desired) {
            level.setBlock(worldPosition, st.setValue(CoalGeneratorBlock.STATUS, desired), Block.UPDATE_ALL);
        }
    }

    public Component statusMessage() {
        int count = getFuelCount();
        String fuelName = fuel.get(0).isEmpty() ? "Fuel" : fuel.get(0).getHoverName().getString();
        if (!hasActivePower()) {
            return Component.literal("Coal Generator: OFF — Insert Coal, Coal Block, or Biotech Fuel");
        }
        if (standby || gridSource == GridSource.SOLAR || gridSource == GridSource.REDSTONE) {
            String why = gridSource == GridSource.SOLAR ? "Solar Active" : (gridSource == GridSource.REDSTONE ? "Redstone" : "Breaker OFF / Idle");
            return Component.literal("Coal Generator: STANDBY (" + why + ") · Stored: " + count + " " + fuelName);
        }
        int secs = Math.max(1, burnTime / 20);
        return Component.literal("Coal Generator: ACTIVE (" + secs + "s burn left) · Stored: " + count + " " + fuelName);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoalGeneratorBlockEntity gen) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!gen.standby && gen.burnTime > 0) {
            gen.burnTime--;
            if (gen.burnTime == 0) {
                ParkPowerGrid.recompute(serverLevel, pos);
            }
        }
        gen.syncCounter++;
        if (gen.syncCounter >= 10) {
            gen.syncCounter = 0;
            ParkPowerGrid.recompute(serverLevel, pos);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide()) {
            Containers.dropContents(level, pos, this);
        }
        super.preRemoveSideEffects(pos, state);
    }

    // --- Container (Hopper & Automation Support) ---

    @Override
    public int getContainerSize() {
        return fuel.size();
    }

    @Override
    public boolean isEmpty() {
        return fuel.get(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? fuel.get(0) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack res = ContainerHelper.removeItem(fuel, slot, amount);
        if (!res.isEmpty()) {
            setChanged();
            if (level instanceof ServerLevel sl) {
                ParkPowerGrid.recompute(sl, worldPosition);
            }
        }
        return res;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(fuel, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == 0) {
            fuel.set(0, stack);
            stack.limitSize(getMaxStackSize(stack));
            setChanged();
            if (level instanceof ServerLevel sl) {
                ParkPowerGrid.recompute(sl, worldPosition);
            }
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && getGeneratorFuelTicks(stack) > 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        fuel.clear();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, fuel);
        output.putInt("BurnTime", burnTime);
        output.putBoolean("Standby", standby);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fuel.clear();
        ContainerHelper.loadAllItems(input, fuel);
        burnTime = Mth.clamp(input.getIntOr("BurnTime", 0), 0, 200000);
        standby = input.getBooleanOr("Standby", false);
    }
}
