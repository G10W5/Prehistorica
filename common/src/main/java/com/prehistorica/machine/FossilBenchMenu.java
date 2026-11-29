package com.prehistorica.machine;

import com.prehistorica.registry.ModItems;
import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class FossilBenchMenu extends PrehistoricaMachineMenu {
    public FossilBenchMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(FossilBenchBlockEntity.TOTAL_SLOTS), new SimpleContainerData(4));
    }

    public FossilBenchMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.FOSSIL_BENCH.get(), containerId, playerInventory, container, data, FossilBenchBlockEntity.TOTAL_SLOTS);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new PredicateSlot(container, FossilBenchBlockEntity.SLOT_INPUT, 44, 17,
                stack -> stack.is(ModItems.FOSSIL_BONES.get())));
        addSlot(new FuelSlot(container, FossilBenchBlockEntity.SLOT_FUEL, 44, 53));
        addOutputGrid3x3(FossilBenchBlockEntity.SLOT_OUT_START, 108, 17);
    }
}
