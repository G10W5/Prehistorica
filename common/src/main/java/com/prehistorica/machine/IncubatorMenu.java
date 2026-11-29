package com.prehistorica.machine;

import com.prehistorica.registry.ModItems;
import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class IncubatorMenu extends PrehistoricaMachineMenu {
    public IncubatorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(2), new SimpleContainerData(4));
    }

    public IncubatorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.INCUBATOR.get(), containerId, playerInventory, container, data, 2);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new PredicateSlot(container, IncubatorBlockEntity.SLOT_EGG, 80, 17,
                stack -> stack.is(ModItems.FERTILIZED_EGG.get())));
        addSlot(new FuelSlot(container, IncubatorBlockEntity.SLOT_FUEL, 80, 53));
    }
}
