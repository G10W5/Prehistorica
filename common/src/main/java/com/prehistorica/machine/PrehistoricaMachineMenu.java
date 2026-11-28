package com.prehistorica.machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class PrehistoricaMachineMenu extends AbstractContainerMenu {
    protected final Container container;
    protected final ContainerData data;
    private final int machineSlots;

    protected PrehistoricaMachineMenu(MenuType<?> menuType, int containerId, Inventory playerInventory, Container container, ContainerData data, int machineSlots) {
        super(menuType, containerId);
        this.container = container;
        this.data = data;
        this.machineSlots = machineSlots;

        addMachineSlots();
        addPlayerInventorySlots(playerInventory);
        addDataSlots(data);
    }

    protected abstract void addMachineSlots();

    public boolean isLit() {
        return data.get(0) > 0;
    }

    public float getBurnProgress() {
        int duration = data.get(1);
        if (duration <= 0) {
            return 0.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float) data.get(0) / (float) duration));
    }

    public float getWorkProgress() {
        int max = data.get(3);
        if (max <= 0) {
            return 0.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float) data.get(2) / (float) max));
    }

    private void addPlayerInventorySlots(Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < machineSlots) {
                if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!moveItemStackTo(stack, 0, machineSlots, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    protected static final class OutputSlot extends Slot {
        public OutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    protected static final class FuelSlot extends Slot {
        public FuelSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return AbstractPrehistoricaMachineBlockEntity.isFuel(stack);
        }
    }
}
