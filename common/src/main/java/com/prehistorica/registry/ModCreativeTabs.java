package com.prehistorica.registry;

import com.prehistorica.flora.PrehistoricFlora;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.item.SporeDishItem;
import com.prehistorica.platform.Platform;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * Organized multi-category Creative Mode Tabs for Prehistorica:
 *   1. World & Machines  — Field Journal, fossil deposits, amber, all 6 machines, tools & raw lab gear
 *   2. Prehistoric Flora — Ginkgo, Araucaria, Cycad wood sets, ground ferns/plants & Ancient Spore Dishes
 *   3. Genetics & Eggs   — Species Bone Chips, 100% DNA Vials, Fertilized Eggs & 3D Incubated Eggs
 *   4. Dinosaurs         — All Dinosaur Spawn Eggs
 */
public final class ModCreativeTabs {
    public static Supplier<CreativeModeTab> WORLD_MACHINES_TAB;
    public static Supplier<CreativeModeTab> FLORA_TAB;
    public static Supplier<CreativeModeTab> GENETICS_TAB;
    public static Supplier<CreativeModeTab> DINOSAURS_TAB;

    private ModCreativeTabs() {
    }

    public static void register(Platform platform) {
        WORLD_MACHINES_TAB = platform.register(Registries.CREATIVE_MODE_TAB, "prehistorica_machines", () ->
                platform.createCreativeTab(
                        Component.translatable("itemGroup.prehistorica.machines"),
                        () -> new ItemStack(ModItems.FOSSIL_BENCH.get()),
                        add -> {
                            add.accept(new ItemStack(ModItems.FIELD_JOURNAL.get()));
                            add.accept(new ItemStack(ModItems.FOSSIL_BENCH.get()));
                            add.accept(new ItemStack(ModItems.GENETIC_LAB.get()));
                            add.accept(new ItemStack(ModItems.BIO_SPLICER.get()));
                            add.accept(new ItemStack(ModItems.INCUBATOR.get()));
                            add.accept(new ItemStack(ModItems.BOTANICAL_CULTIVATOR.get()));
                            add.accept(new ItemStack(ModItems.FEEDING_TROUGH.get()));

                            add.accept(new ItemStack(ModItems.FOSSILIFEROUS_DIRT.get()));
                            add.accept(new ItemStack(ModItems.FOSSILIFEROUS_SAND.get()));
                            add.accept(new ItemStack(ModItems.FOSSILIFEROUS_GRAVEL.get()));
                            add.accept(new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get()));
                            add.accept(new ItemStack(ModItems.AMBER_ORE.get()));
                            add.accept(new ItemStack(ModItems.AMBER_BLOCK.get()));

                            add.accept(new ItemStack(ModItems.FOSSIL_BONES.get()));
                            add.accept(new ItemStack(ModItems.PLANT_FOSSIL.get()));
                            add.accept(new ItemStack(ModItems.SEDIMENT_SAMPLE.get()));
                            add.accept(new ItemStack(ModItems.AMBER_CHUNK.get()));
                            add.accept(new ItemStack(ModItems.EMPTY_VIAL.get()));
                            add.accept(new ItemStack(ModItems.PETRI_DISH.get()));
                            add.accept(new ItemStack(ModItems.HOST_EGG.get()));
                            add.accept(new ItemStack(ModItems.NUTRIENT_PASTE.get()));
                            add.accept(new ItemStack(ModItems.BIOTECH_FUEL.get()));
                            add.accept(new ItemStack(ModItems.VET_KIT.get()));
                        }
                )
        );

        FLORA_TAB = platform.register(Registries.CREATIVE_MODE_TAB, "prehistorica_flora", () ->
                platform.createCreativeTab(
                        Component.translatable("itemGroup.prehistorica.flora"),
                        () -> new ItemStack(ModItems.GINKGO_SAPLING.get()),
                        add -> {
                            add.accept(new ItemStack(ModItems.GINKGO_LOG.get()));
                            add.accept(new ItemStack(ModItems.GINKGO_PLANKS.get()));
                            add.accept(new ItemStack(ModItems.GINKGO_LEAVES.get()));
                            add.accept(new ItemStack(ModItems.GINKGO_SAPLING.get()));

                            add.accept(new ItemStack(ModItems.ARAUCARIA_LOG.get()));
                            add.accept(new ItemStack(ModItems.ARAUCARIA_PLANKS.get()));
                            add.accept(new ItemStack(ModItems.ARAUCARIA_LEAVES.get()));
                            add.accept(new ItemStack(ModItems.ARAUCARIA_SAPLING.get()));

                            add.accept(new ItemStack(ModItems.CYCAD_LOG.get()));
                            add.accept(new ItemStack(ModItems.CYCAD_PLANKS.get()));
                            add.accept(new ItemStack(ModItems.CYCAD_LEAVES.get()));
                            add.accept(new ItemStack(ModItems.CYCAD_SAPLING.get()));

                            add.accept(new ItemStack(ModItems.PREHISTORIC_FERN.get()));
                            add.accept(new ItemStack(ModItems.HORSETAIL.get()));
                            add.accept(new ItemStack(ModItems.CLUBMOSS.get()));

                            add.accept(new ItemStack(ModItems.PLANT_FOSSIL.get()));
                            add.accept(new ItemStack(ModItems.PETRI_DISH.get()));
                            for (PrehistoricFlora flora : PrehistoricFlora.all()) {
                                add.accept(SporeDishItem.createStack(flora.id()));
                            }
                        }
                )
        );

        GENETICS_TAB = platform.register(Registries.CREATIVE_MODE_TAB, "prehistorica_genetics", () ->
                platform.createCreativeTab(
                        Component.translatable("itemGroup.prehistorica.genetics"),
                        () -> DnaVialItem.createStack("tyrannosaurus", 100),
                        add -> {
                            // Grouped cleanly by type so rows line up neatly in the Creative grid!
                            for (SpeciesDefinition species : SpeciesRegistry.all()) {
                                var chip = ModItems.boneChip(species.id());
                                if (chip != null) {
                                    add.accept(new ItemStack(chip.get()));
                                }
                            }
                            for (SpeciesDefinition species : SpeciesRegistry.all()) {
                                add.accept(DnaVialItem.createStack(species.id(), 100));
                            }
                            for (SpeciesDefinition species : SpeciesRegistry.all()) {
                                add.accept(FertilizedEggItem.createStack(species.id(), 100));
                            }
                            for (SpeciesDefinition species : SpeciesRegistry.all()) {
                                add.accept(IncubatedEggItem.createStack(species.id(), 100));
                            }
                        }
                )
        );

        DINOSAURS_TAB = platform.register(Registries.CREATIVE_MODE_TAB, "prehistorica_dinosaurs", () ->
                platform.createCreativeTab(
                        Component.translatable("itemGroup.prehistorica.dinosaurs"),
                        () -> new ItemStack(ModItems.allSpawnEggs().get("tyrannosaurus").get()),
                        add -> {
                            for (SpeciesDefinition species : SpeciesRegistry.all()) {
                                var egg = ModItems.allSpawnEggs().get(species.id());
                                if (egg != null) {
                                    add.accept(new ItemStack(egg.get()));
                                }
                            }
                        }
                )
        );
    }
}
