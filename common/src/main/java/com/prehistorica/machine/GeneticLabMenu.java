package com.prehistorica.machine;

import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;

public class GeneticLabMenu extends PrehistoricaMachineMenu {
    public GeneticLabMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(4), new SimpleContainerData(4));
    }

    public GeneticLabMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.GENETIC_LAB.get(), containerId, playerInventory, container, data, 4);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new Slot(container, GeneticLabBlockEntity.SLOT_SAMPLE, 44, 17));
        addSlot(new Slot(container, GeneticLabBlockEntity.SLOT_VIAL, 68, 17));
        addSlot(new FuelSlot(container, GeneticLabBlockEntity.SLOT_FUEL, 56, 53));
        addSlot(new OutputSlot(container, GeneticLabBlockEntity.SLOT_OUTPUT, 116, 35));
    }
}
