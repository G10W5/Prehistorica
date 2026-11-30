package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.item.DinoSpawnEggItem;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.item.VetKitItem;
import com.prehistorica.platform.Platform;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
    public static Supplier<Item> FEEDING_TROUGH;

    public static Supplier<Item> FIELD_JOURNAL;
    public static Supplier<Item> FOSSIL_BONES;
    public static Supplier<Item> SEDIMENT_SAMPLE;
    public static Supplier<Item> AMBER_CHUNK;
    public static Supplier<Item> EMPTY_VIAL;
    public static Supplier<Item> DNA_VIAL;
    public static Supplier<Item> HOST_EGG;
    public static Supplier<Item> FERTILIZED_EGG;
    public static Supplier<Item> NUTRIENT_PASTE;
    public static Supplier<Item> BIOTECH_FUEL;
    public static Supplier<Item> VET_KIT;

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
        FEEDING_TROUGH = registerBlockItem(platform, "feeding_trough", ModBlocks.FEEDING_TROUGH);

        FIELD_JOURNAL = registerItem(platform, "field_journal", FieldJournalItem::new, new Item.Properties().stacksTo(1));
        FOSSIL_BONES = registerItem(platform, "fossil_bones", Item::new, new Item.Properties());
        SEDIMENT_SAMPLE = registerItem(platform, "sediment_sample", Item::new, new Item.Properties());
        AMBER_CHUNK = registerItem(platform, "amber_chunk", Item::new, new Item.Properties());
        EMPTY_VIAL = registerItem(platform, "empty_vial", Item::new, new Item.Properties());
        DNA_VIAL = registerItem(platform, "dna_vial", DnaVialItem::new, new Item.Properties().stacksTo(1));
        HOST_EGG = registerItem(platform, "host_egg", Item::new, new Item.Properties().stacksTo(16));
        FERTILIZED_EGG = registerItem(platform, "fertilized_egg", FertilizedEggItem::new, new Item.Properties().stacksTo(1));
        NUTRIENT_PASTE = registerItem(platform, "nutrient_paste", Item::new, new Item.Properties());
        BIOTECH_FUEL = registerItem(platform, "biotech_fuel", Item::new, new Item.Properties());
        VET_KIT = registerItem(platform, "vet_kit", VetKitItem::new, new Item.Properties().stacksTo(16));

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
