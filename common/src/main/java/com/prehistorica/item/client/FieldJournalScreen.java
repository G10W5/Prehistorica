package com.prehistorica.item.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.Diet;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FieldJournalScreen extends Screen {
    private static final Identifier BOOK_TEXTURE = Prehistorica.id("textures/gui/field_journal_book.png");
    private static final int BOOK_W = 312;
    private static final int BOOK_H = 204;
    private static final int LEFT_X = 16;
    private static final int RIGHT_X = 168;
    private static final int PAGE_W = 128;
    private static final int ENTRIES_PER_PAGE = 7;

    private final List<Category> categories = new ArrayList<>();
    private final Map<Item, EntryRef> itemToEntry = new LinkedHashMap<>();
    private final List<ClickZone> clickZones = new ArrayList<>();
    private final List<HoverStack> hoverStacks = new ArrayList<>();

    private int activeCategory = -1; // -1 = Home spread
    private int categoryPage = 0;
    private int activeEntry = -1;    // -1 = Category list spread
    private int entryPage = 0;

    public FieldJournalScreen() {
        super(Component.translatable("item.prehistorica.field_journal"));
        buildEncyclopedia();
    }

    private void playPageSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
    }

    // =========================================================================
    // ENCYCLOPEDIA DATA (Categories -> Entries -> Recipes / Process / Species)
    // =========================================================================
    private void buildEncyclopedia() {
        categories.clear();
        itemToEntry.clear();

        // --- Category 1: Fossils & Worldgen ---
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
                "Fossilized prehistoric tree resin embedded in stone (Y 0 to 64). Drops 1-2 Amber Chunks, which extract directly into high-purity DNA (55-85%) inside the Genetic Lab.",
                "Overworld Stone: Y 0 to 64",
                List.of(new ItemStack(ModItems.AMBER_ORE.get())),
                List.of(new ItemStack(ModItems.AMBER_CHUNK.get(), 2))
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
                "Abandoned paleontologist camps generate on the surface in Plains, Savanna, Desert, Badlands, and Meadow biomes. Each camp has an excavated fossil pit, a Fossil Bench, and a Supply Chest.",
                "Plains, Savanna, Desert, Badlands",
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
                "Stage 1 revival station. Cleans raw Fossil Bones into an identified Species Bone Chip plus a Sediment Sample. Runs on Biotech Fuel (best) or Coal.",
                shaped3x3(new ItemStack(ModItems.FOSSIL_BENCH.get()),
                        Items.BONE_MEAL, Items.BONE_MEAL, Items.BONE_MEAL,
                        Items.OAK_PLANKS, Items.CRAFTING_TABLE, Items.OAK_PLANKS,
                        Items.OAK_PLANKS, null, Items.OAK_PLANKS),
                new ProcessDiagram(
                        "Fossil Cleaning (8s)",
                        List.of(new ItemStack(ModItems.FOSSIL_BONES.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(new ItemStack(ModItems.boneChip("tyrannosaurus").get()), new ItemStack(ModItems.SEDIMENT_SAMPLE.get()))
                )
        ));
        machineEntries.add(Entry.machine(
                "Genetic Lab",
                new ItemStack(ModItems.GENETIC_LAB.get()),
                "Stage 2 revival station. Extracts dinosaur DNA from a Bone Chip (target species, 35-65%), Sediment Sample (30-60%), or Amber Chunk (55-85%) into an Empty Vial.",
                shaped3x3(new ItemStack(ModItems.GENETIC_LAB.get()),
                        Items.IRON_INGOT, Items.GLASS, Items.IRON_INGOT,
                        Items.GLASS, Items.REDSTONE, Items.GLASS,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT),
                new ProcessDiagram(
                        "DNA Extraction (10s)",
                        List.of(new ItemStack(ModItems.AMBER_CHUNK.get()), new ItemStack(ModItems.EMPTY_VIAL.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(DnaVialItem.createStack("tyrannosaurus", 75))
                )
        ));
        machineEntries.add(Entry.machine(
                "Bio-Splicer",
                new ItemStack(ModItems.BIO_SPLICER.get()),
                "Stage 3 revival station with two modes: combine 2 matching DNA Vials to boost purity (+15% above average), OR splice a viable DNA Vial (>=50%) with a Host Egg to create a Fertilized Dinosaur Egg!",
                shaped3x3(new ItemStack(ModItems.BIO_SPLICER.get()),
                        Items.IRON_INGOT, Items.GLASS, Items.IRON_INGOT,
                        Items.DIAMOND, ModItems.AMBER_CHUNK.get(), Items.DIAMOND,
                        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT),
                new ProcessDiagram(
                        "Splicing & Fertilization",
                        List.of(DnaVialItem.createStack("triceratops", 65), new ItemStack(ModItems.HOST_EGG.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(FertilizedEggItem.createStack("triceratops", 65))
                )
        ));
        machineEntries.add(Entry.machine(
                "Incubator",
                new ItemStack(ModItems.INCUBATOR.get()),
                "Final revival station! Place a Fertilized Dinosaur Egg and Biotech Fuel inside. Higher DNA purity hatches faster. When complete, a baby Hatchling dinosaur spawns right on top!",
                shaped3x3(new ItemStack(ModItems.INCUBATOR.get()),
                        Items.GLASS, Items.GLASS, Items.GLASS,
                        Items.IRON_INGOT, Items.HAY_BLOCK, Items.IRON_INGOT,
                        Items.IRON_INGOT, Items.REDSTONE_TORCH, Items.IRON_INGOT),
                new ProcessDiagram(
                        "Gestation -> Baby Dino",
                        List.of(FertilizedEggItem.createStack("velociraptor", 85)),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(new ItemStack(ModItems.allSpawnEggs().get("velociraptor").get()))
                )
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
                "Nutrient Paste",
                new ItemStack(ModItems.NUTRIENT_PASTE.get()),
                "Organic bio-medium used to craft both Biotech Fuel for machines and Host Eggs for dinosaur embryos.",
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
                "Nutrient-enriched surrogate egg shell. Combine with a >=50% purity DNA Vial in the Bio-Splicer to create a Fertilized Dinosaur Egg.",
                shapeless(new ItemStack(ModItems.HOST_EGG.get()),
                        Items.EGG, ModItems.NUTRIENT_PASTE.get(), Items.BONE_MEAL)
        ));
        itemEntries.add(Entry.processOnly(
                "DNA Vial",
                DnaVialItem.createStack("tyrannosaurus", 80),
                "Stores sequenced species DNA and its purity percentage (1-100%). Vials below 50% must be merged with another vial of the same species in the Bio-Splicer.",
                new ProcessDiagram(
                        "Extract in Genetic Lab",
                        List.of(new ItemStack(ModItems.boneChip("tyrannosaurus").get()), new ItemStack(ModItems.EMPTY_VIAL.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(DnaVialItem.createStack("tyrannosaurus", 60))
                )
        ));
        itemEntries.add(Entry.processOnly(
                "Fertilized Dinosaur Egg",
                FertilizedEggItem.createStack("triceratops", 85),
                "A living dinosaur embryo ready for the Incubator. Can also be laid by breeding two well-fed opposite-gender adult dinosaurs of the same species!",
                new ProcessDiagram(
                        "Fertilize in Bio-Splicer",
                        List.of(DnaVialItem.createStack("triceratops", 85), new ItemStack(ModItems.HOST_EGG.get())),
                        new ItemStack(ModItems.BIOTECH_FUEL.get()),
                        List.of(FertilizedEggItem.createStack("triceratops", 85))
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
                "Field Journal",
                new ItemStack(ModItems.FIELD_JOURNAL.get()),
                "Your interactive paleontologist's guide. Granted automatically on first world join, and craftable anytime if lost.",
                shapeless(new ItemStack(ModItems.FIELD_JOURNAL.get()),
                        Items.BOOK, ModItems.FOSSIL_BONES.get())
        ));

        // --- Category 4: Dinosaurs (all 8 species dynamically) ---
        List<Entry> dinoEntries = new ArrayList<>();
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            Item spawnEgg = ModItems.allSpawnEggs().get(species.id()).get();
            Item boneChip = ModItems.boneChip(species.id()).get();
            dinoEntries.add(Entry.species(species, new ItemStack(spawnEgg), new ItemStack(boneChip)));
        }

        addCategory("Fossils & World", "Excavating bones, amber & dig sites",
                new ItemStack(ModItems.DEEPSLATE_FOSSIL_DEPOSIT.get()), worldEntries);
        addCategory("Revival Machines", "Fossil Bench to Incubator pipeline",
                new ItemStack(ModItems.FOSSIL_BENCH.get()), machineEntries);
        addCategory("Genetics & Gear", "Vials, fuel, host eggs & field kits",
                DnaVialItem.createStack("velociraptor", 100), itemEntries);
        addCategory("Dinosaurs (" + dinoEntries.size() + ")", "Species stats, diet & imprinting",
                new ItemStack(ModItems.allSpawnEggs().get("tyrannosaurus").get()), dinoEntries);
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
    // RENDERING (Double-Page Lexica Botania Layout)
    // =========================================================================
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        clickZones.clear();
        hoverStacks.clear();

        int bx = (this.width - BOOK_W) / 2;
        int by = (this.height - BOOK_H) / 2;

        // Render open double-page hardcover book texture
        graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, bx, by, 0.0f, 0.0f, BOOK_W, BOOK_H, 512, 256);

        if (activeCategory < 0) {
            renderHomeSpread(graphics, bx, by, mouseX, mouseY);
        } else if (activeEntry < 0) {
            renderCategorySpread(graphics, bx, by, mouseX, mouseY);
        } else {
            renderEntrySpread(graphics, bx, by, mouseX, mouseY);
        }

        // Hover tooltip for any rendered item icon
        for (HoverStack hs : hoverStacks) {
            if (mouseX >= hs.x && mouseX < hs.x + 16 && mouseY >= hs.y && mouseY < hs.y + 16 && !hs.stack.isEmpty()) {
                graphics.setTooltipForNextFrame(this.font, hs.stack, mouseX, mouseY);
                break;
            }
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void renderHomeSpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        // Left page ribbon banner
        g.text(this.font, "Field Journal", bx + 14, by + 20, 0xFFF4DC68, true);
        g.text(this.font, "Prehistorica v0.2.1", bx + 14, by + 30, 0xFFAED8B4, false);

        int y = by + 50;
        y = drawWrapped(g, "Your guide to excavating fossils, extracting DNA, incubating eggs, and raising prehistoric dinosaurs.", bx + LEFT_X, y, PAGE_W, 0xFF3A2A1A);
        y += 6;
        g.text(this.font, "Quick Progression:", bx + LEFT_X, y, 0xFF1F542C, false);
        y += 11;
        y = drawWrapped(g, "1. Mine Fossils/Amber or loot Surface Dig Sites.", bx + LEFT_X, y, PAGE_W, 0xFF423222);
        y = drawWrapped(g, "2. Fossil Bench -> Genetic Lab -> Bio-Splicer -> Incubator.", bx + LEFT_X, y + 2, PAGE_W, 0xFF423222);
        y = drawWrapped(g, "3. Hand-feed Hatchlings 3x to imprint them!", bx + LEFT_X, y + 2, PAGE_W, 0xFF423222);

        // Discovery roster bar at bottom left
        int barX = bx + LEFT_X;
        int barY = by + BOOK_H - 30;
        g.text(this.font, "Roster: " + SpeciesRegistry.count() + " Dinosaurs", barX, barY - 10, 0xFF4A3620, false);
        g.fill(barX, barY, barX + PAGE_W, barY + 9, 0xFF564836);
        g.fill(barX + 1, barY + 1, barX + PAGE_W - 1, barY + 8, 0xFFE6C83A);

        // Right page: "Categories" interactive icon tiles (like Lexica Botania!)
        String header = "Categories";
        int hw = this.font.width(header);
        g.text(this.font, header, bx + RIGHT_X + (PAGE_W - hw) / 2, by + 20, 0xFF3A2A1A, false);

        int startY = by + 46;
        for (int i = 0; i < categories.size(); i++) {
            Category cat = categories.get(i);
            int rowY = startY + i * 30;
            int rx = bx + RIGHT_X - 2;
            int rw = PAGE_W + 4;
            int rh = 26;
            boolean hovered = mouseX >= rx && mouseX < rx + rw && mouseY >= rowY && mouseY < rowY + rh;
            if (hovered) {
                g.fill(rx, rowY, rx + rw, rowY + rh, 0x44367844);
                g.fill(rx, rowY, rx + 2, rowY + rh, 0xFF286636);
            } else {
                g.fill(rx, rowY + rh - 1, rx + rw, rowY + rh, 0x33A89674);
            }
            drawInteractiveItem(g, cat.icon, rx + 5, rowY + 5, false);
            g.text(this.font, cat.name, rx + 26, rowY + 4, hovered ? 0xFF184A24 : 0xFF2E2216, false);
            g.text(this.font, trimToWidth(cat.subtitle, PAGE_W - 26), rx + 26, rowY + 14, 0xFF6B5842, false);

            int idx = i;
            clickZones.add(new ClickZone(rx, rowY, rw, rh, () -> {
                activeCategory = idx;
                categoryPage = 0;
                activeEntry = -1;
                playPageSound();
            }));
        }
    }

    private void renderCategorySpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        Category cat = categories.get(activeCategory);

        // Left page ribbon & summary
        g.text(this.font, trimToWidth(cat.name, 124), bx + 14, by + 23, 0xFFF4DC68, true);

        int iconX = bx + LEFT_X + (PAGE_W - 24) / 2;
        int iconY = by + 50;
        g.fill(iconX - 2, iconY - 2, iconX + 22, iconY + 22, 0xFF8C7A5B);
        g.fill(iconX - 1, iconY - 1, iconX + 21, iconY + 21, 0xFFE5D7B2);
        drawInteractiveItem(g, cat.icon, iconX + 2, iconY + 2, false);

        int y = by + 80;
        y = drawWrapped(g, cat.subtitle + ".", bx + LEFT_X, y, PAGE_W, 0xFF3A2A1A);
        y += 8;
        drawWrapped(g, "Click any entry on the right page to view its description, crafting recipe, or revival details.", bx + LEFT_X, y, PAGE_W, 0xFF5A4834);

        drawNavLink(g, bx + LEFT_X, by + BOOK_H - 25, "< Categories", mouseX, mouseY, () -> {
            activeCategory = -1;
            activeEntry = -1;
            playPageSound();
        });

        // Right page: clickable entry index
        String header = "Entries (" + cat.entries.size() + ")";
        int hw = this.font.width(header);
        g.text(this.font, header, bx + RIGHT_X + (PAGE_W - hw) / 2, by + 20, 0xFF3A2A1A, false);

        int totalPages = Math.max(1, (cat.entries.size() + ENTRIES_PER_PAGE - 1) / ENTRIES_PER_PAGE);
        categoryPage = Math.max(0, Math.min(categoryPage, totalPages - 1));
        int start = categoryPage * ENTRIES_PER_PAGE;
        int end = Math.min(cat.entries.size(), start + ENTRIES_PER_PAGE);

        int listY = by + 42;
        for (int i = start; i < end; i++) {
            Entry e = cat.entries.get(i);
            int rowY = listY + (i - start) * 18;
            int rx = bx + RIGHT_X - 2;
            int rw = PAGE_W + 4;
            int rh = 17;
            boolean hovered = mouseX >= rx && mouseX < rx + rw && mouseY >= rowY && mouseY < rowY + rh;
            if (hovered) {
                g.fill(rx, rowY, rx + rw, rowY + rh, 0x44367844);
            }
            drawInteractiveItem(g, e.icon, rx + 2, rowY, false);
            g.text(this.font, trimToWidth(e.title, PAGE_W - 22), rx + 21, rowY + 4, hovered ? 0xFF184A24 : 0xFF2E2216, false);

            int eIdx = i;
            clickZones.add(new ClickZone(rx, rowY, rw, rh, () -> {
                activeEntry = eIdx;
                entryPage = 0;
                playPageSound();
            }));
        }

        if (totalPages > 1) {
            String pg = (categoryPage + 1) + "/" + totalPages;
            g.text(this.font, pg, bx + RIGHT_X + (PAGE_W - this.font.width(pg)) / 2, by + BOOK_H - 24, 0xFF5A4834, false);
            if (categoryPage > 0) {
                drawNavLink(g, bx + RIGHT_X, by + BOOK_H - 25, "< Prev", mouseX, mouseY, () -> {
                    categoryPage--;
                    playPageSound();
                });
            }
            if (categoryPage < totalPages - 1) {
                drawNavLink(g, bx + RIGHT_X + PAGE_W - 34, by + BOOK_H - 25, "Next >", mouseX, mouseY, () -> {
                    categoryPage++;
                    playPageSound();
                });
            }
        }
    }

    private void renderEntrySpread(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        Category cat = categories.get(activeCategory);
        Entry entry = cat.entries.get(activeEntry);

        // Left page: Ribbon title + icon + full description
        g.text(this.font, trimToWidth(entry.title, 126), bx + 14, by + 23, 0xFFF4DC68, true);

        int iconX = bx + LEFT_X;
        int iconY = by + 48;
        g.fill(iconX - 2, iconY - 2, iconX + 18, iconY + 18, 0xFF8C7A5B);
        g.fill(iconX - 1, iconY - 1, iconX + 17, iconY + 17, 0xFFE5D7B2);
        drawInteractiveItem(g, entry.icon, iconX, iconY, false);
        g.text(this.font, trimToWidth(cat.name, PAGE_W - 24), iconX + 22, iconY + 4, 0xFF5E4A32, false);

        int y = by + 72;
        if (entry.species != null) {
            SpeciesDefinition sp = entry.species;
            g.text(this.font, "Diet: " + sp.diet().name(), bx + LEFT_X, y, 0xFF1F542C, false);
            y += 10;
            g.text(this.font, "Nature: " + sp.temperament().name(), bx + LEFT_X, y, 0xFF6B3A1E, false);
            y += 10;
            g.text(this.font, "HP: " + (int) sp.maxHealth() + "  ATK: " + (int) sp.damage(), bx + LEFT_X, y, 0xFF2E2216, false);
            y += 10;
            g.text(this.font, "Adult Scale: " + sp.scale() + "x", bx + LEFT_X, y, 0xFF2E2216, false);
            y += 12;
            drawWrapped(g, entry.description, bx + LEFT_X, y, PAGE_W, 0xFF3A2A1A);
        } else {
            drawWrapped(g, entry.description, bx + LEFT_X, y, PAGE_W, 0xFF3A2A1A);
        }

        drawNavLink(g, bx + LEFT_X, by + BOOK_H - 25, "< Back", mouseX, mouseY, () -> {
            activeEntry = -1;
            playPageSound();
        });

        // Right page: Recipe grid / Process diagram / Worldgen drops / Species revival flow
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
            g.text(this.font, pg, bx + RIGHT_X + (PAGE_W - this.font.width(pg)) / 2, by + BOOK_H - 24, 0xFF5A4834, false);
            if (entryPage > 0) {
                drawNavLink(g, bx + RIGHT_X, by + BOOK_H - 25, "< Recipe", mouseX, mouseY, () -> {
                    entryPage--;
                    playPageSound();
                });
            }
            if (entryPage < totalRightPages - 1) {
                drawNavLink(g, bx + RIGHT_X + PAGE_W - 42, by + BOOK_H - 25, "Usage >", mouseX, mouseY, () -> {
                    entryPage++;
                    playPageSound();
                });
            }
        }
    }

    private void renderCraftingRightPage(GuiGraphicsExtractor g, int bx, int by, CraftingDiagram recipe) {
        String hdr = recipe.header;
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 20, 0xFF3A2A1A, false);

        // Connected output slot at top (Lexica Botania style!)
        int outX = bx + RIGHT_X + (PAGE_W - 22) / 2;
        int outY = by + 44;
        int gridX = bx + RIGHT_X + (PAGE_W - 66) / 2;
        int gridY = by + 76;

        // Decorative connecting pipes from 3x3 grid up into output box
        g.fill(outX - 10, outY + 10, outX, outY + 12, 0xFF9C8D70);
        g.fill(outX + 22, outY + 10, outX + 32, outY + 12, 0xFF9C8D70);
        g.fill(outX - 10, outY + 10, outX - 8, gridY + 2, 0xFF9C8D70);
        g.fill(outX + 30, outY + 10, outX + 32, gridY + 2, 0xFF9C8D70);

        drawRecipeSlot(g, outX, outY, recipe.output, false);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int sx = gridX + col * 22;
                int sy = gridY + row * 22;
                drawRecipeSlot(g, sx, sy, recipe.slots[row * 3 + col], true);
            }
        }

        String tip = "Hover items to inspect";
        g.text(this.font, tip, bx + RIGHT_X + (PAGE_W - this.font.width(tip)) / 2, by + 150, 0xFF6B5842, false);
    }

    private void renderProcessRightPage(GuiGraphicsExtractor g, int bx, int by, ProcessDiagram proc) {
        String hdr = proc.header;
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 20, 0xFF3A2A1A, false);

        int baseX = bx + RIGHT_X + 8;
        int topY = by + 56;
        g.text(this.font, "Input:", baseX, topY - 11, 0xFF5A4834, false);
        for (int i = 0; i < proc.inputs.size(); i++) {
            drawRecipeSlot(g, baseX + i * 24, topY, proc.inputs.get(i), true);
        }

        // Fuel slot below input
        int fuelY = topY + 40;
        g.text(this.font, "Fuel:", baseX, fuelY - 10, 0xFF1F542C, false);
        drawRecipeSlot(g, baseX, fuelY, proc.fuel, true);

        // Arrow in middle
        int arrX = bx + RIGHT_X + 60;
        int arrY = topY + 8;
        g.fill(arrX, arrY + 2, arrX + 16, arrY + 6, 0xFF2E6B3E);
        g.fill(arrX + 12, arrY, arrX + 14, arrY + 8, 0xFF2E6B3E);
        g.fill(arrX + 14, arrY + 1, arrX + 16, arrY + 7, 0xFF2E6B3E);
        g.fill(arrX + 16, arrY + 3, arrX + 18, arrY + 5, 0xFF2E6B3E);

        // Output slots on right
        int outX = bx + RIGHT_X + 86;
        g.text(this.font, "Output:", outX - 2, topY - 11, 0xFF5A4834, false);
        for (int i = 0; i < proc.outputs.size(); i++) {
            drawRecipeSlot(g, outX, topY + i * 26, proc.outputs.get(i), true);
        }

        drawWrapped(g, "Tip: Click any Prehistorica item icon to jump straight to its recipe!", bx + RIGHT_X, by + 132, PAGE_W, 0xFF6B5842);
    }

    private void renderWorldgenRightPage(GuiGraphicsExtractor g, int bx, int by, WorldgenDiagram wg) {
        String hdr = "Where to Find";
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 20, 0xFF3A2A1A, false);

        int y = by + 46;
        g.text(this.font, wg.location, bx + RIGHT_X, y, 0xFF1F542C, false);
        y += 16;
        g.text(this.font, "Blocks / Source:", bx + RIGHT_X, y, 0xFF5A4834, false);
        y += 12;
        for (int i = 0; i < wg.sources.size(); i++) {
            drawRecipeSlot(g, bx + RIGHT_X + i * 24, y, wg.sources.get(i), true);
        }
        y += 32;
        g.text(this.font, "Drops / Loot:", bx + RIGHT_X, y, 0xFF5A4834, false);
        y += 12;
        for (int i = 0; i < wg.drops.size(); i++) {
            drawRecipeSlot(g, bx + RIGHT_X + i * 24, y, wg.drops.get(i), true);
        }
    }

    private void renderSpeciesRightPage(GuiGraphicsExtractor g, int bx, int by, Entry entry) {
        SpeciesDefinition sp = entry.species;
        String hdr = "Revival & Care";
        g.text(this.font, hdr, bx + RIGHT_X + (PAGE_W - this.font.width(hdr)) / 2, by + 20, 0xFF3A2A1A, false);

        int y = by + 46;
        g.text(this.font, "Revival Path:", bx + RIGHT_X, y, 0xFF1F542C, false);
        y += 13;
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
                g.text(this.font, ">", sx + 23, y + 6, 0xFF5E4A32, false);
            }
        }

        y += 34;
        g.text(this.font, "Favorite Foods:", bx + RIGHT_X, y, 0xFF1F542C, false);
        y += 13;
        List<ItemStack> foods = sp.diet() == Diet.PLANTS
                ? List.of(new ItemStack(Items.WHEAT), new ItemStack(Items.APPLE), new ItemStack(Items.SWEET_BERRIES), new ItemStack(Items.CARROT), new ItemStack(Items.HAY_BLOCK))
                : sp.diet() == Diet.FISH
                ? List.of(new ItemStack(Items.SALMON), new ItemStack(Items.COD), new ItemStack(Items.TROPICAL_FISH), new ItemStack(Items.BEEF))
                : List.of(new ItemStack(Items.BEEF), new ItemStack(Items.PORKCHOP), new ItemStack(Items.MUTTON), new ItemStack(Items.CHICKEN));
        for (int i = 0; i < foods.size(); i++) {
            drawRecipeSlot(g, bx + RIGHT_X + i * 24, y, foods.get(i), false);
        }

        y += 30;
        drawWrapped(g, "Feed Hatchlings 3x to imprint. Shift+RClick to Stay/Follow. Feed Male + Female Adults to lay an egg!", bx + RIGHT_X, y, PAGE_W, 0xFF423222);
    }

    // =========================================================================
    // WIDGET & DRAWING HELPERS
    // =========================================================================
    private void drawRecipeSlot(GuiGraphicsExtractor g, int x, int y, ItemStack stack, boolean allowJump) {
        g.fill(x, y, x + 22, y + 22, 0xFF9A8B6E);
        g.fill(x + 1, y + 1, x + 21, y + 21, 0xFFE9DEC0);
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
            g.fill(x, y, x + w, y + h, 0x33286636);
        }
        g.text(this.font, label, x + 3, y + 2, hovered ? 0xFF144B20 : 0xFF5A4226, false);
        clickZones.add(new ClickZone(x, y, w, h, onClick));
    }

    private int drawWrapped(GuiGraphicsExtractor g, String text, int x, int y, int maxWidth, int color) {
        List<FormattedCharSequence> lines = this.font.split(Component.literal(text), maxWidth);
        for (FormattedCharSequence line : lines) {
            g.text(this.font, line, x, y, color, false);
            y += 9;
        }
        return y;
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x();
            double my = event.y();
            for (ClickZone zone : clickZones) {
                if (mx >= zone.x && mx < zone.x + zone.w && my >= zone.y && my < zone.y + zone.h) {
                    zone.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // =========================================================================
    // INTERNAL DATA RECORDS
    // =========================================================================
    private record Category(String name, String subtitle, ItemStack icon, List<Entry> entries) {}

    private record EntryRef(int catIdx, int entryIdx) {}

    private record ClickZone(int x, int y, int w, int h, Runnable action) {}

    private record HoverStack(int x, int y, ItemStack stack) {}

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
                case "triceratops" -> "Armored horned herbivore. Territorial when provoked.";
                case "velociraptor" -> "Agile pack predator that alerts nearby raptors when attacked.";
                case "tyrannosaurus" -> "Massive apex predator. Imprint as a hatchling to earn its loyalty!";
                case "stegosaurus" -> "Plated herbivore with a spiked thagomizer tail for self-defense.";
                case "brachiosaurus" -> "Gentle towering giant with huge health and peaceful temperament.";
                case "spinosaurus" -> "Semi-aquatic sail-backed apex hunter that loves fish and meat.";
                case "ankylosaurus" -> "Heavy armored tank that retaliates hard when threatened.";
                default -> "Prehistoric dinosaur revived from ancient fossil DNA.";
            };
            return new Entry(sp.displayName(), spawnEgg, note, null, null, null, sp, boneChip);
        }
    }
}
