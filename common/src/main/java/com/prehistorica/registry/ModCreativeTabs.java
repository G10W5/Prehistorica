package com.prehistorica.registry;

import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.platform.Platform;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public final class ModCreativeTabs {
    public static Supplier<CreativeModeTab> PREHISTORICA_TAB;

    private ModCreativeTabs() {
    }

    public static void register(Platform platform) {
        PREHISTORICA_TAB = platform.register(Registries.CREATIVE_MODE_TAB, "prehistorica", () ->
                platform.createCreativeTab(
                        Component.translatable("itemGroup.prehistorica"),
                        () -> new ItemStack(ModItems.AMBER_CHUNK.get()),
                        add -> {
                            add.accept(new ItemStack(ModItems.FIELD_JOURNAL.get()));
                            add.accept(new ItemStack(ModItems.FOSSILIFEROUS_DIRT.get()));
                            add.accept(new ItemStack(ModItems.FOSSILIFEROUS_SAND.get()));
                            add.accept(new ItemStack(ModItems.FOSSILIFEROUS_GRAVEL.get()));
                            add.accept(new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get()));
                            add.accept(new ItemStack(ModItems.AMBER_ORE.get()));
                            add.accept(new ItemStack(ModItems.AMBER_BLOCK.get()));

                            add.accept(new ItemStack(ModItems.FOSSIL_BENCH.get()));
                            add.accept(new ItemStack(ModItems.GENETIC_LAB.get()));
                            add.accept(new ItemStack(ModItems.BIO_SPLICER.get()));
                            add.accept(new ItemStack(ModItems.INCUBATOR.get()));
                            add.accept(new ItemStack(ModItems.FEEDING_TROUGH.get()));

                            add.accept(new ItemStack(ModItems.FOSSIL_BONES.get()));
                            add.accept(new ItemStack(ModItems.SEDIMENT_SAMPLE.get()));
                            add.accept(new ItemStack(ModItems.AMBER_CHUNK.get()));
                            add.accept(new ItemStack(ModItems.EMPTY_VIAL.get()));
                            add.accept(new ItemStack(ModItems.HOST_EGG.get()));
                            add.accept(new ItemStack(ModItems.NUTRIENT_PASTE.get()));
                            add.accept(new ItemStack(ModItems.BIOTECH_FUEL.get()));
                            add.accept(new ItemStack(ModItems.VET_KIT.get()));

                            for (SpeciesDefinition species : SpeciesRegistry.all()) {
                                String id = species.id();
                                var chip = ModItems.boneChip(id);
                                if (chip != null) {
                                    add.accept(new ItemStack(chip.get()));
                                }
                                add.accept(DnaVialItem.createStack(id, 100));
                                add.accept(FertilizedEggItem.createStack(id, 100));
                                var egg = ModItems.allSpawnEggs().get(id);
                                if (egg != null) {
                                    add.accept(new ItemStack(egg.get()));
                                }
                            }
                        }
                )
        );
    }
}
