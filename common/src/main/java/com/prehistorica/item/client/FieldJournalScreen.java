package com.prehistorica.item.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.flora.PrehistoricFlora;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.item.SporeDishItem;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.Diet;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FieldJournalScreen extends Screen {
    private static final Identifier BOOK_TEXTURE = Prehistorica.id("textures/gui/field_journal_book.png");
    private static final Identifier BOOK_COVER_TEXTURE = Prehistorica.id("textures/gui/field_journal_cover.png");
    private static final Identifier STAT_ICONS_TEXTURE = Prehistorica.id("textures/gui/field_journal_icons.png");
    private static final int BOOK_W = 312;
    private static final int BOOK_H = 204;
    private static final int COVER_W = 160;
    private static final int LEFT_X = 16;
    private static final int RIGHT_X = 168;
    private static final int PAGE_W = 124;
    private static final int ENTRIES_PER_PAGE = 7;
    private static final double OPEN_ANIM_MS = 340.0;

    // Warm Paleontology Leather & Amber Palette
    private static final int COL_INK = 0xFF3A2414;
    private static final int COL_INK_MUTED = 0xFF6B5036;
    private static final int COL_ACCENT = 0xFF7A3E14;
    private static final int COL_HOVER_TEXT = 0xFF5A2A0A;
    private static final int COL_HOVER_BG = 0x3A8C5428;
    private static final int COL_HOVER_BAR = 0xFF7A441C;
    private static final int COL_RIBBON_TITLE = 0xFFFFE074;
    private static final int COL_RIBBON_SUB = 0xFFEED8AE;
    private static final int COL_SLOT_BORDER = 0xFF967C58;
    private static final int COL_SLOT_BG = 0xFFECDFC0;

    private final InteractionHand hand;
    private final long openStartNanos = System.nanoTime();
    private final List<Category> categories = new ArrayList<>();
    private final Map<Item, EntryRef> itemToEntry = new LinkedHashMap<>();
    private final List<ClickZone> clickZones = new ArrayList<>();
    private final List<HoverStack> hoverStacks = new ArrayList<>();
    private final List<HoverText> hoverTexts = new ArrayList<>();
    private final Map<String, MarqueeState> marqueeStates = new HashMap<>();

    @Nullable
    private DinoEntity inspectedDino = null;
    private int activeCategory = -1;
    private int categoryPage = 0;
    private int activeEntry = -1;
    private int entryPage = 0;

    // Independent mouse-wheel scroll state for left & right pages
    private int leftScroll = 0;
    private int leftMaxScroll = 0;
    private int rightScroll = 0;
    private int rightMaxScroll = 0;

    public FieldJournalScreen(InteractionHand hand) {
        super(Component.translatable("item.prehistorica.field_journal"));
        this.hand = hand;
        buildEncyclopedia();
    }

    public static FieldJournalScreen forDino(InteractionHand hand, DinoEntity dino) {
        FieldJournalScreen screen = new FieldJournalScreen(hand);
        screen.inspectedDino = dino;
        return screen;
    }

    public static FieldJournalScreen forItem(InteractionHand hand, Item item) {
        FieldJournalScreen screen = new FieldJournalScreen(hand);
        EntryRef ref = screen.itemToEntry.get(item);
        if (ref != null) {
            screen.activeCategory = ref.catIdx;
            screen.activeEntry = ref.entryIdx;
            screen.entryPage = 0;
        }
        return screen;
    }

    private void resetScroll() {
        leftScroll = 0;
        leftMaxScroll = 0;
        rightScroll = 0;
        rightMaxScroll = 0;
        marqueeStates.clear();
    }

    private void playPageSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f));
    }

    @Override
    public void removed() {
        // FieldJournalAnimator smoothly folds the 3D held book back from open -> closed over ~0.28s!
        super.removed();
    }

    // =========================================================================
    // ENCYCLOPEDIA DATA (Categories -> Entries -> Recipes / Process / Species)
    // =========================================================================
    private void buildEncyclopedia() {
        categories.clear();
        itemToEntry.clear();

        // --- Category 1: Fossils & World ---
        List<Entry> worldEntries = new ArrayList<>();
        worldEntries.add(Entry.worldgen(
                "Fossiliferous Deposits",
                new ItemStack(ModItems.FOSSILIFEROUS_DIRT.get()),
                "Natural fossil-bearing Dirt, Sand, and Gravel pockets generate underground across the Overworld (Y -24 to 72). Mine with any shovel to recover Fossil Bones for the Fossil Bench.",
                "Overworld: Y -24 to 72",
                List.of(
                        new ItemStack(ModItems.FOSSILIFEROUS_DIRT.get()),
                        new ItemStack(ModItems.FOSSILIFEROUS_SAND.get()),
                        new ItemStack(ModItems.FOSSILIFEROUS_GRAVEL.get())
                ),
                List.of(new ItemStack(ModItems.FOSSIL_BONES.get(), 2))
        ));
        worldEntries.add(Entry.worldgen(
                "Deepslate Fossil Deposit",
                new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get()),
                "Rare deep fossil veins buried in Deepslate layers (Y -56 to -8). Requires a pickaxe and yields 2-3 Fossil Bones plus a 35% bonus chance for an Amber Chunk.",
                "Deepslate: Y -56 to -8",
                List.of(new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get())),
                List.of(new ItemStack(ModItems.FOSSIL_BONES.get(), 3), new ItemStack(ModItems.AMBER_CHUNK.get()))
        ));
        worldEntries.add(Entry.worldgen(
                "Amber Ore",
                new ItemStack(ModItems.AMBER_ORE.get()),
                "Rare fossilized prehistoric tree resin embedded in stone (Y -8 to 56). Drops 1-2 Amber Chunks, which extract directly in the Genetic Lab with a purity bonus (up to 35%).",
                "Rare Overworld Stone: Y -8 to 56",
                List.of(new ItemStack(ModItems.AMBER_ORE.get())),
                List.of(new ItemStack(ModItems.AMBER_CHUNK.get(), 2))
        ));
        worldEntries.add(Entry.processOnly(
                "Sediment Sample",
                new ItemStack(ModItems.SEDIMENT_SAMPLE.get()),
                "Ancient compressed silt recovered by cleaning Fossil Bones in the Fossil Bench. Versatile in the Genetic Lab: pair with an Empty Vial for random dinosaur DNA, OR pair with a Petri Dish to extract Ancient Plant Spores!",
                new ProcessDiagram(
                        "Sifted in Fossil Bench",
                        List.of(new ItemStack(ModItems.FOSSIL_BONES.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(new ItemStack(ModItems.SEDIMENT_SAMPLE.get()))
                )
        ));
        worldEntries.add(Entry.processOnly(
                "Fossilized Plant Imprint",
                new ItemStack(ModItems.PLANT_FOSSIL.get()),
                "Delicate prehistoric leaf and fern fossil slab recovered from Fossil Bones in the Fossil Bench. Pair with a Petri Dish in the Genetic Lab to isolate Ancient Spore Dishes for the Botanical Cultivator!",
                new ProcessDiagram(
                        "Sifted in Fossil Bench",
                        List.of(new ItemStack(ModItems.FOSSIL_BONES.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(new ItemStack(ModItems.PLANT_FOSSIL.get()))
                )
        ));
        worldEntries.add(Entry.crafted(
                "Block of Amber",
                new ItemStack(ModItems.AMBER_BLOCK.get()),
                "Polished decorative block crafted from 9 Amber Chunks. Can be crafted back into 9 Amber Chunks at any time for compact storage.",
                shaped3x3(new ItemStack(ModItems.AMBER_BLOCK.get()),
                        ModItems.AMBER_CHUNK.get(), ModItems.AMBER_CHUNK.get(), ModItems.AMBER_CHUNK.get(),
                        ModItems.AMBER_CHUNK.get(), ModItems.AMBER_CHUNK.get(), ModItems.AMBER_CHUNK.get(),
                        ModItems.AMBER_CHUNK.get(), ModItems.AMBER_CHUNK.get(), ModItems.AMBER_CHUNK.get())
        ));
        worldEntries.add(Entry.worldgen(
                "Surface Dig Sites",
                new ItemStack(Items.BRUSH),
                "Abandoned paleontologist camps generate on the surface in Plains, Savanna, Desert, Badlands, and Meadow biomes. Each camp contains an excavated fossil pit, a Fossil Bench, and a Supply Chest.",
                "Plains, Savanna, Desert, Badlands, Meadow",
                List.of(new ItemStack(ModItems.FOSSIL_BENCH.get()), new ItemStack(Items.CHEST)),
                List.of(
                        new ItemStack(ModItems.FOSSIL_BONES.get(), 4),
                        new ItemStack(ModItems.AMBER_CHUNK.get()),
                        new ItemStack(ModItems.BIOTECH_FUEL.get(), 4),
                        new ItemStack(ModItems.EMPTY_VIAL.get(), 3)
                )
        ));

        // --- Category 2: Revival Machines ---
        List<Entry> machineEntries = new ArrayList<>();
        machineEntries.add(Entry.machine(
                "Fossil Bench",
                new ItemStack(ModItems.FOSSIL_BENCH.get()),
                "Stage 1 revival station with a 3x3 output tray. Sifts raw Fossil Bones into Species Bone Chips, Fossilized Plant Imprints, Sediment Samples, or stone/bone byproducts. Stops automatically when full.",
                shaped3x3(new ItemStack(ModItems.FOSSIL_BENCH.get()),
                        Items.BONE_MEAL, Items.BONE_MEAL, Items.BONE_MEAL,
                        Items.OAK_PLANKS, Items.CRAFTING_TABLE, Items.OAK_PLANKS,
                        Items.OAK_PLANKS, null, Items.OAK_PLANKS),
                new ProcessDiagram(
                        "Fossil Cleaning (7s)",
                        List.of(new ItemStack(ModItems.FOSSIL_BONES.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(
                                new ItemStack(ModItems.boneChip("tyrannosaurus").get()),
                                new ItemStack(ModItems.PLANT_FOSSIL.get()),
                                new ItemStack(ModItems.SEDIMENT_SAMPLE.get())
                        )
                )
        ));
        machineEntries.add(Entry.machine(
                "Genetic Lab",
                new ItemStack(ModItems.GENETIC_LAB.get()),
                "Stage 2 revival station with dual modes! Pair Bone Chips, Sediment Samples, or Amber with an Empty Vial to extract Dinosaur DNA (typically 10-25%, rare 4%-35%). OR pair Plant Fossils / Sediment with a Petri Dish to isolate Ancient Spore Dishes!",
                shaped3x3(new ItemStack(ModItems.GENETIC_LAB.get()),
                        Items.IRON_INGOT, Items.GLASS, Items.IRON_INGOT,
                        Items.GLASS, Items.REDSTONE, Items.GLASS,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT),
                new ProcessDiagram(
                        "DNA & Spore Extraction",
                        List.of(new ItemStack(ModItems.AMBER_CHUNK.get()), new ItemStack(ModItems.EMPTY_VIAL.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(DnaVialItem.createStack("tyrannosaurus", 22))
                )
        ));
        machineEntries.add(Entry.machine(
                "Bio-Splicer",
                new ItemStack(ModItems.BIO_SPLICER.get()),
                "Stage 3 revival station with two modes: merge 2 matching DNA Vials additively to build purity up to 100%, then splice a 100% Pure DNA Vial with a Host Egg to create a Fertilized Dinosaur Egg!",
                shaped3x3(new ItemStack(ModItems.BIO_SPLICER.get()),
                        Items.IRON_INGOT, Items.GLASS, Items.IRON_INGOT,
                        Items.DIAMOND, ModItems.AMBER_CHUNK.get(), Items.DIAMOND,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT),
                new ProcessDiagram(
                        "Splicing & Fertilization",
                        List.of(DnaVialItem.createStack("triceratops", 100), new ItemStack(ModItems.HOST_EGG.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(FertilizedEggItem.createStack("triceratops", 100))
                )
        ));
        machineEntries.add(Entry.machine(
                "Incubator",
                new ItemStack(ModItems.INCUBATOR.get()),
                "Warms a Fertilized Dinosaur Egg until it is ready to hatch! Once gestation completes, collect the warm Incubated Egg from the output slot and place it in the world to watch the 3D egg shake, crack, and hatch over 10 seconds!",
                shaped3x3(new ItemStack(ModItems.INCUBATOR.get()),
                        Items.GLASS, Items.GLASS, Items.GLASS,
                        Items.IRON_INGOT, Items.HAY_BLOCK, Items.IRON_INGOT,
                        Items.IRON_INGOT, Items.REDSTONE_TORCH, Items.IRON_INGOT),
                new ProcessDiagram(
                        "Gestation -> Ready Egg",
                        List.of(FertilizedEggItem.createStack("velociraptor", 100)),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(IncubatedEggItem.createStack("velociraptor", 100))
                )
        ));
        machineEntries.add(Entry.machine(
                "Botanical Cultivator",
                new ItemStack(ModItems.BOTANICAL_CULTIVATOR.get()),
                "Hydroponic glass growth chamber for Paleobotany! Insert an Ancient Spore Dish and fuel with Nutrient Paste, Bone Meal, or Biotech Fuel to cultivate living prehistoric tree saplings and ancient ferns (with a 50% chance to salvage the Petri Dish!).",
                shaped3x3(new ItemStack(ModItems.BOTANICAL_CULTIVATOR.get()),
                        Items.GLASS, Items.GLASS, Items.GLASS,
                        Items.IRON_INGOT, ModItems.NUTRIENT_PASTE.get(), Items.IRON_INGOT,
                        Items.IRON_INGOT, Items.REDSTONE, Items.IRON_INGOT),
                new ProcessDiagram(
                        "Cultivate Prehistoric Flora",
                        List.of(SporeDishItem.createStack("ginkgo")),
                        new ItemStack(ModItems.NUTRIENT_PASTE.get()),
                        List.of(new ItemStack(ModItems.GINKGO_SAPLING.get(), 2))
                )
        ));
        machineEntries.add(Entry.crafted(
                "Feeding Trough",
                new ItemStack(ModItems.FEEDING_TROUGH.get()),
                "Wide 2-block dinosaur feeder! Places 2 blocks wide like a bed/double chest, storing up to 128 Plants and 128 Meat/Fish with live 3D food piles while automatically feeding hungry dinosaurs nearby!",
                shaped3x3(new ItemStack(ModItems.FEEDING_TROUGH.get()),
                        Items.OAK_PLANKS, null, Items.OAK_PLANKS,
                        Items.OAK_PLANKS, Items.HAY_BLOCK, Items.OAK_PLANKS,
                        Items.IRON_INGOT, Items.OAK_SLAB, Items.IRON_INGOT)
        ));

        // --- Category 3: Genetics & Gear ---
        List<Entry> itemEntries = new ArrayList<>();
        itemEntries.add(Entry.crafted(
                "Empty Vial",
                new ItemStack(ModItems.EMPTY_VIAL.get()),
                "Sterile borosilicate glass vial required by the Genetic Lab to bottle extracted dinosaur DNA.",
                shaped3x3(new ItemStack(ModItems.EMPTY_VIAL.get(), 4),
                        Items.GLASS, null, Items.GLASS,
                        null, Items.GLASS, null,
                        null, null, null)
        ));
        itemEntries.add(Entry.crafted(
                "Petri Dish",
                new ItemStack(ModItems.PETRI_DISH.get()),
                "Shallow laboratory culture dish used in the Genetic Lab with Fossilized Plant Imprints or Sediment Samples to revive ancient plant spores.",
                shaped3x3(new ItemStack(ModItems.PETRI_DISH.get(), 4),
                        null, null, null,
                        Items.GLASS_PANE, Items.GLASS_PANE, Items.GLASS_PANE,
                        null, Items.IRON_NUGGET, null)
        ));
        itemEntries.add(Entry.crafted(
                "Nutrient Paste",
                new ItemStack(ModItems.NUTRIENT_PASTE.get()),
                "Organic bio-medium used to craft Biotech Fuel, Host Eggs, and to directly nourish the Botanical Cultivator.",
                shapeless(new ItemStack(ModItems.NUTRIENT_PASTE.get(), 2),
                        Items.BONE_MEAL, Items.WHEAT_SEEDS, Items.SUGAR)
        ));
        itemEntries.add(Entry.crafted(
                "Biotech Fuel",
                new ItemStack(ModItems.BIOTECH_FUEL.get()),
                "High-efficiency fuel cell that powers any Prehistorica machine for 800 ticks (40 seconds — over 2.6x longer than Coal).",
                shapeless(new ItemStack(ModItems.BIOTECH_FUEL.get(), 2),
                        Items.COAL, ModItems.NUTRIENT_PASTE.get())
        ));
        itemEntries.add(Entry.crafted(
                "Host Egg",
                new ItemStack(ModItems.HOST_EGG.get()),
                "Nutrient-enriched surrogate egg shell crafted from any Chicken Egg (White, Brown, or Blue). Combine with a 100% Pure DNA Vial in the Bio-Splicer to create a Fertilized Dinosaur Egg.",
                shapeless(new ItemStack(ModItems.HOST_EGG.get()),
                        Items.EGG, ModItems.NUTRIENT_PASTE.get(), Items.BONE_MEAL)
        ));
        itemEntries.add(Entry.processOnly(
                "DNA Vial",
                DnaVialItem.createStack("tyrannosaurus", 100),
                "Stores sequenced species DNA and its purity percentage (4-100%). Fresh extractions average 10-25% (rare 4% min / 35% max). Merge matching vials in the Bio-Splicer until you reach 100% to fertilize an egg!",
                new ProcessDiagram(
                        "Extract in Genetic Lab",
                        List.of(new ItemStack(ModItems.boneChip("tyrannosaurus").get()), new ItemStack(ModItems.EMPTY_VIAL.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(DnaVialItem.createStack("tyrannosaurus", 18))
                )
        ));
        itemEntries.add(Entry.processOnly(
                "Ancient Spore Dish",
                SporeDishItem.createStack("ginkgo"),
                "Living prehistoric plant culture isolated in the Genetic Lab from a Fossilized Plant Imprint or Sediment Sample + Petri Dish. Place inside a Botanical Cultivator to grow ancient saplings & ferns!",
                new ProcessDiagram(
                        "Extract in Genetic Lab",
                        List.of(new ItemStack(ModItems.PLANT_FOSSIL.get()), new ItemStack(ModItems.PETRI_DISH.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(SporeDishItem.createStack("ginkgo"))
                )
        ));
        itemEntries.add(Entry.processOnly(
                "Fertilized Dinosaur Egg",
                FertilizedEggItem.createStack("triceratops", 100),
                "A newly fertilized dinosaur embryo created from 100% Pure DNA + a Host Egg (or laid by breeding two Adults). Place it in the Incubator to warm it up!",
                new ProcessDiagram(
                        "Fertilize in Bio-Splicer",
                        List.of(DnaVialItem.createStack("triceratops", 100), new ItemStack(ModItems.HOST_EGG.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(FertilizedEggItem.createStack("triceratops", 100))
                )
        ));
        itemEntries.add(Entry.processOnly(
                "Incubated Dinosaur Egg",
                IncubatedEggItem.createStack("velociraptor", 100),
                "Warm and ready to hatch! Place on land (or in a Straw Nest for 2x speed) to watch the 3D egg shake and hatch in 10s. Aquatic species eggs MUST be placed in water! (Shift+Right-click to pick back up.)",
                new ProcessDiagram(
                        "Warm in Incubator",
                        List.of(FertilizedEggItem.createStack("velociraptor", 100)),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(IncubatedEggItem.createStack("velociraptor", 100))
                )
        ));
        itemEntries.add(Entry.crafted(
                "Vet Kit",
                new ItemStack(ModItems.VET_KIT.get()),
                "Right-click any dinosaur to restore 50% max health, replenish hunger, and calm aggressive targets.",
                shaped3x3(new ItemStack(ModItems.VET_KIT.get(), 2),
                        null, Items.PAPER, null,
                        Items.PAPER, Items.GOLDEN_APPLE, Items.PAPER,
                        null, Items.PAPER, null)
        ));
        itemEntries.add(Entry.crafted(
                "Ranger Command Whistle",
                new ItemStack(ModItems.DINO_WHISTLE.get()),
                "Park ranger brass whistle! Right-click to call all your nearby imprinted dinosaurs (within 32 blocks) to Follow you, or Shift+Right-click to order them all to Stay!",
                shaped3x3(new ItemStack(ModItems.DINO_WHISTLE.get()),
                        null, Items.GOLD_INGOT, null,
                        Items.GOLD_INGOT, ModItems.AMBER_CHUNK.get(), Items.GOLD_INGOT,
                        null, Items.BONE, null)
        ));
        itemEntries.add(Entry.crafted(
                "Tranquilizer Arrow",
                new ItemStack(ModItems.TRANQ_ARROW.get()),
                "Non-lethal sedative dart fired from any Bow or Crossbow! Knock out escaped dinosaurs safely for 60 seconds (1-4 darts depending on species size) to repair fences or heal them with a Vet Kit.",
                shaped3x3(new ItemStack(ModItems.TRANQ_ARROW.get(), 4),
                        null, Items.ARROW, null,
                        Items.ARROW, ModItems.NUTRIENT_PASTE.get(), Items.ARROW,
                        null, Items.SPIDER_EYE, null)
        ));
        itemEntries.add(Entry.crafted(
                "Field Journal",
                new ItemStack(ModItems.FIELD_JOURNAL.get()),
                "Your interactive paleontologist's guide. Right-click a dino for a live Field Scan, or Shift+Right-click any Prehistorica machine to jump to its guide!",
                shapeless(new ItemStack(ModItems.FIELD_JOURNAL.get()),
                        Items.BOOK, ModItems.FOSSIL_BONES.get())
        ));

        // --- Category 4: Park Builder (v1.1.0 Overhaul) ---
        List<Entry> parkEntries = new ArrayList<>();
        parkEntries.add(Entry.crafted(
                "Electric Fence Pole",
                new ItemStack(ModItems.ELECTRIC_FENCE_POLE.get()),
                "Places 3 blocks tall automatically — right-click with another pole to extend up to 6 blocks high! Place beside a Park Security Gate to auto-merge into a seamless zero-gap connector (drops a regular pole when broken).",
                shaped3x3(new ItemStack(ModItems.ELECTRIC_FENCE_POLE.get(), 4),
                        null, Items.IRON_INGOT, null,
                        Items.DYE.yellow(), Items.IRON_INGOT, Items.REDSTONE,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Electric Wire Spool",
                new ItemStack(ModItems.ELECTRIC_WIRE_SPOOL.get()),
                "Right-click any Pole, Power Relay Pole, Solar/Coal Generator, or Breaker to anchor a 1-cable preview (<=14m fence / <=24m relays). Solid walls block wiring. Switching items resets anchor; Shift+Right-click any node removes its wires.",
                shaped3x3(new ItemStack(ModItems.ELECTRIC_WIRE_SPOOL.get()),
                        Items.COPPER_INGOT, Items.REDSTONE, Items.COPPER_INGOT,
                        Items.REDSTONE, Items.IRON_INGOT, Items.REDSTONE,
                        Items.COPPER_INGOT, Items.REDSTONE, Items.COPPER_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Park Security Gate",
                new ItemStack(ModItems.PARK_SECURITY_GATE.get()),
                "3-block-tall armored enclosure gate! Place two side-by-side to auto-pair into a 2-wide x 3-tall double gate. Adjacent Electric Fence Poles automatically merge to bridge the gap seamlessly!",
                shaped3x3(new ItemStack(ModItems.PARK_SECURITY_GATE.get(), 2),
                        Items.IRON_BARS, Items.DYE.yellow(), Items.IRON_BARS,
                        Items.IRON_INGOT, Items.IRON_BARS, Items.IRON_INGOT,
                        Items.IRON_INGOT, Items.IRON_BARS, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Wooden Power Pole",
                new ItemStack(ModItems.WOODEN_POWER_POLE.get()),
                "4-block-tall utility pole (extendable up to 7 blocks) spanning up to 24m per overhead cable! Run one central power grid across your entire park without glowing fence arcs.",
                shaped3x3(new ItemStack(ModItems.WOODEN_POWER_POLE.get(), 4),
                        Items.COPPER_INGOT, Items.COPPER_INGOT, Items.COPPER_INGOT,
                        null, Items.OAK_LOG, null,
                        null, Items.OAK_LOG, null)
        ));
        parkEntries.add(Entry.crafted(
                "Metal Power Pole",
                new ItemStack(ModItems.METAL_POWER_POLE.get()),
                "Heavy-duty 4-block-tall galvanized steel lattice pylon (extendable up to 8 blocks) with 24m high-voltage relay range to distribute generator power park-wide.",
                shaped3x3(new ItemStack(ModItems.METAL_POWER_POLE.get(), 4),
                        Items.COPPER_INGOT, Items.COPPER_INGOT, Items.COPPER_INGOT,
                        null, Items.IRON_INGOT, null,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Solar Generator",
                new ItemStack(ModItems.SOLAR_GENERATOR.get()),
                "Clean photovoltaic array generating grid power during clear daylight. Wire it into a Power Breaker alongside a Coal Generator for automatic Day/Night hybrid switching!",
                shaped3x3(new ItemStack(ModItems.SOLAR_GENERATOR.get()),
                        Items.GLASS, Items.GLASS, Items.GLASS,
                        Items.LAPIS_LAZULI, ModItems.AMBER_CHUNK.get(), Items.LAPIS_LAZULI,
                        Items.IRON_INGOT, Items.REDSTONE, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Coal Generator",
                new ItemStack(ModItems.COAL_GENERATOR.get()),
                "Right-click to open the Coal Generator console UI (also Hopper-compatible)! Accepts Coal, Charcoal, Coal Blocks, or Biotech Fuel, automatically entering zero-fuel STANDBY whenever Solar powers the grid.",
                shaped3x3(new ItemStack(ModItems.COAL_GENERATOR.get()),
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT,
                        Items.IRON_INGOT, Items.FURNACE, Items.IRON_INGOT,
                        Items.COPPER_INGOT, Items.REDSTONE, Items.COPPER_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Power Breaker Box",
                new ItemStack(ModItems.POWER_BREAKER.get()),
                "Slim wall-mounted distribution hub & main switch! Attach to any vertical wall, wire Generators in via Power Relay Poles and Fence Poles out, then toggle to isolate grids safely.",
                shaped3x3(new ItemStack(ModItems.POWER_BREAKER.get()),
                        Items.COPPER_INGOT, Items.LEVER, Items.COPPER_INGOT,
                        Items.IRON_INGOT, Items.REDSTONE, Items.IRON_INGOT,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Reinforced Viewing Glass",
                new ItemStack(ModItems.REINFORCED_GLASS.get()),
                "Blast-proof crystal-clear steel-framed observation glass designed for safe viewing galleries around apex predators.",
                shaped3x3(new ItemStack(ModItems.REINFORCED_GLASS.get(), 8),
                        Items.IRON_INGOT, Items.GLASS, Items.IRON_INGOT,
                        Items.GLASS, ModItems.AMBER_CHUNK.get(), Items.GLASS,
                        Items.IRON_INGOT, Items.GLASS, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Amber Enclosure Lamp",
                new ItemStack(ModItems.AMBER_LANTERN.get()),
                "Industrial steel floodlight housing a glowing prehistoric amber core (Light Level 15). Mounts on the ground, snaps onto Fence/Power Pole tops, or bolts cleanly onto vertical walls!",
                shaped3x3(new ItemStack(ModItems.AMBER_LANTERN.get(), 2),
                        null, Items.IRON_INGOT, null,
                        ModItems.AMBER_CHUNK.get(), Items.TORCH, ModItems.AMBER_CHUNK.get(),
                        null, Items.IRON_INGOT, null)
        ));
        parkEntries.add(Entry.crafted(
                "Prehistoric Straw Nest",
                new ItemStack(ModItems.STRAW_NEST.get()),
                "Cozy woven 3D dinosaur nest! Right-click with an Incubated Dinosaur Egg to nestle it dead-center inside — eggs in a Straw Nest hatch 2x faster (5 seconds instead of 10)!",
                shaped3x3(new ItemStack(ModItems.STRAW_NEST.get(), 2),
                        Items.WHEAT, null, Items.WHEAT,
                        Items.WHEAT, Items.HAY_BLOCK, Items.WHEAT,
                        Items.STICK, Items.STICK, Items.STICK)
        ));
        parkEntries.add(Entry.crafted(
                "Museum Pedestal",
                new ItemStack(ModItems.MUSEUM_PEDESTAL.get()),
                "Right-click with any Bone Chip, DNA Vial, or Egg to mount a 3D articulated fossil skeleton! Shift+Right-click empty hand to rotate pose.",
                shaped3x3(new ItemStack(ModItems.MUSEUM_PEDESTAL.get()),
                        Items.GOLD_INGOT, ModItems.FOSSIL_BONES.get(), Items.GOLD_INGOT,
                        null, Items.POLISHED_DEEPSLATE, null,
                        Items.POLISHED_DEEPSLATE, Items.POLISHED_DEEPSLATE, Items.POLISHED_DEEPSLATE)
        ));
        parkEntries.add(Entry.crafted(
                "Fossil Skull Display",
                new ItemStack(ModItems.FOSSIL_SKULL_DISPLAY.get()),
                "Brass-and-oak museum stand displaying a species' fossilized skull. Right-click with a Bone Chip or Egg to mount!",
                shaped3x3(new ItemStack(ModItems.FOSSIL_SKULL_DISPLAY.get()),
                        null, ModItems.FOSSIL_BONES.get(), null,
                        null, Items.GOLD_INGOT, null,
                        Items.OAK_PLANKS, Items.OAK_PLANKS, Items.OAK_PLANKS)
        ));
        parkEntries.add(Entry.crafted(
                "Exhibit Info Plaque",
                new ItemStack(ModItems.EXHIBIT_PLAQUE.get()),
                "Mounts on floors or walls and renders localized species name, diet, and danger rating. Shift+Right-click to cycle species!",
                shaped3x3(new ItemStack(ModItems.EXHIBIT_PLAQUE.get(), 2),
                        Items.IRON_INGOT, Items.GOLD_NUGGET, Items.IRON_INGOT,
                        Items.STONE_SLAB, Items.PAPER, Items.STONE_SLAB,
                        null, Items.IRON_INGOT, null)
        ));
        parkEntries.add(Entry.crafted(
                "Viewing Railing",
                new ItemStack(ModItems.VIEWING_RAILING.get()),
                "Waterloggable steel-and-glass viewing gallery railing with 1.5-block anti-jump collision.",
                shaped3x3(new ItemStack(ModItems.VIEWING_RAILING.get(), 6),
                        Items.IRON_NUGGET, Items.IRON_NUGGET, Items.IRON_NUGGET,
                        Items.IRON_NUGGET, ModItems.REINFORCED_GLASS.get(), Items.IRON_NUGGET,
                        Items.IRON_NUGGET, Items.IRON_NUGGET, Items.IRON_NUGGET)
        ));
        parkEntries.add(Entry.crafted(
                "Underwater Feeder",
                new ItemStack(ModItems.UNDERWATER_FEEDER.get()),
                "Waterlogged feeding grate for marine and semi-aquatic exhibits. Stock with meat, fish, or plants to feed nearby swimmers!",
                shaped3x3(new ItemStack(ModItems.UNDERWATER_FEEDER.get()),
                        Items.IRON_INGOT, Items.IRON_BARS, Items.IRON_INGOT,
                        Items.PRISMARINE, Items.CHEST, Items.PRISMARINE,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "Prehistoric Saddle",
                new ItemStack(ModItems.PREHISTORIC_SADDLE.get()),
                "Equip on imprinted adult rideable species: Gallimimus (sprint), Triceratops (charge), Pteranodon (glide), and Plesiosaurus (swim)!",
                shaped3x3(new ItemStack(ModItems.PREHISTORIC_SADDLE.get()),
                        Items.LEATHER, Items.LEATHER, Items.LEATHER,
                        ModItems.PREHISTORIC_SCALES.get(), Items.IRON_INGOT, ModItems.PREHISTORIC_SCALES.get(),
                        Items.IRON_INGOT, null, Items.IRON_INGOT)
        ));
        parkEntries.add(Entry.crafted(
                "DNA Syringe",
                new ItemStack(ModItems.DNA_SYRINGE.get()),
                "Non-lethal DNA sampler! Right-click any living dinosaur to extract a vial keeping its exact species, purity, and color morph.",
                shaped3x3(new ItemStack(ModItems.DNA_SYRINGE.get()),
                        null, null, Items.IRON_NUGGET,
                        null, Items.GLASS, null,
                        ModItems.EMPTY_VIAL.get(), null, null)
        ));
        parkEntries.add(Entry.crafted(
                "Park Warning Sign",
                new ItemStack(ModItems.PARK_WARNING_SIGN.get()),
                "High-visibility black-and-amber Jurassic hazard plaque! Mount freestanding or beside Electric Park Fences to mark dangerous exhibits.",
                shaped3x3(new ItemStack(ModItems.PARK_WARNING_SIGN.get(), 2),
                        Items.IRON_INGOT, Items.DYE.yellow(), Items.IRON_INGOT,
                        Items.IRON_INGOT, ModItems.FOSSIL_BONES.get(), Items.IRON_INGOT,
                        null, Items.IRON_INGOT, null)
        ));
        // --- Category 5: Prehistoric Flora (Paleobotany!) ---
        List<Entry> floraEntries = new ArrayList<>();
        for (PrehistoricFlora flora : PrehistoricFlora.all()) {
            floraEntries.add(Entry.processOnly(
                    flora.displayName(),
                    new ItemStack(flora.outputItem()),
                    flora.description() + " Herbivorous dinosaurs love grazing near prehistoric flora and slowly recover health and hunger nearby!",
                    new ProcessDiagram(
                            "Botanical Cultivator",
                            List.of(SporeDishItem.createStack(flora.id())),
                            new ItemStack(ModItems.NUTRIENT_PASTE.get()),
                            List.of(flora.createCultivatedOutput())
                    )
            ));
        }

        // --- Category 6: Prehistoric Creatures (all 25 species dynamically) ---
        List<Entry> dinoEntries = new ArrayList<>();
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            Item spawnEgg = ModItems.allSpawnEggs().get(species.id()).get();
            Item boneChip = ModItems.boneChip(species.id()).get();
            dinoEntries.add(Entry.species(species, new ItemStack(spawnEgg), new ItemStack(boneChip)));
        }

        addCategory("Fossils & World", "Excavating bones, plants & amber",
                new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get()), worldEntries);
        addCategory("Revival Machines", "Bench, Lab, Splicer, Incubator & more",
                new ItemStack(ModItems.FOSSIL_BENCH.get()), machineEntries);
        addCategory("Park Builder", "Fence poles, wires, generators & gates",
                new ItemStack(ModItems.ELECTRIC_FENCE_POLE.get()), parkEntries);
        addCategory("Genetics & Gear", "Vials, eggs, kits, whistle & tranq",
                DnaVialItem.createStack("velociraptor", 100), itemEntries);
        addCategory("Prehistoric Flora", "Revived Jurassic trees & ferns",
                new ItemStack(ModItems.GINKGO_SAPLING.get()), floraEntries);
        addCategory("Prehistoric Fauna", "Dinosaurs, ancient fish & creatures",
                new ItemStack(ModItems.allSpawnEggs().get("tyrannosaurus").get()), dinoEntries);

        // Map all fossil deposit block variants & tree blocks for Shift+Right-Click lookup!
        EntryRef fossilRef = itemToEntry.get(ModItems.FOSSILIFEROUS_DIRT.get());
        if (fossilRef != null) {
            itemToEntry.putIfAbsent(ModItems.FOSSILIFEROUS_SAND.get(), fossilRef);
            itemToEntry.putIfAbsent(ModItems.FOSSILIFEROUS_GRAVEL.get(), fossilRef);
        }
    }

    private void addCategory(String name, String subtitle, ItemStack icon, List<Entry> entries) {
        int catIdx = categories.size();
        categories.add(new Category(name, subtitle, icon, entries));
        for (int i = 0; i < entries.size(); i++) {
            Item item = entries.get(i).icon.getItem();
            itemToEntry.putIfAbsent(item, new EntryRef(catIdx, i));
        }
    }

    private static CraftingDiagram shaped3x3(ItemStack output, Item... grid) {
        ItemStack[] slots = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            slots[i] = (i < grid.length && grid[i] != null) ? new ItemStack(grid[i]) : ItemStack.EMPTY;
        }
        return new CraftingDiagram("Shaped Crafting", slots, output);
    }

    private static CraftingDiagram shapeless(ItemStack output, Item... ingredients) {
        ItemStack[] slots = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            slots[i] = (i < ingredients.length && ingredients[i] != null) ? new ItemStack(ingredients[i]) : ItemStack.EMPTY;
        }
        return new CraftingDiagram("Shapeless Crafting", slots, output);
    }

    // =========================================================================
    // RENDERING (Smooth Book Opening Animation + Warm Leather Double-Page Layout!)
    // =========================================================================
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        clickZones.clear();
        hoverStacks.clear();
        hoverTexts.clear();
        leftMaxScroll = 0;
        rightMaxScroll = 0;

        int bx = (this.width - BOOK_W) / 2;
        int by = (this.height - BOOK_H) / 2;

        double elapsedMs = (System.nanoTime() - openStartNanos) / 1_000_000.0;
        float rawT = (float) Math.clamp(elapsedMs / OPEN_ANIM_MS, 0.0, 1.0);
        if (rawT < 1.0f) {
            renderOpeningBookAnimation(graphics, bx, by, rawT);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            return;
        }

        graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, bx, by, 0.0f, 0.0f, BOOK_W, BOOK_H, 512, 256);

        if (inspectedDino != null) {
            renderDinoInspectSpread(graphics, bx, by, mouseX, mouseY);
        } else if (activeCategory < 0) {
            renderHomeSpread(graphics, bx, by, mouseX, mouseY);
        } else if (activeEntry < 0) {
            renderCategorySpread(graphics, bx, by, mouseX, mouseY);
        } else {
            renderEntrySpread(graphics, bx, by, mouseX, mouseY);
        }

        boolean showedTip = false;
        for (HoverStack hs : hoverStacks) {
            if (mouseX >= hs.x && mouseX < hs.x + 16 && mouseY >= hs.y && mouseY < hs.y + 16 && !hs.stack.isEmpty()) {
                graphics.setTooltipForNextFrame(this.font, hs.stack, mouseX, mouseY);
                showedTip = true;
                break;
            }
        }
        if (!showedTip) {
            for (HoverText ht : hoverTexts) {
                if (mouseX >= ht.x && mouseX < ht.x + ht.w && mouseY >= ht.y && mouseY < ht.y + ht.h) {
                    graphics.setTooltipForNextFrame(this.font, Component.literal(ht.text), mouseX, mouseY);
                    break;
                }
            }
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    /**
     * Smooth two-phase hardcover opening animation:
     *   Phase 1 (0.00 -> 0.44): Closed saddle-leather cover rises gently and swings open toward the center spine,
     *                           gradually revealing the warm parchment right page underneath.
     *   Phase 2 (0.44 -> 1.00): Left cover & left parchment page unfold smoothly outward from the center spine
     *                           until the full double-page Field Journal spread snaps crisply into place!
     */
    private void renderOpeningBookAnimation(GuiGraphicsExtractor g, int bx, int by, float rawT) {
        int halfW = BOOK_W / 2;
        float easeGlobal = 1.0f - (float) Math.pow(1.0f - rawT, 3);
        float yLift = (1.0f - easeGlobal) * 14.0f;

        if (rawT < 0.44f) {
            float p = rawT / 0.44f;
            float easeIn = p * p;
            // Slide horizontally from centered closed cover -> spine aligned right-side open position
            float closedCenterX = bx + (BOOK_W - COVER_W) * 0.5f;
            float spineX = Mth.lerp(easeIn, closedCenterX, (float) (bx + halfW));

            // Right page peeking out behind the lifting front cover
            g.pose().pushMatrix();
            g.pose().translate(spineX, by + yLift);
            g.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, 0, 0, (float) halfW, 0.0f, halfW, BOOK_H, 512, 256);
            g.pose().popMatrix();

            // Front leather cover swinging around its left spine hinge (scaleX: 1.0 -> 0.02)
            float coverScaleX = Math.max(0.02f, 1.0f - easeIn);
            g.pose().pushMatrix();
            g.pose().translate(spineX, by + yLift);
            g.pose().scale(coverScaleX, 1.0f);
            g.blit(RenderPipelines.GUI_TEXTURED, BOOK_COVER_TEXTURE, 0, 0, 0.0f, 0.0f, COVER_W, BOOK_H, COVER_W, BOOK_H);
            g.pose().popMatrix();
        } else {
            float p = (rawT - 0.44f) / 0.56f;
            float easeOut = 1.0f - (float) Math.pow(1.0f - p, 3);
            float spineX = bx + halfW;

            // Stationary right half of the open spread
            g.pose().pushMatrix();
            g.pose().translate(spineX, by + yLift);
            g.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, 0, 0, (float) halfW, 0.0f, halfW, BOOK_H, 512, 256);
            g.pose().popMatrix();

            // Left half unfolding smoothly outward from the center spine (scaleX: 0.02 -> 1.0)
            float leftScaleX = Math.max(0.02f, easeOut);
            g.pose().pushMatrix();
            g.pose().translate(spineX, by + yLift);
            g.pose().scale(leftScaleX, 1.0f);
            g.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, -halfW, 0, 0.0f, 0.0f, halfW, BOOK_H, 512, 256);
            g.pose().popMatrix();
        }
    }

    private void renderDinoInspectSpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        DinoEntity dino = this.inspectedDino;
        if (dino == null) {
            return;
        }
        SpeciesDefinition sp = dino.species();

        // Left page: Ribbon title + live 3D mouse-tracking Dinosaur showcase!
        g.text(this.font, trimToWidth(sp.displayName(), 122), bx + 14, by + 20, COL_RIBBON_TITLE, true);
        g.text(this.font, sp.locomotion().displayName() + " Specimen", bx + 14, by + 30, COL_RIBBON_SUB, false);

        int vx1 = bx + LEFT_X;
        int vy1 = by + 44;
        int vx2 = bx + LEFT_X + PAGE_W - 4;
        int vy2 = by + 162;

        // Warm recessed parchment viewport frame
        g.fill(vx1 - 1, vy1 - 1, vx2 + 1, vy2 + 1, COL_SLOT_BORDER);
        g.fill(vx1, vy1, vx2, vy2, 0xFFDFCFAF);
        g.fill(vx1 + 2, vy2 - 16, vx2 - 2, vy2 - 2, 0x448A6A42);

        // Auto-scale so Hatchlings AND giant 12-block Mosasaurus/Brachiosaurus frame nicely inside the viewport
        float maxExtent = Math.max(1.1f, Math.max(dino.getBbWidth() * 1.35f, dino.getBbHeight() * 1.15f));
        int renderScale = Math.clamp(Math.round(52.0f / maxExtent), 9, 34);
        InventoryScreen.extractEntityInInventoryFollowsMouse(
                g, vx1 + 2, vy1 + 2, vx2 - 2, vy2 - 2,
                renderScale, 0.08f, (float) mouseX, (float) mouseY, dino
        );

        drawNavLink(g, bx + LEFT_X, by + BOOK_H - 24, "< Index", mouseX, mouseY, () -> {
            this.inspectedDino = null;
            this.activeCategory = -1;
            this.activeEntry = -1;
            resetScroll();
            playPageSound();
        });

        // Right page: Live Field Scan details (Health, Hunger, Age/Growth, Gender, DNA, Bond, Diet)
        String hdr = "Field Scan";
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 19, COL_INK, false);

        int rx = bx + RIGHT_X;
        int barW = PAGE_W - 8;
        int y = by + 38;

        // Health bar with Red Heart icon
        float hp = Math.max(0.0f, dino.getHealth());
        float maxHp = Math.max(1.0f, dino.getMaxHealth());
        drawStatIcon(g, 0, 0, rx - 1, y - 1);
        g.text(this.font, Math.round(hp) + "/" + Math.round(maxHp) + " HP", rx + 12, y, COL_INK, false);
        y += 10;
        drawStatBar(g, rx, y, barW, 6, hp / maxHp, 0xFFB8382A);
        y += 10;

        // Hunger bar with Food icon
        int hunger = dino.getHunger();
        drawStatIcon(g, 6, 1, rx - 1, y - 1);
        g.text(this.font, "Food: " + hunger + "%", rx + 12, y, COL_INK, false);
        y += 10;
        drawStatBar(g, rx, y, barW, 6, hunger / 100.0f, 0xFFC88628);
        y += 10;

        // Growth Stage & Age progress bar with Growth icon
        int growthPct = dino.getGrowthProgressPercent();
        String stageName = dino.getGrowthStage().name();
        stageName = stageName.charAt(0) + stageName.substring(1).toLowerCase();
        drawStatIcon(g, 7, 1, rx - 1, y - 1);
        g.text(this.font, stageName + " (" + growthPct + "%)", rx + 12, y, COL_INK, false);
        y += 10;
        drawStatBar(g, rx, y, barW, 6, growthPct / 100.0f, 0xFF4B8E44);
        y += 11;

        // Compact specimen metadata lines
        String gender = dino.isFemale() ? "Female" : "Male";
        g.text(this.font, "Gender: " + gender + "  DNA: " + dino.getDnaQuality() + "%", rx, y, COL_INK, false);
        y += 11;
        String sleepState = dino.isSedated()
                ? " (Sedated " + dino.getSedatedSecondsRemaining() + "s)"
                : (dino.isDinoSleeping() ? " (Sleeping)" : "");
        g.text(this.font, trimToWidth("Morph: " + dino.getColorVariantName() + sleepState, PAGE_W - 4), rx, y, COL_INK, false);
        y += 11;

        var player = Minecraft.getInstance().player;
        String bond;
        if (dino.isImprinted()) {
            String ownerLbl = (player != null && dino.isOwnedBy(player)) ? "You" : "Tamed";
            bond = "Bond: " + ownerLbl + (dino.isDinoSitting() ? " (Stay)" : " (Follow)");
        } else if (dino.getGrowthStage() == com.prehistorica.species.GrowthStage.HATCHLING) {
            bond = "Imprint: " + dino.getImprintCount() + "/3 feeds";
        } else {
            bond = "Status: Wild (" + formatEnumLabel(sp.temperament().name()) + ")";
        }
        g.text(this.font, trimToWidth(bond, PAGE_W - 4), rx, y, COL_ACCENT, false);
        y += 11;

        // Favorite foods row
        g.text(this.font, "Diet (" + formatEnumLabel(sp.diet().name()) + "):", rx, y, COL_INK_MUTED, false);
        y += 10;
        List<ItemStack> foods = sp.diet() == Diet.PLANTS
                ? List.of(new ItemStack(Items.WHEAT), new ItemStack(Items.APPLE), new ItemStack(ModItems.PREHISTORIC_FERN.get()), new ItemStack(Items.CARROT))
                : sp.diet() == Diet.FISH
                ? List.of(new ItemStack(Items.SALMON), new ItemStack(Items.COD), new ItemStack(Items.TROPICAL_FISH), new ItemStack(Items.BEEF))
                : List.of(new ItemStack(Items.BEEF), new ItemStack(Items.PORKCHOP), new ItemStack(Items.MUTTON), new ItemStack(Items.CHICKEN));
        for (int i = 0; i < foods.size(); i++) {
            drawRecipeSlot(g, rx + i * 22, y, foods.get(i), false);
        }

        // Jump straight to this species' Encyclopedia Guide page!
        var eggSupplier = ModItems.allSpawnEggs().get(sp.id());
        if (eggSupplier != null && itemToEntry.containsKey(eggSupplier.get())) {
            EntryRef ref = itemToEntry.get(eggSupplier.get());
            drawNavLink(g, bx + RIGHT_X + PAGE_W - 76, by + BOOK_H - 24, "Species Guide >", mouseX, mouseY, () -> {
                this.inspectedDino = null;
                this.activeCategory = ref.catIdx;
                this.activeEntry = ref.entryIdx;
                this.entryPage = 0;
                resetScroll();
                playPageSound();
            });
        }
    }

    private void drawStatBar(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int fillColor) {
        g.fill(x, y, x + w, y + h, COL_SLOT_BORDER);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFDFD1B0);
        int fillW = Math.round(Math.clamp(ratio, 0.0f, 1.0f) * (w - 2));
        if (fillW > 0) {
            g.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, fillColor);
        }
    }

    private void renderHomeSpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        // Left page leather ribbon banner
        g.text(this.font, net.minecraft.client.resources.language.I18n.get("gui.prehistorica.journal.title"), bx + 14, by + 20, COL_RIBBON_TITLE, true);
        g.text(this.font, "Prehistorica v1.2.0", bx + 14, by + 30, COL_RIBBON_SUB, false);

        // Scrollable intro & quick progression cleanly bounded ABOVE the Roster bar!
        List<StyledLine> introLines = new ArrayList<>();
        appendWrapped(introLines, "Your guide to excavating fossils, reviving dinosaurs, ancient fish & prehistoric flora, and building your park.", PAGE_W - 6, COL_INK);
        introLines.add(new StyledLine(FormattedCharSequence.EMPTY, COL_INK, 5));
        appendWrapped(introLines, "Quick Progression:", PAGE_W - 6, COL_ACCENT);
        appendWrapped(introLines, "1. Mine Fossils & Amber or loot Surface Dig Sites.", PAGE_W - 6, COL_INK);
        appendWrapped(introLines, "2. Fossil Bench -> Genetic Lab -> Bio-Splicer (100% DNA) -> Incubator.", PAGE_W - 6, COL_INK);
        appendWrapped(introLines, "3. Hatch Incubated Eggs in-world (10s) or in a Straw Nest (5s)! Aquatic eggs must be placed in water.", PAGE_W - 6, COL_INK);
        appendWrapped(introLines, "4. Build exhibits with Fence Poles, Wire Spools, Security Gates & Hybrid Solar/Coal Generators! (Right-click anytime to go back.)", PAGE_W - 6, COL_INK);

        leftMaxScroll = drawScrollableLines(g, introLines, bx + LEFT_X, by + 48, PAGE_W, by + BOOK_H - 44, leftScroll);

        // Compact Roster label clamped cleanly inside left page margins
        int barX = bx + LEFT_X;
        int barY = by + BOOK_H - 25;
        String rosterLabel = SpeciesRegistry.count() + " Creatures \u00b7 " + PrehistoricFlora.all().size() + " Flora";
        float labelScale = Math.min(0.80f, (float) (PAGE_W - 4) / Math.max(1, this.font.width(rosterLabel)));
        g.pose().pushMatrix();
        g.pose().translate(barX, barY - 9);
        g.pose().scale(labelScale, labelScale);
        g.text(this.font, rosterLabel, 0, 0, COL_ACCENT, false);
        g.pose().popMatrix();
        g.fill(barX, barY, barX + PAGE_W, barY + 8, 0xFF583820);
        g.fill(barX + 1, barY + 1, barX + PAGE_W - 1, barY + 7, 0xFFE8B23A);

        // Right page: 6 Categories neatly fitted inside margins with smooth hover marquee!
        String header = "Categories";
        g.text(this.font, header, bx + RIGHT_X + (PAGE_W - this.font.width(header)) / 2, by + 19, COL_INK, false);

        int startY = by + 35;
        int rowPitch = 23;
        int rh = 21;
        for (int i = 0; i < categories.size(); i++) {
            Category cat = categories.get(i);
            int rowY = startY + i * rowPitch;
            int rx = bx + RIGHT_X - 2;
            int rw = PAGE_W + 4;
            boolean hovered = mouseX >= rx && mouseX < rx + rw && mouseY >= rowY && mouseY < rowY + rh;
            if (hovered) {
                g.fill(rx, rowY, rx + rw, rowY + rh, COL_HOVER_BG);
                g.fill(rx, rowY, rx + 2, rowY + rh, COL_HOVER_BAR);
            } else {
                g.fill(rx, rowY + rh - 1, rx + rw, rowY + rh, 0x33A88B62);
            }
            drawInteractiveItem(g, cat.icon, rx + 5, rowY + 2, false);
            int textMaxW = PAGE_W - 24;
            drawMarqueeText(g, "cat_n_" + i, cat.name, rx + 25, rowY + 2, textMaxW, hovered ? COL_HOVER_TEXT : COL_INK, hovered);
            drawMarqueeText(g, "cat_s_" + i, cat.subtitle, rx + 25, rowY + 11, textMaxW, COL_INK_MUTED, hovered);

            int idx = i;
            clickZones.add(new ClickZone(rx, rowY, rw, rh, () -> {
                activeCategory = idx;
                categoryPage = 0;
                activeEntry = -1;
                resetScroll();
                playPageSound();
            }));
        }
    }

    private void renderCategorySpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        Category cat = categories.get(activeCategory);

        g.text(this.font, trimToWidth(cat.name, 122), bx + 14, by + 23, COL_RIBBON_TITLE, true);

        int iconX = bx + LEFT_X + (PAGE_W - 24) / 2;
        int iconY = by + 48;
        g.fill(iconX - 2, iconY - 2, iconX + 22, iconY + 22, COL_SLOT_BORDER);
        g.fill(iconX - 1, iconY - 1, iconX + 21, iconY + 21, COL_SLOT_BG);
        drawInteractiveItem(g, cat.icon, iconX + 2, iconY + 2, false);

        List<StyledLine> catLines = new ArrayList<>();
        appendWrapped(catLines, cat.subtitle + ".", PAGE_W - 6, COL_INK);
        catLines.add(new StyledLine(FormattedCharSequence.EMPTY, COL_INK, 6));
        appendWrapped(catLines, "Click any entry on the right page to view its description, crafting recipe, or revival details.", PAGE_W - 6, COL_INK_MUTED);
        leftMaxScroll = drawScrollableLines(g, catLines, bx + LEFT_X, by + 78, PAGE_W, by + BOOK_H - 32, leftScroll);

        drawNavLink(g, bx + LEFT_X, by + BOOK_H - 24, "< Categories", mouseX, mouseY, () -> {
            activeCategory = -1;
            activeEntry = -1;
            resetScroll();
            playPageSound();
        });

        String header = "Entries";
        g.text(this.font, header, bx + RIGHT_X + (PAGE_W - this.font.width(header)) / 2, by + 19, COL_INK, false);

        int totalPages = Math.max(1, (cat.entries.size() + ENTRIES_PER_PAGE - 1) / ENTRIES_PER_PAGE);
        categoryPage = Math.max(0, Math.min(categoryPage, totalPages - 1));
        int start = categoryPage * ENTRIES_PER_PAGE;
        int end = Math.min(cat.entries.size(), start + ENTRIES_PER_PAGE);

        int listY = by + 41;
        for (int i = start; i < end; i++) {
            Entry e = cat.entries.get(i);
            int rowY = listY + (i - start) * 18;
            int rx = bx + RIGHT_X - 2;
            int rw = PAGE_W + 4;
            int rh = 17;
            boolean hovered = mouseX >= rx && mouseX < rx + rw && mouseY >= rowY && mouseY < rowY + rh;
            if (hovered) {
                g.fill(rx, rowY, rx + rw, rowY + rh, COL_HOVER_BG);
            }
            drawInteractiveItem(g, e.icon, rx + 2, rowY, false);
            drawMarqueeText(g, "ent_" + activeCategory + "_" + i, e.title, rx + 21, rowY + 4, PAGE_W - 21, hovered ? COL_HOVER_TEXT : COL_INK, hovered);

            int eIdx = i;
            clickZones.add(new ClickZone(rx, rowY, rw, rh, () -> {
                activeEntry = eIdx;
                entryPage = 0;
                resetScroll();
                playPageSound();
            }));
        }

        if (totalPages > 1) {
            String pg = (categoryPage + 1) + "/" + totalPages;
            g.text(this.font, pg, bx + RIGHT_X + (PAGE_W - this.font.width(pg)) / 2, by + BOOK_H - 23, COL_INK_MUTED, false);
            if (categoryPage > 0) {
                drawNavLink(g, bx + RIGHT_X, by + BOOK_H - 24, "< Prev", mouseX, mouseY, () -> {
                    categoryPage--;
                    marqueeStates.clear();
                    playPageSound();
                });
            }
            if (categoryPage < totalPages - 1) {
                drawNavLink(g, bx + RIGHT_X + PAGE_W - 34, by + BOOK_H - 24, "Next >", mouseX, mouseY, () -> {
                    categoryPage++;
                    marqueeStates.clear();
                    playPageSound();
                });
            }
        }
    }

    private void renderEntrySpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        Category cat = categories.get(activeCategory);
        Entry entry = cat.entries.get(activeEntry);

        // Left page ribbon + icon + scrollable description cleanly bounded above "< Back"
        g.text(this.font, trimToWidth(entry.title, 122), bx + 14, by + 23, COL_RIBBON_TITLE, true);

        int iconX = bx + LEFT_X;
        int iconY = by + 46;
        g.fill(iconX - 2, iconY - 2, iconX + 18, iconY + 18, COL_SLOT_BORDER);
        g.fill(iconX - 1, iconY - 1, iconX + 17, iconY + 17, COL_SLOT_BG);
        drawInteractiveItem(g, entry.icon, iconX, iconY, false);
        g.text(this.font, trimToWidth(cat.name, PAGE_W - 24), iconX + 22, iconY + 4, COL_INK_MUTED, false);

        List<StyledLine> descLines = new ArrayList<>();
        int descTopY = by + 70;
        if (entry.species != null) {
            // Illustrated parchment Stat Card with crisp pixel-art icons!
            renderSpeciesStatCard(g, entry.species, bx + LEFT_X - 2, by + 68, PAGE_W + 2);
            descTopY = by + 114;
            appendWrapped(descLines, entry.description, PAGE_W - 6, COL_INK);
        } else {
            appendWrapped(descLines, entry.description, PAGE_W - 6, COL_INK);
        }
        leftMaxScroll = drawScrollableLines(g, descLines, bx + LEFT_X, descTopY, PAGE_W, by + BOOK_H - 31, leftScroll);

        drawNavLink(g, bx + LEFT_X, by + BOOK_H - 24, "< Back", mouseX, mouseY, () -> {
            activeEntry = -1;
            resetScroll();
            playPageSound();
        });

        int totalRightPages = entry.rightPageCount();
        entryPage = Math.max(0, Math.min(entryPage, totalRightPages - 1));

        if (entry.species != null) {
            renderSpeciesRightPage(g, bx, by, entry);
        } else if (entry.crafting != null && entryPage == 0) {
            renderCraftingRightPage(g, bx, by, entry.crafting);
        } else if (entry.process != null) {
            renderProcessRightPage(g, bx, by, entry.process);
        } else if (entry.worldgen != null) {
            renderWorldgenRightPage(g, bx, by, entry.worldgen);
        }

        if (totalRightPages > 1) {
            String pg = (entryPage + 1) + "/" + totalRightPages;
            g.text(this.font, pg, bx + RIGHT_X + (PAGE_W - this.font.width(pg)) / 2, by + BOOK_H - 23, COL_INK_MUTED, false);
            if (entryPage > 0) {
                drawNavLink(g, bx + RIGHT_X, by + BOOK_H - 24, "< Recipe", mouseX, mouseY, () -> {
                    entryPage--;
                    rightScroll = 0;
                    playPageSound();
                });
            }
            if (entryPage < totalRightPages - 1) {
                drawNavLink(g, bx + RIGHT_X + PAGE_W - 42, by + BOOK_H - 24, "Usage >", mouseX, mouseY, () -> {
                    entryPage++;
                    rightScroll = 0;
                    playPageSound();
                });
            }
        }
    }

    private void renderCraftingRightPage(GuiGraphicsExtractor g, int bx, int by, CraftingDiagram recipe) {
        String hdr = recipe.header;
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 19, COL_INK, false);

        int outX = bx + RIGHT_X + (PAGE_W - 22) / 2;
        int outY = by + 42;
        int gridX = bx + RIGHT_X + (PAGE_W - 66) / 2;
        int gridY = by + 74;

        // Warm bronze connecting pipes into output box
        g.fill(outX - 10, outY + 10, outX, outY + 12, COL_SLOT_BORDER);
        g.fill(outX + 22, outY + 10, outX + 32, outY + 12, COL_SLOT_BORDER);
        g.fill(outX - 10, outY + 10, outX - 8, gridY + 2, COL_SLOT_BORDER);
        g.fill(outX + 30, outY + 10, outX + 32, gridY + 2, COL_SLOT_BORDER);

        drawRecipeSlot(g, outX, outY, recipe.output, false);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                drawRecipeSlot(g, gridX + col * 22, gridY + row * 22, recipe.slots[row * 3 + col], true);
            }
        }

        List<StyledLine> tip = new ArrayList<>();
        appendWrapped(tip, "Hover items for tooltips. Click Prehistorica items to jump.", PAGE_W - 4, COL_INK_MUTED);
        rightMaxScroll = drawScrollableLines(g, tip, bx + RIGHT_X, by + 146, PAGE_W, by + BOOK_H - 31, rightScroll);
    }

    private void renderProcessRightPage(GuiGraphicsExtractor g, int bx, int by, ProcessDiagram proc) {
        String hdr = proc.header;
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 19, COL_INK, false);

        int baseX = bx + RIGHT_X + 4;
        int topY = by + 54;
        g.text(this.font, "Input:", baseX, topY - 11, COL_INK_MUTED, false);
        for (int i = 0; i < proc.inputs.size(); i++) {
            drawRecipeSlot(g, baseX + i * 24, topY, proc.inputs.get(i), true);
        }

        int fuelY = topY + 38;
        g.text(this.font, "Fuel:", baseX, fuelY - 10, COL_ACCENT, false);
        drawRecipeSlot(g, baseX, fuelY, proc.fuel, true);

        int arrX = bx + RIGHT_X + 58;
        int arrY = topY + 8;
        g.fill(arrX, arrY + 2, arrX + 16, arrY + 6, COL_ACCENT);
        g.fill(arrX + 12, arrY, arrX + 14, arrY + 8, COL_ACCENT);
        g.fill(arrX + 14, arrY + 1, arrX + 16, arrY + 7, COL_ACCENT);
        g.fill(arrX + 16, arrY + 3, arrX + 18, arrY + 5, COL_ACCENT);

        int outX = bx + RIGHT_X + 84;
        g.text(this.font, "Output:", outX - 2, topY - 11, COL_INK_MUTED, false);
        for (int i = 0; i < proc.outputs.size(); i++) {
            drawRecipeSlot(g, outX, topY + i * 25, proc.outputs.get(i), true);
        }

        List<StyledLine> tip = new ArrayList<>();
        appendWrapped(tip, "Tip: Click any Prehistorica item icon to jump straight to its recipe!", PAGE_W - 6, COL_INK_MUTED);
        rightMaxScroll = drawScrollableLines(g, tip, bx + RIGHT_X, by + 126, PAGE_W, by + BOOK_H - 31, rightScroll);
    }

    private void renderWorldgenRightPage(GuiGraphicsExtractor g, int bx, int by, WorldgenDiagram wg) {
        String hdr = "Where to Find";
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 19, COL_INK, false);

        // Strictly wrapped location text — NEVER overflows the right margin!
        int y = drawWrappedDirect(g, wg.location, bx + RIGHT_X, by + 42, PAGE_W, COL_ACCENT);
        y += 6;
        g.text(this.font, "Blocks / Source:", bx + RIGHT_X, y, COL_INK_MUTED, false);
        y += 11;
        for (int i = 0; i < wg.sources.size(); i++) {
            drawRecipeSlot(g, bx + RIGHT_X + i * 24, y, wg.sources.get(i), true);
        }
        y += 28;
        g.text(this.font, "Drops / Loot:", bx + RIGHT_X, y, COL_INK_MUTED, false);
        y += 11;
        for (int i = 0; i < wg.drops.size(); i++) {
            drawRecipeSlot(g, bx + RIGHT_X + i * 24, y, wg.drops.get(i), true);
        }
    }

    private void renderSpeciesRightPage(GuiGraphicsExtractor g, int bx, int by, Entry entry) {
        SpeciesDefinition sp = entry.species;
        String hdr = "Revival & Care";
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 19, COL_INK, false);

        int y = by + 42;
        g.text(this.font, "Revival Path:", bx + RIGHT_X, y, COL_ACCENT, false);
        y += 12;
        ItemStack[] steps = new ItemStack[] {
                entry.speciesChip,
                DnaVialItem.createStack(sp.id(), 100),
                FertilizedEggItem.createStack(sp.id(), 100),
                entry.icon
        };
        for (int i = 0; i < steps.length; i++) {
            int sx = bx + RIGHT_X + i * 31;
            drawRecipeSlot(g, sx, y, steps[i], true);
            if (i < steps.length - 1) {
                g.text(this.font, ">", sx + 23, y + 6, COL_INK_MUTED, false);
            }
        }

        y += 30;
        g.text(this.font, "Favorite Foods:", bx + RIGHT_X, y, COL_ACCENT, false);
        y += 12;
        List<ItemStack> foods = sp.diet() == Diet.PLANTS
                ? List.of(new ItemStack(Items.WHEAT), new ItemStack(Items.APPLE), new ItemStack(Items.SWEET_BERRIES), new ItemStack(Items.CARROT), new ItemStack(Items.HAY_BLOCK))
                : sp.diet() == Diet.FISH
                ? List.of(new ItemStack(Items.SALMON), new ItemStack(Items.COD), new ItemStack(Items.TROPICAL_FISH), new ItemStack(Items.BEEF))
                : List.of(new ItemStack(Items.BEEF), new ItemStack(Items.PORKCHOP), new ItemStack(Items.MUTTON), new ItemStack(Items.CHICKEN));
        for (int i = 0; i < foods.size(); i++) {
            drawRecipeSlot(g, bx + RIGHT_X + i * 24, y, foods.get(i), false);
        }

        // Scrollable care notes bounded strictly above bottom divider line!
        List<StyledLine> careLines = new ArrayList<>();
        appendWrapped(careLines, "Feed Hatchlings 3x to imprint. Shift+Right-Click to Stay/Follow.", PAGE_W - 6, COL_INK);
        careLines.add(new StyledLine(FormattedCharSequence.EMPTY, COL_INK, 3));
        appendWrapped(careLines, "Feed well-fed Male + Female Adults to lay a Fertilized Egg!", PAGE_W - 6, COL_INK);
        rightMaxScroll = drawScrollableLines(g, careLines, bx + RIGHT_X, y + 27, PAGE_W, by + BOOK_H - 31, rightScroll);
    }

    // =========================================================================
    // SCROLLABLE SCISSORED TEXT & WIDGET HELPERS
    // =========================================================================
    private void appendWrapped(List<StyledLine> out, String text, int maxWidth, int color) {
        for (FormattedCharSequence line : this.font.split(Component.literal(text), maxWidth)) {
            out.add(new StyledLine(line, color, 9));
        }
    }

    private int drawWrappedDirect(GuiGraphicsExtractor g, String text, int x, int y, int maxWidth, int color) {
        for (FormattedCharSequence line : this.font.split(Component.literal(text), maxWidth)) {
            g.text(this.font, line, x, y, color, false);
            y += 9;
        }
        return y;
    }

    private int drawScrollableLines(GuiGraphicsExtractor g, List<StyledLine> lines, int x, int topY, int width, int bottomY, int scrollOffset) {
        int viewH = Math.max(10, bottomY - topY);
        int totalH = 0;
        for (StyledLine l : lines) {
            totalH += l.height;
        }
        int maxScroll = Math.max(0, totalH - viewH);
        int clamped = Math.max(0, Math.min(scrollOffset, maxScroll));

        g.enableScissor(x, topY, x + width, bottomY);
        int curY = topY - clamped;
        for (StyledLine l : lines) {
            if (curY + l.height >= topY && curY <= bottomY) {
                g.text(this.font, l.text, x, curY, l.color, false);
            }
            curY += l.height;
        }
        g.disableScissor();

        // Subtle warm parchment scrollbar track & thumb when content overflows!
        if (maxScroll > 0) {
            int trackX = x + width - 3;
            g.fill(trackX, topY, trackX + 2, bottomY, 0x448C704C);
            int thumbH = Math.max(12, Math.round((float) viewH * viewH / totalH));
            int thumbY = topY + Math.round((float) clamped / maxScroll * (viewH - thumbH));
            g.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, 0xCC7A441C);
        }
        return maxScroll;
    }

    private void drawRecipeSlot(GuiGraphicsExtractor g, int x, int y, ItemStack stack, boolean allowJump) {
        g.fill(x, y, x + 22, y + 22, COL_SLOT_BORDER);
        g.fill(x + 1, y + 1, x + 21, y + 21, COL_SLOT_BG);
        if (!stack.isEmpty()) {
            drawInteractiveItem(g, stack, x + 3, y + 3, allowJump);
        }
    }

    private void drawInteractiveItem(GuiGraphicsExtractor g, ItemStack stack, int x, int y, boolean allowJump) {
        g.fakeItem(stack, x, y);
        if (stack.getCount() > 1) {
            g.itemDecorations(this.font, stack, x, y);
        }
        hoverStacks.add(new HoverStack(x, y, stack));
        if (allowJump) {
            EntryRef ref = itemToEntry.get(stack.getItem());
            if (ref != null && (ref.catIdx != activeCategory || ref.entryIdx != activeEntry)) {
                clickZones.add(new ClickZone(x - 2, y - 2, 20, 20, () -> {
                    activeCategory = ref.catIdx;
                    activeEntry = ref.entryIdx;
                    entryPage = 0;
                    resetScroll();
                    playPageSound();
                }));
            }
        }
    }

    private void drawNavLink(GuiGraphicsExtractor g, int x, int y, String label, int mouseX, int mouseY, Runnable onClick) {
        int w = this.font.width(label) + 6;
        int h = 13;
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        if (hovered) {
            g.fill(x, y, x + w, y + h, COL_HOVER_BG);
        }
        g.text(this.font, label, x + 3, y + 2, hovered ? COL_HOVER_TEXT : COL_INK_MUTED, false);
        clickZones.add(new ClickZone(x, y, w, h, onClick));
    }

    private void renderSpeciesStatCard(GuiGraphicsExtractor g, SpeciesDefinition sp, int x, int y, int w) {
        int h = 42;
        int col2 = x + w / 2 + 2;

        // Warm recessed parchment card frame
        g.fill(x, y, x + w, y + h, COL_SLOT_BORDER);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFEEE0BF);
        // Subtle horizontal dividers between the 3 stat rows
        g.fill(x + 3, y + 14, x + w - 3, y + 15, 0x448C704C);
        g.fill(x + 3, y + 28, x + w - 3, y + 29, 0x448C704C);

        // Row 1: Red Heart (HP) | Iron Sword (ATK)
        int r1 = y + 3;
        drawStatIcon(g, 0, 0, x + 3, r1);
        g.text(this.font, (int) sp.maxHealth() + " HP", x + 16, r1 + 1, 0xFF8C1E1C, false);
        hoverTexts.add(new HoverText(x + 2, r1 - 1, w / 2 - 2, 12, "Max Health: " + (int) sp.maxHealth() + " HP"));

        drawStatIcon(g, 1, 0, col2, r1);
        g.text(this.font, (int) sp.damage() + " ATK", col2 + 13, r1 + 1, COL_INK, false);
        hoverTexts.add(new HoverText(col2 - 1, r1 - 1, w / 2 - 2, 12, "Attack Damage: " + (int) sp.damage()));

        // Row 2: Habitat Icon | Diet Icon
        int r2 = y + 17;
        int habCell = switch (sp.locomotion()) {
            case LAND -> 3;
            case AQUATIC, SEMI_AQUATIC -> 4;
            case FLYING -> 5;
        };
        drawStatIcon(g, habCell, 0, x + 3, r2);
        g.text(this.font, sp.locomotion().displayName(), x + 16, r2 + 1, COL_ACCENT, false);
        hoverTexts.add(new HoverText(x + 2, r2 - 1, w / 2 - 2, 12, "Habitat: " + sp.locomotion().displayName()));

        int dietCol = sp.diet() == Diet.PLANTS ? 6 : (sp.diet() == Diet.MEAT ? 7 : 0);
        int dietRow = sp.diet() == Diet.FISH ? 1 : 0;
        String dietLabel = formatEnumLabel(sp.diet().name());
        drawStatIcon(g, dietCol, dietRow, col2, r2);
        g.text(this.font, dietLabel, col2 + 13, r2 + 1, COL_INK, false);
        hoverTexts.add(new HoverText(col2 - 1, r2 - 1, w / 2 - 2, 12, "Diet: " + dietLabel));

        // Row 3: Temperament / Nature Icon | Adult Scale Icon
        int r3 = y + 31;
        int natCol = switch (sp.temperament()) {
            case DOCILE -> 1;
            case NEUTRAL -> 2;
            case SKITTISH -> 3;
            case TERRITORIAL -> 4;
            case AGGRESSIVE -> 5;
        };
        int natColor = switch (sp.temperament()) {
            case DOCILE -> 0xFF2D6E36;
            case NEUTRAL -> 0xFF2F5682;
            case SKITTISH -> 0xFF8C6214;
            case TERRITORIAL -> 0xFFA44E14;
            case AGGRESSIVE -> 0xFF9E1E1E;
        };
        String natLabel = formatEnumLabel(sp.temperament().name());
        drawStatIcon(g, natCol, 1, x + 3, r3);
        g.text(this.font, trimToWidth(natLabel, w / 2 - 14), x + 16, r3 + 1, natColor, false);
        hoverTexts.add(new HoverText(x + 2, r3 - 1, w / 2 - 2, 12, "Nature: " + natLabel));

        drawStatIcon(g, 2, 0, col2, r3);
        g.text(this.font, sp.scale() + "x", col2 + 13, r3 + 1, COL_INK_MUTED, false);
        hoverTexts.add(new HoverText(col2 - 1, r3 - 1, w / 2 - 2, 12, "Adult Scale: " + sp.scale() + "x"));
    }

    private void drawStatIcon(GuiGraphicsExtractor g, int cellCol, int cellRow, int x, int y) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.625f, 0.625f); // Crisp 10x10 from 16x16 icon cell
        g.blit(RenderPipelines.GUI_TEXTURED, STAT_ICONS_TEXTURE, 0, 0, cellCol * 16.0f, cellRow * 16.0f, 16, 16, 128, 32);
        g.pose().popMatrix();
    }

    private static String formatEnumLabel(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return raw.charAt(0) + raw.substring(1).toLowerCase();
    }

    private void drawMarqueeText(GuiGraphicsExtractor g, String key, String text, int x, int y, int maxWidth, int color, boolean hovered) {
        int textW = this.font.width(text);
        if (textW <= maxWidth) {
            g.text(this.font, text, x, y, color, false);
            return;
        }
        int overflow = textW - maxWidth + 4;
        long now = System.currentTimeMillis();
        MarqueeState st = marqueeStates.computeIfAbsent(key, k -> new MarqueeState(now));
        float dt = Math.min(0.1f, Math.max(0.0f, (now - st.lastMs) / 1000.0f));
        st.lastMs = now;

        if (hovered) {
            if (!st.wasHovered) {
                // Fresh hover: always start cleanly going right after a snappy 0.26s delay (never snaps to end!)
                st.wasHovered = true;
                st.dir = 1;
                st.pauseUntilMs = now + 260L;
            }
            if (now >= st.pauseUntilMs) {
                float speedPxPerSec = 34.0f;
                st.offset += st.dir * speedPxPerSec * dt;
                if (st.offset >= overflow) {
                    st.offset = overflow;
                    st.dir = -1;
                    st.pauseUntilMs = now + 480L;
                } else if (st.offset <= 0.0f) {
                    st.offset = 0.0f;
                    st.dir = 1;
                    st.pauseUntilMs = now + 380L;
                }
            }
        } else {
            // Cursor moved off: immediately stop scrolling and smoothly glide back to 0!
            st.wasHovered = false;
            st.dir = 1;
            st.pauseUntilMs = 0L;
            if (st.offset > 0.0f) {
                st.offset = Math.max(0.0f, st.offset - 125.0f * dt);
            }
        }

        if (!hovered && st.offset <= 0.5f) {
            st.offset = 0.0f;
            g.text(this.font, trimToWidth(text, maxWidth), x, y, color, false);
            return;
        }

        int pxOffset = Math.round(st.offset);
        g.enableScissor(x, y - 1, x + maxWidth, y + 10);
        g.text(this.font, text, x - pxOffset, y, color, false);
        g.disableScissor();
    }

    private String trimToWidth(String text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        String trimmed = text;
        while (trimmed.length() > 3 && this.font.width(trimmed + "...") > maxWidth) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed + "...";
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int bx = (this.width - BOOK_W) / 2;
        int midX = bx + BOOK_W / 2;
        int delta = (int) Math.round(-scrollY * 12.0);
        if (mouseX < midX) {
            if (leftMaxScroll > 0) {
                leftScroll = Math.max(0, Math.min(leftMaxScroll, leftScroll + delta));
                return true;
            }
        } else {
            if (rightMaxScroll > 0) {
                rightScroll = Math.max(0, Math.min(rightMaxScroll, rightScroll + delta));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            double mx = event.x();
            double my = event.y();
            for (ClickZone zone : clickZones) {
                if (mx >= zone.x && mx < zone.x + zone.w && my >= zone.y && my < zone.y + zone.h) {
                    zone.action.run();
                    return true;
                }
            }
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            // Right-click anywhere inside the Field Journal flips cleanly back to the previous page!
            if (navigateBack()) {
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean navigateBack() {
        if (inspectedDino != null) {
            inspectedDino = null;
            activeCategory = -1;
            activeEntry = -1;
            resetScroll();
            playPageSound();
            return true;
        }
        if (activeEntry >= 0) {
            if (entryPage > 0) {
                entryPage--;
                rightScroll = 0;
            } else {
                activeEntry = -1;
                resetScroll();
            }
            playPageSound();
            return true;
        }
        if (activeCategory >= 0) {
            if (categoryPage > 0) {
                categoryPage--;
                marqueeStates.clear();
            } else {
                activeCategory = -1;
                resetScroll();
            }
            playPageSound();
            return true;
        }
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // =========================================================================
    // INTERNAL DATA RECORDS
    // =========================================================================
    private static final class MarqueeState {
        float offset = 0.0f;
        int dir = 1;
        long pauseUntilMs = 0L;
        long lastMs;
        boolean wasHovered = false;

        MarqueeState(long nowMs) {
            this.lastMs = nowMs;
        }
    }

    private record StyledLine(FormattedCharSequence text, int color, int height) {}

    private record Category(String name, String subtitle, ItemStack icon, List<Entry> entries) {}

    private record EntryRef(int catIdx, int entryIdx) {}

    private record ClickZone(int x, int y, int w, int h, Runnable action) {}

    private record HoverStack(int x, int y, ItemStack stack) {}

    private record HoverText(int x, int y, int w, int h, String text) {}

    private record CraftingDiagram(String header, ItemStack[] slots, ItemStack output) {}

    private record ProcessDiagram(String header, List<ItemStack> inputs, ItemStack fuel, List<ItemStack> outputs) {}

    private record WorldgenDiagram(String location, List<ItemStack> sources, List<ItemStack> drops) {}

    private record Entry(
            String title,
            ItemStack icon,
            String description,
            @Nullable CraftingDiagram crafting,
            @Nullable ProcessDiagram process,
            @Nullable WorldgenDiagram worldgen,
            @Nullable SpeciesDefinition species,
            @Nullable ItemStack speciesChip
    ) {
        int rightPageCount() {
            if (species != null) return 1;
            int pages = 0;
            if (crafting != null) pages++;
            if (process != null) pages++;
            if (worldgen != null) pages++;
            return Math.max(1, pages);
        }

        static Entry crafted(String title, ItemStack icon, String desc, CraftingDiagram crafting) {
            return new Entry(title, icon, desc, crafting, null, null, null, null);
        }

        static Entry machine(String title, ItemStack icon, String desc, CraftingDiagram crafting, ProcessDiagram process) {
            return new Entry(title, icon, desc, crafting, process, null, null, null);
        }

        static Entry processOnly(String title, ItemStack icon, String desc, ProcessDiagram process) {
            return new Entry(title, icon, desc, null, process, null, null, null);
        }

        static Entry worldgen(String title, ItemStack icon, String desc, String location, List<ItemStack> sources, List<ItemStack> drops) {
            return new Entry(title, icon, desc, null, null, new WorldgenDiagram(location, sources, drops), null, null);
        }

        static Entry species(SpeciesDefinition sp, ItemStack spawnEgg, ItemStack boneChip) {
            String note = switch (sp.id()) {
                case "gallimimus" -> "Fast skittish runner that flees from predators and sprinting players.";
                case "triceratops" -> "Armored horned herbivore. Territorial and strong when provoked.";
                case "velociraptor" -> "Agile pack predator that alerts nearby raptors when attacked.";
                case "tyrannosaurus" -> "Massive apex predator. Imprint as a hatchling to earn its loyalty!";
                case "stegosaurus" -> "Plated herbivore with a 4-spike thagomizer tail for defense.";
                case "brachiosaurus" -> "Gentle towering giant with huge health and peaceful temperament.";
                case "spinosaurus" -> "Semi-aquatic sail-backed apex hunter that loves fish and meat.";
                case "ankylosaurus" -> "Heavy armored living tank that retaliates hard when threatened.";
                case "parasaurolophus" -> "Graceful crested hadrosaur with resonant calls and swift flight.";
                case "dilophosaurus" -> "Double-crested, frilled hunter with fierce speed and aggression.";
                case "carnotaurus" -> "Blazing-fast horned apex runner with a blunt skull and tiny arms.";
                case "dryosaurus" -> "Friendly, nimble woodland herbivore — great starter dinosaur!";
                case "pteranodon" -> "Soaring crested pterosaur that glides high over oceans and cliffs hunting fish.";
                case "quetzalcoatlus" -> "Colossal sky apex pterosaur with a spear-like beak. Attacks players if wild!";
                case "plesiosaurus" -> "Graceful long-necked marine reptile that propels itself with four broad flippers.";
                case "mosasaurus" -> "Apex deep-sea leviathan with bone-crushing jaws. Hunts swimmers on sight!";
                case "coelacanth" -> "Ancient lobe-finned 'living fossil' fish with shimmering speckled scales and four fleshy fins. Peaceful aquarium favorite!";
                case "trilobite" -> "Cambrian armored 3-lobed seafloor arthropod that peacefully glides along sandy ocean bottoms.";
                case "dunkleosteus" -> "Devonian armored apex placoderm with self-sharpening guillotine bone jaws. Fierce aquatic predator!";
                case "dodo" -> "Plump, friendly extinct island bird with a big hooked beak and fluffy tail plume. Loves berries and crops!";
                case "dimetrodon" -> "Permian sail-backed apex synapsid predator — older than the dinosaurs themselves! Basks with its towering ribbed sail.";
                case "pachycephalosaurus" -> "Dome-headed herbivore crowned with bony spikes. Territorial battering-ram defender when provoked!";
                case "therizinosaurus" -> "Towering feathered herbivore wielding three gigantic scythe claws on each hand. Peaceful until challenged!";
                case "allosaurus" -> "Sleek Jurassic apex predator sporting twin scarlet brow crests and powerful 3-clawed arms.";
                case "compsognathus" -> "Tiny, blazing-fast chicken-sized pack hunter that swarms prey when hungry!";
                default -> "Prehistoric creature revived from ancient fossil DNA.";
            };
            return new Entry(sp.displayName(), spawnEgg, note, null, null, null, sp, boneChip);
        }
    }
}
