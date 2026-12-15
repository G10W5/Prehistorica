package com.prehistorica.park;

import com.prehistorica.park.AbstractPowerNodeBlockEntity.GridSource;
import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Container menu for the Coal Backup Generator console UI.
 * Displays live fuel burn progress, active/standby hybrid Solar mode, connected fence load, and fuel slot.
 */
public class CoalGeneratorMenu extends AbstractContainerMenu {
    public static final int DATA_COUNT = 5;

    private final Container container;
    private final ContainerData data;

    public CoalGeneratorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(1), new SimpleContainerData(DATA_COUNT));
    }

    public CoalGeneratorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.COAL_GENERATOR.get(), containerId);
        checkContainerSize(container, 1);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, 0, 28, 43, Slot.Section.FUEL) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CoalGeneratorBlockEntity.getGeneratorFuelTicks(stack) > 0;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18, Slot.Section.INVENTORY));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142, Slot.Section.HOTBAR));
        }

        this.addDataSlots(data);
    }

    public int getBurnTime() {
        return data.get(0);
    }

    public int getBurnDuration() {
        return data.get(1);
    }

    public boolean isBurning() {
        return getBurnTime() > 0;
    }

    public float getBurnProgress() {
        int dur = getBurnDuration();
        if (dur <= 0 || getBurnTime() <= 0) {
            return 0.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float) getBurnTime() / (float) dur));
    }

    public int getStatusId() {
        return data.get(2);
    }

    public GridSource getGridSource() {
        return GridSource.byId(data.get(3));
    }

    public int getConnectedPoles() {
        return Math.max(0, data.get(4));
    }

    public boolean hasFuelStored() {
        return !this.slots.get(0).getItem().isEmpty();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(stack, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (CoalGeneratorBlockEntity.getGeneratorFuelTicks(stack) > 0) {
                    if (!this.moveItemStackTo(stack, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < 28) {
                    if (!this.moveItemStackTo(stack, 28, 37, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, 1, 28, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == copy.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }
}
