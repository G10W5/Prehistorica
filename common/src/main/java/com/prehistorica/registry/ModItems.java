package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.item.DinoSpawnEggItem;
import com.prehistorica.item.DinoWhistleItem;
import com.prehistorica.item.DnaSyringeItem;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.ElectricWireSpoolItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.item.PrehistoricSaddleItem;
import com.prehistorica.item.SporeDishItem;
import com.prehistorica.item.VetKitItem;
import com.prehistorica.platform.Platform;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.level.block.Block;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ModItems {
    public static Supplier<Item> FOSSILIFEROUS_DIRT;
    public static Supplier<Item> FOSSILIFEROUS_SAND;
    public static Supplier<Item> FOSSILIFEROUS_GRAVEL;
    public static Supplier<Item> DEEPSLATE_FOSSIL_DEPOSIT;
    public static Supplier<Item> AMBER_ORE;
    public static Supplier<Item> AMBER_BLOCK;

    public static Supplier<Item> FOSSIL_BENCH;
    public static Supplier<Item> GENETIC_LAB;
    public static Supplier<Item> BIO_SPLICER;
    public static Supplier<Item> INCUBATOR;
    public static Supplier<Item> BOTANICAL_CULTIVATOR;
    public static Supplier<Item> FEEDING_TROUGH;

    // Park Builder Kit (v0.9.0 + v1.1.0)
    public static Supplier<Item> ELECTRIC_FENCE; // Legacy hidden block
    public static Supplier<Item> ELECTRIC_FENCE_POLE;
    public static Supplier<Item> WOODEN_POWER_POLE;
    public static Supplier<Item> METAL_POWER_POLE;
    public static Supplier<Item> ELECTRIC_WIRE_SPOOL;
    public static Supplier<Item> COAL_GENERATOR;
    public static Supplier<Item> SOLAR_GENERATOR;
    public static Supplier<Item> POWER_BREAKER;
    public static Supplier<Item> PARK_SECURITY_GATE;
    public static Supplier<Item> REINFORCED_GLASS;
    public static Supplier<Item> AMBER_LANTERN;
    public static Supplier<Item> STRAW_NEST;
    public static Supplier<Item> PARK_WARNING_SIGN;
    public static Supplier<Item> DINO_WHISTLE;

    // Prehistoric Flora Block Items
    public static Supplier<Item> GINKGO_LOG;
    public static Supplier<Item> GINKGO_PLANKS;
    public static Supplier<Item> GINKGO_LEAVES;
    public static Supplier<Item> GINKGO_SAPLING;

    public static Supplier<Item> ARAUCARIA_LOG;
    public static Supplier<Item> ARAUCARIA_PLANKS;
    public static Supplier<Item> ARAUCARIA_LEAVES;
    public static Supplier<Item> ARAUCARIA_SAPLING;

    public static Supplier<Item> CYCAD_LOG;
    public static Supplier<Item> CYCAD_PLANKS;
    public static Supplier<Item> CYCAD_LEAVES;
    public static Supplier<Item> CYCAD_SAPLING;

    public static Supplier<Item> PREHISTORIC_FERN;
    public static Supplier<Item> HORSETAIL;
    public static Supplier<Item> CLUBMOSS;
    public static Supplier<Item> TALL_TREE_FERN;
    public static Supplier<Item> WILLIAMSONIA;
    public static Supplier<Item> ARCHAEFRUCTUS;
    public static Supplier<Item> ZAMITES;
    public static Supplier<Item> COOKSONIA_CARPET;

    public static Supplier<Item> FIELD_JOURNAL;
    public static Supplier<Item> FOSSIL_BONES;
    public static Supplier<Item> PLANT_FOSSIL;
    public static Supplier<Item> SEDIMENT_SAMPLE;
    public static Supplier<Item> AMBER_CHUNK;
    public static Supplier<Item> EMPTY_VIAL;
    public static Supplier<Item> DNA_VIAL;
    public static Supplier<Item> PETRI_DISH;
    public static Supplier<Item> SPORE_DISH;
    public static Supplier<Item> HOST_EGG;
    public static Supplier<Item> FERTILIZED_EGG;
    public static Supplier<Item> INCUBATED_EGG;
    public static Supplier<Item> NUTRIENT_PASTE;
    public static Supplier<Item> BIOTECH_FUEL;
    public static Supplier<Item> VET_KIT;
    public static Supplier<Item> TRANQ_ARROW;

    // Museum & Visitor Center Block Items (v1.2.0)
    public static Supplier<Item> MUSEUM_PEDESTAL;
    public static Supplier<Item> FOSSIL_SKULL_DISPLAY;
    public static Supplier<Item> EXHIBIT_PLAQUE;
    public static Supplier<Item> VIEWING_RAILING;
    public static Supplier<Item> PARK_BENCH;
    public static Supplier<Item> CONCRETE_PARK_PATH;
    public static Supplier<Item> UNDERWATER_FEEDER;

    // Gameplay Depth Items (v1.2.0)
    public static Supplier<Item> PREHISTORIC_SADDLE;
    public static Supplier<Item> DNA_SYRINGE;
    public static Supplier<Item> RAW_PREHISTORIC_MEAT;
    public static Supplier<Item> COOKED_PREHISTORIC_MEAT;
    public static Supplier<Item> DODO_FEATHER;
    public static Supplier<Item> DODO_EGG;
    public static Supplier<Item> PREHISTORIC_SCALES;

    private static final Map<String, Supplier<Item>> BONE_CHIPS = new LinkedHashMap<>();
    private static final Map<String, Supplier<Item>> SPAWN_EGGS = new LinkedHashMap<>();

    private ModItems() {
    }

    public static void register(Platform platform) {
        FOSSILIFEROUS_DIRT = registerBlockItem(platform, "fossiliferous_dirt", ModBlocks.FOSSILIFEROUS_DIRT);
        FOSSILIFEROUS_SAND = registerBlockItem(platform, "fossiliferous_sand", ModBlocks.FOSSILIFEROUS_SAND);
        FOSSILIFEROUS_GRAVEL = registerBlockItem(platform, "fossiliferous_gravel", ModBlocks.FOSSILIFEROUS_GRAVEL);
        DEEPSLATE_FOSSIL_DEPOSIT = registerBlockItem(platform, "deepslate_fossil_deposit", ModBlocks.DEEPSLATE_FOSSIL_DEPOSIT);
        AMBER_ORE = registerBlockItem(platform, "amber_ore", ModBlocks.AMBER_ORE);
        AMBER_BLOCK = registerBlockItem(platform, "amber_block", ModBlocks.AMBER_BLOCK);

        FOSSIL_BENCH = registerBlockItem(platform, "fossil_bench", ModBlocks.FOSSIL_BENCH);
        GENETIC_LAB = registerBlockItem(platform, "genetic_lab", ModBlocks.GENETIC_LAB);
        BIO_SPLICER = registerBlockItem(platform, "bio_splicer", ModBlocks.BIO_SPLICER);
        INCUBATOR = registerBlockItem(platform, "incubator", ModBlocks.INCUBATOR);
        BOTANICAL_CULTIVATOR = registerBlockItem(platform, "botanical_cultivator", ModBlocks.BOTANICAL_CULTIVATOR);
        FEEDING_TROUGH = registerBlockItem(platform, "feeding_trough", ModBlocks.FEEDING_TROUGH);

        ELECTRIC_FENCE = registerBlockItem(platform, "electric_fence", ModBlocks.ELECTRIC_FENCE);
        ELECTRIC_FENCE_POLE = registerBlockItem(platform, "electric_fence_pole", ModBlocks.ELECTRIC_FENCE_POLE);
        WOODEN_POWER_POLE = registerBlockItem(platform, "wooden_power_pole", ModBlocks.WOODEN_POWER_POLE);
        METAL_POWER_POLE = registerBlockItem(platform, "metal_power_pole", ModBlocks.METAL_POWER_POLE);
        COAL_GENERATOR = registerBlockItem(platform, "coal_generator", ModBlocks.COAL_GENERATOR);
        SOLAR_GENERATOR = registerBlockItem(platform, "solar_generator", ModBlocks.SOLAR_GENERATOR);
        POWER_BREAKER = registerBlockItem(platform, "power_breaker", ModBlocks.POWER_BREAKER);
        PARK_SECURITY_GATE = registerBlockItem(platform, "park_security_gate", ModBlocks.PARK_SECURITY_GATE);
        REINFORCED_GLASS = registerBlockItem(platform, "reinforced_glass", ModBlocks.REINFORCED_GLASS);
        AMBER_LANTERN = registerBlockItem(platform, "amber_lantern", ModBlocks.AMBER_LANTERN);
        STRAW_NEST = registerBlockItem(platform, "straw_nest", ModBlocks.STRAW_NEST);
        PARK_WARNING_SIGN = registerBlockItem(platform, "park_warning_sign", ModBlocks.PARK_WARNING_SIGN);

        GINKGO_LOG = registerBlockItem(platform, "ginkgo_log", ModBlocks.GINKGO_LOG);
        GINKGO_PLANKS = registerBlockItem(platform, "ginkgo_planks", ModBlocks.GINKGO_PLANKS);
        GINKGO_LEAVES = registerBlockItem(platform, "ginkgo_leaves", ModBlocks.GINKGO_LEAVES);
        GINKGO_SAPLING = registerBlockItem(platform, "ginkgo_sapling", ModBlocks.GINKGO_SAPLING);

        ARAUCARIA_LOG = registerBlockItem(platform, "araucaria_log", ModBlocks.ARAUCARIA_LOG);
        ARAUCARIA_PLANKS = registerBlockItem(platform, "araucaria_planks", ModBlocks.ARAUCARIA_PLANKS);
        ARAUCARIA_LEAVES = registerBlockItem(platform, "araucaria_leaves", ModBlocks.ARAUCARIA_LEAVES);
        ARAUCARIA_SAPLING = registerBlockItem(platform, "araucaria_sapling", ModBlocks.ARAUCARIA_SAPLING);

        CYCAD_LOG = registerBlockItem(platform, "cycad_log", ModBlocks.CYCAD_LOG);
        CYCAD_PLANKS = registerBlockItem(platform, "cycad_planks", ModBlocks.CYCAD_PLANKS);
        CYCAD_LEAVES = registerBlockItem(platform, "cycad_leaves", ModBlocks.CYCAD_LEAVES);
        CYCAD_SAPLING = registerBlockItem(platform, "cycad_sapling", ModBlocks.CYCAD_SAPLING);

        PREHISTORIC_FERN = registerBlockItem(platform, "prehistoric_fern", ModBlocks.PREHISTORIC_FERN);
        HORSETAIL = registerBlockItem(platform, "horsetail", ModBlocks.HORSETAIL);
        CLUBMOSS = registerBlockItem(platform, "clubmoss", ModBlocks.CLUBMOSS);
        TALL_TREE_FERN = registerBlockItem(platform, "tall_tree_fern", ModBlocks.TALL_TREE_FERN);
        WILLIAMSONIA = registerBlockItem(platform, "williamsonia", ModBlocks.WILLIAMSONIA);
        ARCHAEFRUCTUS = platform.register(Registries.ITEM, "archaefructus", () ->
                new PlaceOnWaterBlockItem(ModBlocks.ARCHAEFRUCTUS.get(),
                        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Prehistorica.id("archaefructus"))).useBlockDescriptionPrefix()));
        ZAMITES = registerBlockItem(platform, "zamites", ModBlocks.ZAMITES);
        COOKSONIA_CARPET = registerBlockItem(platform, "cooksonia_carpet", ModBlocks.COOKSONIA_CARPET);

        FIELD_JOURNAL = registerItem(platform, "field_journal", FieldJournalItem::new, new Item.Properties().stacksTo(1));
        DINO_WHISTLE = registerItem(platform, "dino_whistle", DinoWhistleItem::new, new Item.Properties().stacksTo(1));
        ELECTRIC_WIRE_SPOOL = registerItem(platform, "electric_wire_spool", ElectricWireSpoolItem::new, new Item.Properties().stacksTo(1).durability(16));
        FOSSIL_BONES = registerItem(platform, "fossil_bones", Item::new, new Item.Properties());
        PLANT_FOSSIL = registerItem(platform, "plant_fossil", Item::new, new Item.Properties());
        SEDIMENT_SAMPLE = registerItem(platform, "sediment_sample", Item::new, new Item.Properties());
        AMBER_CHUNK = registerItem(platform, "amber_chunk", Item::new, new Item.Properties());
        EMPTY_VIAL = registerItem(platform, "empty_vial", Item::new, new Item.Properties());
        DNA_VIAL = registerItem(platform, "dna_vial", DnaVialItem::new, new Item.Properties().stacksTo(1));
        PETRI_DISH = registerItem(platform, "petri_dish", Item::new, new Item.Properties());
        SPORE_DISH = registerItem(platform, "spore_dish", SporeDishItem::new, new Item.Properties().stacksTo(16));
        HOST_EGG = registerItem(platform, "host_egg", Item::new, new Item.Properties().stacksTo(16));
        FERTILIZED_EGG = registerItem(platform, "fertilized_egg", FertilizedEggItem::new, new Item.Properties().stacksTo(1));
        INCUBATED_EGG = registerItem(platform, "incubated_egg", IncubatedEggItem::new, new Item.Properties().stacksTo(1));
        NUTRIENT_PASTE = registerItem(platform, "nutrient_paste", Item::new, new Item.Properties());
        BIOTECH_FUEL = registerItem(platform, "biotech_fuel", Item::new, new Item.Properties());
        VET_KIT = registerItem(platform, "vet_kit", VetKitItem::new, new Item.Properties().stacksTo(16));
        TRANQ_ARROW = registerItem(platform, "tranq_arrow", com.prehistorica.item.TranqArrowItem::new, new Item.Properties());

        // Museum & Visitor Center Block Items (v1.2.0)
        MUSEUM_PEDESTAL = registerBlockItem(platform, "museum_pedestal", ModBlocks.MUSEUM_PEDESTAL);
        FOSSIL_SKULL_DISPLAY = registerBlockItem(platform, "fossil_skull_display", ModBlocks.FOSSIL_SKULL_DISPLAY);
        EXHIBIT_PLAQUE = registerBlockItem(platform, "exhibit_plaque", ModBlocks.EXHIBIT_PLAQUE);
        VIEWING_RAILING = registerBlockItem(platform, "viewing_railing", ModBlocks.VIEWING_RAILING);
        PARK_BENCH = registerBlockItem(platform, "park_bench", ModBlocks.PARK_BENCH);
        CONCRETE_PARK_PATH = registerBlockItem(platform, "concrete_park_path", ModBlocks.CONCRETE_PARK_PATH);
        UNDERWATER_FEEDER = registerBlockItem(platform, "underwater_feeder", ModBlocks.UNDERWATER_FEEDER);

        // Gameplay Depth Items (v1.2.0)
        PREHISTORIC_SADDLE = registerItem(platform, "prehistoric_saddle", PrehistoricSaddleItem::new, new Item.Properties().stacksTo(1));
        DNA_SYRINGE = registerItem(platform, "dna_syringe", DnaSyringeItem::new, new Item.Properties().stacksTo(1).durability(32));
        RAW_PREHISTORIC_MEAT = registerItem(platform, "raw_prehistoric_meat", Item::new,
                new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build()));
        COOKED_PREHISTORIC_MEAT = registerItem(platform, "cooked_prehistoric_meat", Item::new,
                new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.85f).build()));
        DODO_FEATHER = registerItem(platform, "dodo_feather", Item::new, new Item.Properties());
        DODO_EGG = registerItem(platform, "dodo_egg", Item::new, new Item.Properties().stacksTo(16));
        PREHISTORIC_SCALES = registerItem(platform, "prehistoric_scales", Item::new, new Item.Properties());

        BONE_CHIPS.clear();
        SPAWN_EGGS.clear();
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            String id = species.id();
            BONE_CHIPS.put(id, registerItem(platform, id + "_bone_chip", Item::new, new Item.Properties()));
            SPAWN_EGGS.put(id, registerItem(platform, id + "_spawn_egg", props -> new DinoSpawnEggItem(id, props), new Item.Properties()));
        }
    }

    public static Supplier<Item> boneChip(String speciesId) {
        return BONE_CHIPS.get(speciesId);
    }

    public static String speciesForBoneChip(Item item) {
        for (Map.Entry<String, Supplier<Item>> entry : BONE_CHIPS.entrySet()) {
            if (entry.getValue().get() == item) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static Map<String, Supplier<Item>> allBoneChips() {
        return Collections.unmodifiableMap(BONE_CHIPS);
    }

    public static Map<String, Supplier<Item>> allSpawnEggs() {
        return Collections.unmodifiableMap(SPAWN_EGGS);
    }

    private static Supplier<Item> registerBlockItem(Platform platform, String name, Supplier<Block> block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Prehistorica.id(name));
        return platform.register(Registries.ITEM, name, () ->
                new BlockItem(block.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    }

    private static Supplier<Item> registerItem(Platform platform, String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Prehistorica.id(name));
        return platform.register(Registries.ITEM, name, () -> factory.apply(props.setId(key)));
    }
}
