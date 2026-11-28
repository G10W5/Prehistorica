package com.prehistorica.item.client;

import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class FieldJournalScreen extends Screen {
    private static final int BOOK_W = 256;
    private static final int BOOK_H = 192;

    private final List<Page> pages = new ArrayList<>();
    private int currentPage = 0;
    private Button prevButton;
    private Button nextButton;

    public FieldJournalScreen() {
        super(Component.translatable("item.prehistorica.field_journal"));
        buildPages();
    }

    private void buildPages() {
        pages.clear();

        pages.add(new Page(
                "1. Welcome to Prehistorica",
                List.of(
                        "You are a field paleontologist",
                        "bringing extinct dinosaurs back!",
                        "",
                        "Core Revival Loop:",
                        " 1) Mine Fossils & Amber or find",
                        "    Surface Dig Site camps",
                        " 2) Clean fossils in Fossil Bench",
                        " 3) Extract DNA in Genetic Lab",
                        " 4) Boost purity & fertilize eggs",
                        "    in the Bio-Splicer",
                        " 5) Hatch babies in the Incubator",
                        " 6) Feed & imprint them to Adult!"
                )
        ));

        pages.add(new Page(
                "2. Fossils, Amber & Dig Sites",
                List.of(
                        "Underground Deposits:",
                        " - Fossiliferous Dirt/Sand/Gravel",
                        "   Drops 1-2 Fossil Bones",
                        " - Deepslate Fossil (y -56 to -8)",
                        "   Drops 2-3 Bones + 35% Amber!",
                        " - Amber Ore (y 0 to 64)",
                        "   High-purity DNA (55-85%)!",
                        "",
                        "Surface Dig Sites:",
                        " Look for explorer tents in",
                        " Plains, Savanna, Desert &",
                        " Badlands for fossil pits,",
                        " a Fossil Bench & supply chests!"
                )
        ));

        pages.add(new Page(
                "3. Machines & Biotech Fuel",
                List.of(
                        "All 4 machines burn Biotech Fuel",
                        "(Coal + Nutrient Paste) or Coal.",
                        "",
                        "Fossil Bench:",
                        " Fossil Bones -> Bone Chip + Silt",
                        "Genetic Lab:",
                        " Chip/Silt/Amber + Empty Vial",
                        " -> Species DNA Vial (30-85%)",
                        "Bio-Splicer:",
                        " 2x Same DNA -> +15% Purity!",
                        " DNA (>=50%) + Host Egg ->",
                        " Fertilized Dinosaur Egg!",
                        "Incubator: Egg -> Baby Dino!"
                )
        ));

        pages.add(new Page(
                "4. Raising, Imprinting & Breeding",
                List.of(
                        "Growth Stages:",
                        " Hatchling -> Juvenile -> Adult",
                        " Hand-feed food to heal, fill",
                        " hunger, and speed up growth!",
                        "",
                        "Imprinting:",
                        " Feed a Hatchling 3x to imprint!",
                        " Imprinted dinos never attack",
                        " you, follow/stay on Shift+RClick,",
                        " and carnivores defend you!",
                        "",
                        "Breeding & Care:",
                        " Feed Male+Female Adults to lay",
                        " a Fertilized Egg. Heal w/ Vet Kit."
                )
        ));

        List<SpeciesDefinition> all = new ArrayList<>(SpeciesRegistry.all());
        int perPage = 4;
        int pageNum = 5;
        for (int i = 0; i < all.size(); i += perPage) {
            List<String> lines = new ArrayList<>();
            int end = Math.min(all.size(), i + perPage);
            for (int j = i; j < end; j++) {
                SpeciesDefinition s = all.get(j);
                lines.add(s.displayName() + " [" + s.diet().name() + "]");
                lines.add("  " + s.temperament().name() + " | HP:" + (int) s.maxHealth()
                        + " ATK:" + (int) s.damage() + " Scale:" + s.scale() + "x");
                lines.add("");
            }
            pages.add(new Page(pageNum + ". Species Compendium", lines));
            pageNum++;
        }

        pages.add(new Page(
                pageNum + ". Customizing Sounds",
                List.of(
                        "Every dinosaur has its own",
                        "dedicated sound events ready for",
                        "your own recordings!",
                        "",
                        "Resource pack path:",
                        " assets/prehistorica/sounds/",
                        "   entity/<species>/ambient.ogg",
                        "   entity/<species>/hurt.ogg",
                        "   entity/<species>/death.ogg",
                        "   entity/<species>/attack.ogg",
                        "",
                        "Drop in any .ogg file to swap",
                        "placeholder roars anytime!"
                )
        ));
    }

    @Override
    protected void init() {
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        this.prevButton = this.addRenderableWidget(Button.builder(Component.literal("< Prev"), btn -> {
            if (currentPage > 0) {
                currentPage--;
                updateButtons();
            }
        }).bounds(left + 14, top + BOOK_H - 28, 56, 20).build());

        this.nextButton = this.addRenderableWidget(Button.builder(Component.literal("Next >"), btn -> {
            if (currentPage < pages.size() - 1) {
                currentPage++;
                updateButtons();
            }
        }).bounds(left + BOOK_W - 70, top + BOOK_H - 28, 56, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"), btn -> this.onClose())
                .bounds(left + (BOOK_W - 56) / 2, top + BOOK_H - 28, 56, 20).build());

        updateButtons();
    }

    private void updateButtons() {
        if (prevButton != null) {
            prevButton.active = currentPage > 0;
        }
        if (nextButton != null) {
            nextButton.active = currentPage < pages.size() - 1;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        // Leather cover border
        graphics.fill(left - 5, top - 5, left + BOOK_W + 5, top + BOOK_H + 5, 0xFF3E2614);
        graphics.fill(left - 3, top - 3, left + BOOK_W + 3, top + BOOK_H + 3, 0xFF6B4223);
        // Warm parchment page
        graphics.fill(left, top, left + BOOK_W, top + BOOK_H, 0xFFF2E6C9);
        graphics.fill(left + 4, top + 4, left + BOOK_W - 4, top + 24, 0xFFE2D0A4);
        graphics.fill(left + 4, top + 24, left + BOOK_W - 4, top + 25, 0xFF8C6B3F);

        Page page = pages.get(currentPage);
        graphics.text(this.font, page.title(), left + 12, top + 10, 0xFF3B2410, false);
        String pageCounter = (currentPage + 1) + "/" + pages.size();
        graphics.text(this.font, pageCounter, left + BOOK_W - 34, top + 10, 0xFF6E512E, false);

        int y = top + 32;
        for (String line : page.lines()) {
            int color = line.endsWith(":") ? 0xFF7A3B12 : 0xFF2B2118;
            graphics.text(this.font, line, left + 12, y, color, false);
            y += 10;
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Page(String title, List<String> lines) {
    }
}
