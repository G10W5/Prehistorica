package com.prehistorica.registry;

import com.prehistorica.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * Single unified Prehistorica Creative Mode Tab with in-grid styled section headers
 * (Machinery & Park, Fossils & Lab Gear, Prehistoric Flora, Dinosaurs, Genetics & Eggs).
 */
public final class ModCreativeTabs {
    public static Supplier<CreativeModeTab> PREHISTORICA_TAB;

    private ModCreativeTabs() {
    }

    public static void register(Platform platform) {
        PREHISTORICA_TAB = platform.register(Registries.CREATIVE_MODE_TAB, "prehistorica", () ->
                platform.createCreativeTab(
                        Component.translatable("itemGroup.prehistorica"),
                        () -> new ItemStack(ModItems.AMBER_CHUNK.get()),
                        PrehistoricaCreativeSections::populateAllItems
                )
        );
    }
}
