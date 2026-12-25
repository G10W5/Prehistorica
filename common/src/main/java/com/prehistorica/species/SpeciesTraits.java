package com.prehistorica.species;

import java.util.Map;
import java.util.Set;

/**
 * Pure-Java registry of biological traits, ecological classifications, and default English
 * color-morph display names for all 38 Prehistorica species.
 *
 * <p>Intentionally free of Minecraft runtime imports so unit tests and cross-module helpers
 * can query species traits without bootstrapping Minecraft registries.</p>
 */
public final class SpeciesTraits {
    public static final int MORPH_COUNT = 4;

    private static final String[] FALLBACK_MORPH_NAMES = {
            "Morph 1", "Morph 2", "Morph 3", "Morph 4"
    };

    private static final Set<String> NON_DINO_FAUNA = Set.of(
            "coelacanth",
            "trilobite",
            "dunkleosteus",
            "dodo",
            "dimetrodon",
            "sarcosuchus",
            "megalodon",
            "ichthyosaurus",
            "ammonite",
            "woolly_mammoth",
            "smilodon"
    );

    private static final Set<String> PREHISTORIC_FISH = Set.of(
            "coelacanth",
            "dunkleosteus",
            "megalodon"
    );

    private static final Set<String> SMALL_AQUATIC = Set.of(
            "coelacanth",
            "trilobite",
            "ammonite"
    );

    private static final Set<String> NOCTURNAL = Set.of(
            "velociraptor",
            "dilophosaurus",
            "carnotaurus",
            "utahraptor",
            "smilodon"
    );

    private static final Set<String> BOTTOM_DWELLERS = Set.of(
            "trilobite"
    );

