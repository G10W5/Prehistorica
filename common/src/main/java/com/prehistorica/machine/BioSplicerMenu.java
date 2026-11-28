package com.prehistorica.machine;

import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;

public class BioSplicerMenu extends PrehistoricaMachineMenu {
    public BioSplicerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(4), new SimpleContainerData(4));
    }

    public BioSplicerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.BIO_SPLICER.get(), containerId, playerInventory, container, data, 4);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new Slot(container, BioSplicerBlockEntity.SLOT_INPUT_A, 44, 17));
        addSlot(new Slot(container, BioSplicerBlockEntity.SLOT_INPUT_B, 68, 17));
        addSlot(new FuelSlot(container, BioSplicerBlockEntity.SLOT_FUEL, 56, 53));
        addSlot(new OutputSlot(container, BioSplicerBlockEntity.SLOT_OUTPUT, 116, 35));
    }
}
