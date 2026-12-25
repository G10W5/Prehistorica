package com.prehistorica.machine;

import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;

public class BioSplicerMenu extends PrehistoricaMachineMenu {
    public BioSplicerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(BioSplicerBlockEntity.TOTAL_SLOTS), new SimpleContainerData(5));
    }

    public BioSplicerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.BIO_SPLICER.get(), containerId, playerInventory, container, data, BioSplicerBlockEntity.TOTAL_SLOTS);
    }

    public int getSelectedMorph() {
        return this.data.getCount() > 4 ? this.data.get(4) : -1;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == 0 && this.container instanceof BioSplicerBlockEntity be) {
            be.cycleSelectedMorph();
            return true;
        }
        return false;
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new PredicateSlot(container, BioSplicerBlockEntity.SLOT_INPUT_A, 32, 17, BioSplicerBlockEntity::isValidInput));
        addSlot(new PredicateSlot(container, BioSplicerBlockEntity.SLOT_INPUT_B, 56, 17, BioSplicerBlockEntity::isValidInput, Slot.Section.SECOND_INPUT));
        addSlot(new FuelSlot(container, BioSplicerBlockEntity.SLOT_FUEL, 44, 53));
        addOutputGrid3x3(BioSplicerBlockEntity.SLOT_OUT_START, 108, 17);
    }
}
