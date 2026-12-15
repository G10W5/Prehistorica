package com.prehistorica.machine;

import com.prehistorica.registry.ModItems;
import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;

public class GeneticLabMenu extends PrehistoricaMachineMenu {
    public GeneticLabMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(GeneticLabBlockEntity.TOTAL_SLOTS), new SimpleContainerData(4));
    }

    public GeneticLabMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.GENETIC_LAB.get(), containerId, playerInventory, container, data, GeneticLabBlockEntity.TOTAL_SLOTS);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new PredicateSlot(container, GeneticLabBlockEntity.SLOT_SAMPLE, 32, 17, GeneticLabBlockEntity::isValidSample));
        addSlot(new PredicateSlot(container, GeneticLabBlockEntity.SLOT_VIAL, 56, 17, GeneticLabBlockEntity::isValidContainer, Slot.Section.SECOND_INPUT));
        addSlot(new FuelSlot(container, GeneticLabBlockEntity.SLOT_FUEL, 44, 53));
        addOutputGrid3x3(GeneticLabBlockEntity.SLOT_OUT_START, 108, 17);
    }
}
