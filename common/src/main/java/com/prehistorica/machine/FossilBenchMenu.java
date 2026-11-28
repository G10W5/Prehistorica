package com.prehistorica.machine;

import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;

public class FossilBenchMenu extends PrehistoricaMachineMenu {
    public FossilBenchMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(4), new SimpleContainerData(4));
    }

    public FossilBenchMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.FOSSIL_BENCH.get(), containerId, playerInventory, container, data, 4);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new Slot(container, FossilBenchBlockEntity.SLOT_INPUT, 56, 17));
        addSlot(new FuelSlot(container, FossilBenchBlockEntity.SLOT_FUEL, 56, 53));
        addSlot(new OutputSlot(container, FossilBenchBlockEntity.SLOT_BONE_CHIP, 116, 22));
        addSlot(new OutputSlot(container, FossilBenchBlockEntity.SLOT_SEDIMENT, 116, 48));
    }
}
