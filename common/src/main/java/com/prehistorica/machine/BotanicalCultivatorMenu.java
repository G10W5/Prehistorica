package com.prehistorica.machine;

import com.prehistorica.registry.ModItems;
import com.prehistorica.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class BotanicalCultivatorMenu extends PrehistoricaMachineMenu {
    public BotanicalCultivatorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(BotanicalCultivatorBlockEntity.TOTAL_SLOTS), new SimpleContainerData(4));
    }

    public BotanicalCultivatorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.BOTANICAL_CULTIVATOR.get(), containerId, playerInventory, container, data, BotanicalCultivatorBlockEntity.TOTAL_SLOTS);
    }

    @Override
    protected void addMachineSlots() {
        addSlot(new PredicateSlot(container, BotanicalCultivatorBlockEntity.SLOT_SPORE, 44, 17,
                stack -> stack.is(ModItems.SPORE_DISH.get())));
        addSlot(new PredicateSlot(container, BotanicalCultivatorBlockEntity.SLOT_FUEL, 44, 53,
                BotanicalCultivatorBlockEntity::isCultivatorFuel));
        addOutputGrid3x3(BotanicalCultivatorBlockEntity.SLOT_OUT_START, 108, 17);
    }
}
