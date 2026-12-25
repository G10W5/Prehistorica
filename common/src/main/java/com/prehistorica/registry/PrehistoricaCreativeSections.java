package com.prehistorica.registry;

import com.prehistorica.flora.PrehistoricFlora;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.item.SporeDishItem;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Organizes the single unified Prehistorica Creative Tab into cleanly separated
 * visual sections with full-width in-grid section headers:
 *   1. Machinery & Park
 *   2. Fossils & Lab Gear
 *   3. Prehistoric Flora
 *   4. Dinosaurs (20)
 *   5. Ancient Fish & Fauna (5)
 *   6. Genetics & Eggs
 */
public final class PrehistoricaCreativeSections {
    public record SectionHeader(String title, ItemStack icon, int accentColor) {}

    private record SectionDef(String title, ItemStack icon, int accentColor, List<ItemStack> items) {}

    public static final Set<String> NON_DINO_FAUNA = Set.of(
            "coelacanth", "trilobite", "dunkleosteus", "dodo", "dimetrodon"
    );

    private static final Map<Integer, SectionHeader> ROW_HEADERS = new HashMap<>();

    private PrehistoricaCreativeSections() {
    }

    public static boolean isPrehistoricaTab(@Nullable CreativeModeTab tab) {
        return tab != null
                && ModCreativeTabs.PREHISTORICA_TAB != null
                && tab == ModCreativeTabs.PREHISTORICA_TAB.get();
    }

    private static List<SectionDef> buildSections() {
        List<SectionDef> sections = new ArrayList<>();

        // 1. Machinery & Park Builder
        List<ItemStack> machines = new ArrayList<>();
        machines.add(new ItemStack(ModItems.FIELD_JOURNAL.get()));
        machines.add(new ItemStack(ModItems.FOSSIL_BENCH.get()));
        machines.add(new ItemStack(ModItems.GENETIC_LAB.get()));
        machines.add(new ItemStack(ModItems.BIO_SPLICER.get()));
        machines.add(new ItemStack(ModItems.INCUBATOR.get()));
        machines.add(new ItemStack(ModItems.BOTANICAL_CULTIVATOR.get()));
        machines.add(new ItemStack(ModItems.FEEDING_TROUGH.get()));
        machines.add(new ItemStack(ModItems.ELECTRIC_FENCE_POLE.get()));
        machines.add(new ItemStack(ModItems.ELECTRIC_WIRE_SPOOL.get()));
        machines.add(new ItemStack(ModItems.PARK_SECURITY_GATE.get()));
        machines.add(new ItemStack(ModItems.WOODEN_POWER_POLE.get()));
        machines.add(new ItemStack(ModItems.METAL_POWER_POLE.get()));
        machines.add(new ItemStack(ModItems.SOLAR_GENERATOR.get()));
        machines.add(new ItemStack(ModItems.COAL_GENERATOR.get()));
        machines.add(new ItemStack(ModItems.POWER_BREAKER.get()));
        machines.add(new ItemStack(ModItems.REINFORCED_GLASS.get()));
        machines.add(new ItemStack(ModItems.AMBER_LANTERN.get()));
        machines.add(new ItemStack(ModItems.STRAW_NEST.get()));
        machines.add(new ItemStack(ModItems.PARK_WARNING_SIGN.get()));
        machines.add(new ItemStack(ModItems.DINO_WHISTLE.get()));
        machines.add(new ItemStack(ModItems.TRANQ_ARROW.get()));
        machines.add(new ItemStack(ModItems.PREHISTORIC_SADDLE.get()));
        machines.add(new ItemStack(ModItems.MUSEUM_PEDESTAL.get()));
        machines.add(new ItemStack(ModItems.FOSSIL_SKULL_DISPLAY.get()));
        machines.add(new ItemStack(ModItems.EXHIBIT_PLAQUE.get()));
        machines.add(new ItemStack(ModItems.VIEWING_RAILING.get()));
        machines.add(new ItemStack(ModItems.PARK_BENCH.get()));
        machines.add(new ItemStack(ModItems.CONCRETE_PARK_PATH.get()));
        machines.add(new ItemStack(ModItems.UNDERWATER_FEEDER.get()));
        sections.add(new SectionDef("creative.prehistorica.section.park", new ItemStack(ModItems.ELECTRIC_FENCE_POLE.get()), 0xFFD49838, machines));

        // 2. Fossils & Lab Gear
        List<ItemStack> fossils = new ArrayList<>();
        fossils.add(new ItemStack(ModItems.FOSSILIFEROUS_DIRT.get()));
        fossils.add(new ItemStack(ModItems.FOSSILIFEROUS_SAND.get()));
        fossils.add(new ItemStack(ModItems.FOSSILIFEROUS_GRAVEL.get()));
        fossils.add(new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get()));
        fossils.add(new ItemStack(ModItems.AMBER_ORE.get()));
        fossils.add(new ItemStack(ModItems.AMBER_BLOCK.get()));
        fossils.add(new ItemStack(ModItems.FOSSIL_BONES.get()));
        fossils.add(new ItemStack(ModItems.PLANT_FOSSIL.get()));
        fossils.add(new ItemStack(ModItems.SEDIMENT_SAMPLE.get()));
        fossils.add(new ItemStack(ModItems.AMBER_CHUNK.get()));
        fossils.add(new ItemStack(ModItems.EMPTY_VIAL.get()));
        fossils.add(new ItemStack(ModItems.PETRI_DISH.get()));
        fossils.add(new ItemStack(ModItems.HOST_EGG.get()));
        fossils.add(new ItemStack(ModItems.DODO_EGG.get()));
        fossils.add(new ItemStack(ModItems.DODO_FEATHER.get()));
        fossils.add(new ItemStack(ModItems.PREHISTORIC_SCALES.get()));
        fossils.add(new ItemStack(ModItems.RAW_PREHISTORIC_MEAT.get()));
        fossils.add(new ItemStack(ModItems.COOKED_PREHISTORIC_MEAT.get()));
        fossils.add(new ItemStack(ModItems.NUTRIENT_PASTE.get()));
        fossils.add(new ItemStack(ModItems.BIOTECH_FUEL.get()));
        fossils.add(new ItemStack(ModItems.DNA_SYRINGE.get()));
        fossils.add(new ItemStack(ModItems.VET_KIT.get()));
        sections.add(new SectionDef("creative.prehistorica.section.fossils", new ItemStack(ModItems.AMBER_CHUNK.get()), 0xFFC29B64, fossils));