    private static final Map<String, String[]> MORPH_NAMES = Map.ofEntries(
            // Existing 25 species (preserved verbatim from DinoEntity)
            Map.entry("tyrannosaurus", new String[]{"Bronze", "Ashen", "Umber", "Rust Tiger"}),
            Map.entry("triceratops", new String[]{"Crimson Crest", "Olive", "Sandstone", "Slate"}),
            Map.entry("velociraptor", new String[]{"Steel Blue", "Desert Tan", "Russet", "Midnight"}),
            Map.entry("gallimimus", new String[]{"Ochre", "Dune", "Plains Striped", "Dusky"}),
            Map.entry("stegosaurus", new String[]{"Moss", "Ember Plate", "Slate", "Sandstone"}),
            Map.entry("brachiosaurus", new String[]{"Elephant Grey", "Teal", "Sandstone", "Dusk Brown"}),
            Map.entry("spinosaurus", new String[]{"Sunset", "River Olive", "Nile Grey", "Crimson Sail"}),
            Map.entry("ankylosaurus", new String[]{"Olive", "Basalt", "Sandstone", "Rust"}),
            Map.entry("parasaurolophus", new String[]{"Teal Stripe", "Russet", "Forest", "Ivory"}),
            Map.entry("dilophosaurus", new String[]{"Jungle", "Sunburst", "Ash", "Crimson"}),
            Map.entry("carnotaurus", new String[]{"Blood Red", "Charcoal", "Desert", "Swamp"}),
            Map.entry("dryosaurus", new String[]{"Fern", "Sand", "Spotted", "Dusk"}),
            Map.entry("pteranodon", new String[]{"Red Crest", "Gull Grey", "Sunset", "Midnight"}),
            Map.entry("quetzalcoatlus", new String[]{"Ivory", "Stork Black", "Azure", "Earth"}),
            Map.entry("plesiosaurus", new String[]{"Deep Blue", "Kelp", "Pearl", "Abyss"}),
            Map.entry("mosasaurus", new String[]{"Ocean", "Tiger Shark", "Reef", "Orca"}),
            Map.entry("coelacanth", new String[]{"Cobalt Speckled", "Abyssal Indigo", "Emerald Reef", "Golden Fossil"}),
            Map.entry("trilobite", new String[]{"Cambrian Slate", "Amber Chitin", "Jade Reef", "Obsidian Gold"}),
            Map.entry("dunkleosteus", new String[]{"Devonian Iron", "Abyssal Crimson", "Bronze Armor", "Storm Shark"}),
            Map.entry("dodo", new String[]{"Mauritius Ash", "Island Chestnut", "Ivory Plumage", "Slate Blue"}),
            Map.entry("dimetrodon", new String[]{"Permian Rust", "Swamp Jade", "Redrock Canyon", "Ash & Ember"}),
            Map.entry("pachycephalosaurus", new String[]{"Ivory Crown", "Badlands Ochre", "Forest Olive", "Charcoal Bone"}),
            Map.entry("therizinosaurus", new String[]{"Autumn Plumage", "Shadow Crimson", "Forest Moss", "Golden Savannah"}),
            Map.entry("allosaurus", new String[]{"Morrison Crimson", "Slate Hunter", "Savannah Ochre", "Midnight Ridge"}),
            Map.entry("compsognathus", new String[]{"Jungle Green", "Amber Sand", "Moss Speckled", "Coral Reef"}),

            // New 13 species (v1.2.0 — palette-aligned with rendered morph textures v0..v3)
            Map.entry("giganotosaurus", new String[]{"Patagonian Slate", "Crimson Titan", "Andean Ochre", "Obsidian Apex"}),
            Map.entry("styracosaurus", new String[]{"Sunburst Frill", "Jade Shield", "Badlands Rust", "Storm Cobalt"}),
            Map.entry("kentrosaurus", new String[]{"Savannah Terracotta", "Acacia Olive", "Tendaguru Slate", "Kalahari Gold"}),
            Map.entry("utahraptor", new String[]{"Alpine Hawk", "Snowy Owl", "Cedar Falcon", "Raven Indigo"}),
            Map.entry("iguanodon", new String[]{"Wealden Moss", "Chestnut Herd", "Chalk Sandstone", "Slate Meadow"}),
            Map.entry("oviraptor", new String[]{"Gobi Peacock", "Desert Ember", "Cassowary Midnight", "Golden Crane"}),
            Map.entry("sarcosuchus", new String[]{"Nile Swamp", "Sahara Mud", "Bayou Obsidian", "Albino Marsh"}),
            Map.entry("megalodon", new String[]{"Great White", "Abyssal Mako", "Tiger Megalodon", "Volcanic Reef"}),
            Map.entry("ichthyosaurus", new String[]{"Pelagic Dolphin", "Coral Teal", "Silver Herring", "Orca Tide"}),
            Map.entry("ammonite", new String[]{"Nautilus Pearl", "Iridescent Opal", "Crimson Coral", "Golden Pyrite"}),
            Map.entry("tapejara", new String[]{"Toucan Blaze", "Macaw Azure", "Emerald Canopy", "Twilight Flamingo"}),
            Map.entry("woolly_mammoth", new String[]{"Tundra Chestnut", "Glacier Grizzly", "Steppe Auburn", "Permafrost Umber"}),
            Map.entry("smilodon", new String[]{"La Brea Tawny", "Snow Leopard", "Pampas Tiger", "Tar Pit Panther"})
    );

    private SpeciesTraits() {
    }

    public static boolean isNonDinoFauna(String speciesId) {
        return speciesId != null && NON_DINO_FAUNA.contains(speciesId);
    }

    public static boolean isPrehistoricFish(String speciesId) {
        return speciesId != null && PREHISTORIC_FISH.contains(speciesId);
    }

    public static boolean isSmallAquatic(String speciesId) {
        return speciesId != null && SMALL_AQUATIC.contains(speciesId);
    }

    public static boolean isNocturnal(String speciesId) {
        return speciesId != null && NOCTURNAL.contains(speciesId);
    }

    public static boolean isBottomDweller(String speciesId) {
        return speciesId != null && BOTTOM_DWELLERS.contains(speciesId);
    }

    /**
     * Returns a defensive 4-element array of default English color-morph names for the given species.
     * Falls back to {@code ["Morph 1", "Morph 2", "Morph 3", "Morph 4"]} when unknown or null.
     */
    public static String[] morphNames(String speciesId) {
        String[] names = speciesId != null ? MORPH_NAMES.get(speciesId) : null;
        return names != null ? names.clone() : FALLBACK_MORPH_NAMES.clone();
    }

    /**
     * Convenience accessor returning a single morph name with variant clamped to {@code [0, MORPH_COUNT - 1]}.
     */
    public static String morphName(String speciesId, int variant) {
        String[] names = speciesId != null ? MORPH_NAMES.get(speciesId) : null;
        int clamped = Math.max(0, Math.min(MORPH_COUNT - 1, variant));
        return names != null ? names[clamped] : FALLBACK_MORPH_NAMES[clamped];
    }
}
