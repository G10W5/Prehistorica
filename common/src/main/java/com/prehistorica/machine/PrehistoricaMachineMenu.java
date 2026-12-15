package com.prehistorica.machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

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

    protected void addOutputGrid3x3(int startSlot, int startX, int startY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new OutputSlot(container, startSlot + row * 3 + col, startX + col * 18, startY + row * 18));
            }
        }
    }

    public int getMachineSlotCount() {
        return machineSlots;
    }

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
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18, Slot.Section.INVENTORY));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142, Slot.Section.HOTBAR));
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
                // Moving FROM machine slot -> player inventory
                if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Moving FROM player inventory -> smart routing into matching machine slots!
                boolean moved = false;

                // 1. If the item is fuel, route straight to FuelSlot(s)
                if (AbstractPrehistoricaMachineBlockEntity.isFuel(stack)) {
                    for (int i = 0; i < machineSlots; i++) {
                        if (slots.get(i) instanceof FuelSlot && slots.get(i).mayPlace(stack)) {
                            if (moveItemStackTo(stack, i, i + 1, false)) {
                                moved = true;
                                break;
                            }
                        }
                    }
                }

                // 2. Otherwise route ONLY into non-output, non-fuel slots that accept this item
                if (!moved) {
                    for (int i = 0; i < machineSlots; i++) {
                        Slot target = slots.get(i);
                        if (!(target instanceof OutputSlot) && !(target instanceof FuelSlot) && target.mayPlace(stack)) {
                            if (moveItemStackTo(stack, i, i + 1, false)) {
                                moved = true;
                                if (stack.isEmpty()) {
                                    break;
                                }
                            }
                        }
                    }
                }

                // 3. Fallback: swap between main inventory and hotbar if it doesn't belong in this machine
                if (!moved) {
                    int invEnd = machineSlots + 27;
                    if (index < invEnd) {
                        if (!moveItemStackTo(stack, invEnd, slots.size(), false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!moveItemStackTo(stack, machineSlots, invEnd, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }

    protected static final class PredicateSlot extends Slot {
        private final Predicate<ItemStack> filter;

        public PredicateSlot(Container container, int slot, int x, int y, Predicate<ItemStack> filter) {
            this(container, slot, x, y, filter, Slot.Section.INPUT);
        }

        public PredicateSlot(Container container, int slot, int x, int y, Predicate<ItemStack> filter, Slot.Section section) {
            super(container, slot, x, y, section);
            this.filter = filter;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return filter.test(stack);
        }
    }

    protected static final class OutputSlot extends Slot {
        public OutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.RESULT);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    protected static final class FuelSlot extends Slot {
        public FuelSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.FUEL);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return AbstractPrehistoricaMachineBlockEntity.isFuel(stack);
        }
    }
}
