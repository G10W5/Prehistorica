package com.prehistorica.machine;

import com.prehistorica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class AbstractPrehistoricaMachineBlockEntity extends BlockEntity implements Container, MenuProvider {
    protected final NonNullList<ItemStack> items;
    protected int burnTime = 0;
    protected int burnDuration = 0;
    protected int progress = 0;
    protected int maxProgress = 160;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> burnDuration;
                case 2 -> progress;
                case 3 -> maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTime = value;
                case 1 -> burnDuration = value;
                case 2 -> progress = value;
                case 3 -> maxProgress = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    protected AbstractPrehistoricaMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotCount, int defaultMaxProgress) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
        this.maxProgress = defaultMaxProgress;
    }

    protected abstract int fuelSlot();

    protected abstract boolean canProcess();

    protected abstract void completeProcess();

    protected int computeProcessDuration() {
        return maxProgress;
    }

    public static int getFuelBurnTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(ModItems.BIOTECH_FUEL.get())) {
            return 800;
        }
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
            return 300;
        }
        return 0;
    }

    public static boolean isFuel(ItemStack stack) {
        return getFuelBurnTicks(stack) > 0;
    }

    protected int fuelBurnTicks(ItemStack stack) {
        return getFuelBurnTicks(stack);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractPrehistoricaMachineBlockEntity be) {
        boolean wasLit = be.burnTime > 0;
        boolean dirty = false;

        if (be.burnTime > 0) {
            be.burnTime--;
        }

        boolean canWork = be.canProcess();
        if (canWork) {
            be.maxProgress = be.computeProcessDuration();
            if (be.burnTime <= 0) {
                ItemStack fuel = be.items.get(be.fuelSlot());
                int burn = be.fuelBurnTicks(fuel);
                if (burn > 0) {
                    be.burnTime = burn;
                    be.burnDuration = burn;
                    fuel.shrink(1);
                    dirty = true;
                }
            }

            if (be.burnTime > 0) {
                be.progress++;
                dirty = true;
                if (be.progress >= be.maxProgress) {
                    be.progress = 0;
                    be.completeProcess();
                }
            } else if (be.progress > 0) {
                be.progress = Math.max(0, be.progress - 2);
                dirty = true;
            }
        } else if (be.progress > 0) {
            be.progress = 0;
            dirty = true;
        }

        boolean isLit = be.burnTime > 0;
        if (wasLit != isLit) {
            dirty = true;
            BlockState current = level.getBlockState(pos);
            if (current.hasProperty(AbstractPrehistoricaMachineBlock.LIT)) {
                level.setBlock(pos, current.setValue(AbstractPrehistoricaMachineBlock.LIT, isLit), Block.UPDATE_ALL);
            }
        }

        if (dirty) {
            be.setChanged();
        }
    }

    protected boolean canInsertOutput(int slot, ItemStack toAdd) {
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(existing, toAdd)) {
            return false;
        }
        return existing.getCount() + toAdd.getCount() <= existing.getMaxStackSize();
    }

    protected void insertOutput(int slot, ItemStack toAdd) {
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) {
            items.set(slot, toAdd.copy());
        } else if (ItemStack.isSameItemSameComponents(existing, toAdd)) {
            existing.grow(toAdd.getCount());
        }
    }

    protected boolean hasEmptySlotInRange(int startSlot, int count) {
        for (int i = startSlot; i < startSlot + count && i < items.size(); i++) {
            if (items.get(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    protected boolean canInsertIntoRange(int startSlot, int count, ItemStack toAdd) {
        int remaining = toAdd.getCount();
        for (int i = startSlot; i < startSlot + count && i < items.size(); i++) {
            ItemStack existing = items.get(i);
            if (existing.isEmpty()) {
                return true;
            }
            if (ItemStack.isSameItemSameComponents(existing, toAdd)) {
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    remaining -= space;
                    if (remaining <= 0) {
                        return true;
                    }
                }
            }
        }
        return remaining <= 0;
    }

    protected boolean insertIntoRange(int startSlot, int count, ItemStack toAdd) {
        ItemStack copy = toAdd.copy();
        // First pass: merge into existing matching stacks
        for (int i = startSlot; i < startSlot + count && i < items.size() && !copy.isEmpty(); i++) {
            ItemStack existing = items.get(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, copy)) {
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, copy.getCount());
                    existing.grow(moved);
                    copy.shrink(moved);
                }
            }
        }
        // Second pass: place remainder into first empty slot
        for (int i = startSlot; i < startSlot + count && i < items.size() && !copy.isEmpty(); i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, copy.copy());
                copy.setCount(0);
            }
        }
        return copy.isEmpty();
    }

    // --- Container ---

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    // --- Persistence ---

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("BurnTime", burnTime);
        output.putInt("BurnDuration", burnDuration);
        output.putInt("Progress", progress);
        output.putInt("MaxProgress", maxProgress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        burnTime = input.getIntOr("BurnTime", 0);
        burnDuration = input.getIntOr("BurnDuration", 0);
        progress = input.getIntOr("Progress", 0);
        maxProgress = input.getIntOr("MaxProgress", 160);
    }
}
