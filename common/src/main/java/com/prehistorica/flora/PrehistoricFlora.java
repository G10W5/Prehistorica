package com.prehistorica.flora;

import com.prehistorica.registry.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/**
 * Registry of all revivable prehistoric flora species for Paleobotany.
 */
public enum PrehistoricFlora {
    GINKGO("ginkgo", "Ginkgo Tree", "Golden-leafed Jurassic living fossil tree. Grows into a broad honey-barked canopy tree with warm golden planks.", 2, () -> ModItems.GINKGO_SAPLING.get()),
    ARAUCARIA("araucaria", "Araucaria", "Towering Monkey Puzzle conifer from the Jurassic era with tiered evergreen needle whorls and rich redwood planks.", 2, () -> ModItems.ARAUCARIA_SAPLING.get()),
    CYCAD("cycad", "Cycad Palm", "Stout armored Mesozoic palm topped with a crown of radiating tropical fronds and deep fibrous timber.", 2, () -> ModItems.CYCAD_SAPLING.get()),
    PREHISTORIC_FERN("prehistoric_fern", "Giant Tree Fern", "Lush prehistoric woodland fern cherished by herbivorous dinosaurs. Bone Meal spreads it across nearby soil.", 3, () -> ModItems.PREHISTORIC_FERN.get()),
    HORSETAIL("horsetail", "Prehistoric Horsetail", "Segmented Jurassic wetland reed that grows like Sugar Cane (plant on Grass, Dirt, Sand, or Mud next to water) up to 4 blocks tall.", 3, () -> ModItems.HORSETAIL.get()),
    CLUBMOSS("clubmoss", "Ancient Clubmoss", "Vibrant emerald ground-cover moss from Carboniferous and Jurassic forests. Great for naturalizing dino pens.", 4, () -> ModItems.CLUBMOSS.get()),
    TALL_TREE_FERN("tall_tree_fern", "Tall Tree Fern", "Towering two-block Dicksonia tree fern with arching prehistoric fronds for layered jungle exhibits.", 2, () -> ModItems.TALL_TREE_FERN.get()),
    WILLIAMSONIA("williamsonia", "Williamsonia", "Jurassic cycadeoid rosette crowned with warm golden-amber proto-flower cones.", 3, () -> ModItems.WILLIAMSONIA.get()),
    ARCHAEFRUCTUS("archaefructus", "Archaefructus", "Ancient floating aquatic water plant with delicate pale blossoms. Place directly on water surfaces for pond and marine exhibits.", 4, () -> ModItems.ARCHAEFRUCTUS.get()),
    ZAMITES("zamites", "Zamites Bush", "Spiky radiating Mesozoic frond shrub providing natural ground cover for raptors and herbivores.", 3, () -> ModItems.ZAMITES.get()),
    COOKSONIA_CARPET("cooksonia_carpet", "Cooksonia Carpet", "Low walkable prehistoric moss carpet dotted with golden forked spore stalks.", 6, () -> ModItems.COOKSONIA_CARPET.get());

    private final String id;
    private final String displayName;
    private final String description;
    private final int yieldCount;
    private final Supplier<Item> outputItem;

    PrehistoricFlora(String id, String displayName, String description, int yieldCount, Supplier<Item> outputItem) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.yieldCount = yieldCount;
        this.outputItem = outputItem;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public int yieldCount() {
        return yieldCount;
    }

    public ItemStack createCultivatedOutput() {
        return new ItemStack(outputItem.get(), yieldCount);
    }

    public Item outputItem() {
        return outputItem.get();
    }

    public static PrehistoricFlora byId(String id) {
        if (id == null) {
            return null;
        }
        for (PrehistoricFlora flora : values()) {
            if (flora.id.equals(id)) {
                return flora;
            }
        }
        return null;
    }

    public static PrehistoricFlora random(RandomSource rand) {
        PrehistoricFlora[] all = values();
        return all[rand.nextInt(all.length)];
    }

    public static List<PrehistoricFlora> all() {
        return List.of(values());
    }
}