        // 3. Prehistoric Flora
        List<ItemStack> flora = new ArrayList<>();
        flora.add(new ItemStack(ModItems.GINKGO_LOG.get()));
        flora.add(new ItemStack(ModItems.GINKGO_PLANKS.get()));
        flora.add(new ItemStack(ModItems.GINKGO_LEAVES.get()));
        flora.add(new ItemStack(ModItems.GINKGO_SAPLING.get()));
        flora.add(new ItemStack(ModItems.ARAUCARIA_LOG.get()));
        flora.add(new ItemStack(ModItems.ARAUCARIA_PLANKS.get()));
        flora.add(new ItemStack(ModItems.ARAUCARIA_LEAVES.get()));
        flora.add(new ItemStack(ModItems.ARAUCARIA_SAPLING.get()));
        flora.add(new ItemStack(ModItems.CYCAD_LOG.get()));
        flora.add(new ItemStack(ModItems.CYCAD_PLANKS.get()));
        flora.add(new ItemStack(ModItems.CYCAD_LEAVES.get()));
        flora.add(new ItemStack(ModItems.CYCAD_SAPLING.get()));
        flora.add(new ItemStack(ModItems.PREHISTORIC_FERN.get()));
        flora.add(new ItemStack(ModItems.HORSETAIL.get()));
        flora.add(new ItemStack(ModItems.CLUBMOSS.get()));
        flora.add(new ItemStack(ModItems.TALL_TREE_FERN.get()));
        flora.add(new ItemStack(ModItems.WILLIAMSONIA.get()));
        flora.add(new ItemStack(ModItems.ARCHAEFRUCTUS.get()));
        flora.add(new ItemStack(ModItems.ZAMITES.get()));
        flora.add(new ItemStack(ModItems.COOKSONIA_CARPET.get()));
        for (PrehistoricFlora pf : PrehistoricFlora.all()) {
            flora.add(SporeDishItem.createStack(pf.id()));
        }
        sections.add(new SectionDef("creative.prehistorica.section.flora", new ItemStack(ModItems.GINKGO_SAPLING.get()), 0xFF62B454, flora));

        // 4. Dinosaurs
        List<ItemStack> dinos = new ArrayList<>();
        List<ItemStack> ancientFauna = new ArrayList<>();
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            var egg = ModItems.allSpawnEggs().get(species.id());
            if (egg != null) {
                if (com.prehistorica.species.SpeciesTraits.isNonDinoFauna(species.id())) {
                    ancientFauna.add(new ItemStack(egg.get()));
                } else {
                    dinos.add(new ItemStack(egg.get()));
                }
            }
        }
        sections.add(new SectionDef("creative.prehistorica.section.dinosaurs", new ItemStack(ModItems.allSpawnEggs().get("tyrannosaurus").get()), 0xFFD45A46, dinos));

        // 5. Ancient Fish & Fauna
        var coelEgg = ModItems.allSpawnEggs().get("coelacanth");
        ItemStack faunaIcon = coelEgg != null ? new ItemStack(coelEgg.get()) : new ItemStack(ModItems.AMBER_CHUNK.get());
        sections.add(new SectionDef("creative.prehistorica.section.fauna", faunaIcon, 0xFF3E98C8, ancientFauna));

        // 6. Genetics & Eggs (Bone Chips, 100% DNA Vials, Fertilized Eggs, 3D Incubated Eggs)
        List<ItemStack> genetics = new ArrayList<>();
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            var chip = ModItems.boneChip(species.id());
            if (chip != null) {
                genetics.add(new ItemStack(chip.get()));
            }
        }
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            genetics.add(DnaVialItem.createStack(species.id(), 100));
        }
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            genetics.add(FertilizedEggItem.createStack(species.id(), 100));
        }
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            genetics.add(IncubatedEggItem.createStack(species.id(), 100));
        }
        sections.add(new SectionDef("creative.prehistorica.section.genetics", DnaVialItem.createStack("velociraptor", 100), 0xFF42B8C6, genetics));

        return sections;
    }

    /** Populates the vanilla CreativeModeTab registry list (real items only, no empties). */
    public static void populateAllItems(Consumer<ItemStack> add) {
        for (SectionDef sec : buildSections()) {
            for (ItemStack stack : sec.items()) {
                if (!stack.isEmpty()) {
                    add.accept(stack);
                }
            }
        }
    }

    /**
     * Builds the 9-column-aligned client grid with full-width header rows recorded in {@link #ROW_HEADERS}.
     */
    public static List<ItemStack> buildSectionedGrid() {
        ROW_HEADERS.clear();
        List<ItemStack> grid = new ArrayList<>();
        for (SectionDef sec : buildSections()) {
            int rem = grid.size() % 9;
            if (rem != 0) {
                for (int i = rem; i < 9; i++) {
                    grid.add(ItemStack.EMPTY);
                }
            }
            int headerRow = grid.size() / 9;
            ROW_HEADERS.put(headerRow, new SectionHeader(sec.title(), sec.icon(), sec.accentColor()));
            for (int c = 0; c < 9; c++) {
                grid.add(ItemStack.EMPTY);
            }
            for (ItemStack stack : sec.items()) {
                grid.add(stack);
            }
            int remAfter = grid.size() % 9;
            if (remAfter != 0) {
                for (int i = remAfter; i < 9; i++) {
                    grid.add(ItemStack.EMPTY);
                }
            }
        }
        return grid;
    }

    @Nullable
    public static SectionHeader headerForRow(int row) {
        return ROW_HEADERS.get(row);
    }
}
