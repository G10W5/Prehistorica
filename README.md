<div align="center">

<img src="common/src/main/resources/assets/prehistorica/icon.png" alt="Prehistorica Icon" width="180" />

# Prehistorica

**Excavate fossils, revive 25 prehistoric creatures & 6 ancient plants, and build your own Jurassic park in Minecraft 26.x.**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.1.2--26.3-52a535?style=for-the-badge)](https://github.com/G10W5/Prehistorica/releases)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-e09f3e?style=for-the-badge)](https://github.com/G10W5/Prehistorica/releases)
[![GeckoLib](https://img.shields.io/badge/Requires-GeckoLib%205.5.3%2B-3a86ff?style=for-the-badge)](https://modrinth.com/mod/geckolib)
[![Latest Release](https://img.shields.io/badge/Release-v1.0.0-d97706?style=for-the-badge)](https://github.com/G10W5/Prehistorica/releases/tag/v1.0.0)

[Download Latest Universal JAR (Fabric + NeoForge)](https://github.com/G10W5/Prehistorica/raw/main/releases/prehistorica-1.0.0-fabric-neoforge.jar) · [Wiki](https://github.com/G10W5/Prehistorica/wiki) · [All Releases](https://github.com/G10W5/Prehistorica/releases) · [Modrinth Description](MODRINTH.md) · [Design Doc](DESIGN.md)

</div>

---

## Overview

**Prehistorica** is a multi-loader paleontology, genetics, paleobotany, and park-building mod for **Minecraft 26.1.2 – 26.3** built from a single shared codebase for **Fabric** and **NeoForge** (merged into one universal `.jar` via Forgix).

Mine seamless fossil deposits and rare amber underground, extract DNA in modern brushed-steel biotech lab consoles, splice genomes to 100% purity, hatch 3D cracking eggs in your world, raise hatchlings into adults, cultivate extinct flora, and secure your enclosures with electrified fences, viewing galleries, and tranquilizer darts.

---

## Core Features

### Revivable Prehistoric Species (100 Natural Color Morphs)
Every creature features a custom **GeckoLib 5** 3D model, **4 natural color morphs**, full `idle` / `walk` / `attack` / `sleep` animations, 3 growth stages (**Hatchling → Juvenile → Adult**), imprinting, breeding, circadian sleep cycles (with floating `Z` particles), hunger & foraging/predation AI, and species-tuned audio.

| Category | Species |
|---|---|
| **Land Carnivores** | Tyrannosaurus, Spinosaurus, Allosaurus, Carnotaurus, Velociraptor, Dilophosaurus, Compsognathus, Dimetrodon |
| **Land Herbivores & Omnivores** | Triceratops, Brachiosaurus, Stegosaurus, Ankylosaurus, Parasaurolophus, Therizinosaurus, Pachycephalosaurus, Gallimimus, Dryosaurus, Dodo |
| **Pterosaurs (Soar, Land & Perch)** | Pteranodon, Quetzalcoatlus |
| **Marine Reptiles & Ancient Fish** | Mosasaurus, Plesiosaurus, Dunkleosteus, Coelacanth, Trilobite |

- **Living Ecosystems**: Herbivores graze on grass, harvest sweet berry bushes, and harvest/auto-replant mature crops. Hungry carnivores hunt smaller species & wildlife. Flying pterosaurs alternate between soaring and perching/sleeping on land. Aquatic species breathe underwater, suffocate out of water, and flop helplessly on shore.
- **Imprinting & Breeding**: Feed hatchlings 3 times to imprint them as your loyal companions. Feed two opposite-sex adults to lay a **Fertilized Dinosaur Egg** with inherited DNA purity.

### Paleobotany — 6 Extinct Plants & Trees
Revive prehistoric flora from **Fossilized Plant Imprints** and **Sediment Samples** using **Petri Dishes** and the **Botanical Cultivator**:
- **Prehistoric Trees** (full log, plank, leaf & sapling sets): **Ginkgo**, **Araucaria**, **Cycad**
- **Prehistoric Foliage**: **Giant Tree Fern**, **Prehistoric Horsetail** (grows along water edges like Sugar Cane), **Ancient Clubmoss**
- Herbivores near prehistoric flora peacefully graze and heal!

### 5 Custom Biotech Machines & Paleontology Workbench
Each station has its own tailored GUI matching its 3D workstation — a weathered oak & slate **Fossil Bench** plus four modern brushed-steel lab consoles with dark OLED telemetry panels, live status LEDs, empty-slot ghost hints, and hover tooltips:
1. **Fossil Bench** — Cleans raw **Fossil Bones** into species-specific Bone Chips, Sediment Samples, and Plant Imprints.
2. **Genetic Lab** — Extracts Dinosaur DNA into **Empty Vials** (or Ancient Spores into **Petri Dishes**). Fresh vials average 10–25% purity (rare 4% min / 35% max); rare **Amber Chunks** grant a purity bonus.
3. **Bio-Splicer** — Merges matching DNA Vials additively up to **100% purity**, then splices a 100% Pure DNA Vial with a **Host Egg** (crafted from White, Brown, or Blue Chicken Eggs) to create a **Fertilized Dinosaur Egg**.
4. **Incubator** — Warms Fertilized Eggs into **Incubated Eggs**. Place the 3D egg in-world to watch it shake, crack, and hatch over 10 seconds — or 5 seconds in a **Prehistoric Straw Nest**! Aquatic eggs must be placed directly in water.
5. **Botanical Cultivator** — Grows **Ancient Spore Dishes** into prehistoric saplings and ferns using organic fuel.

### Park Builder Kit & Illustrated Field Journal
- **Tranquilizer Arrow** — Fires from any Bow or Crossbow to safely sedate escaped dinosaurs for 60 seconds (1–4 darts by size), clearing aggro without heavy damage.
- **Veterinary Kit** — Heals injured dinosaurs and instantly revives sedated creatures.
- **Electric Park Fence** — Tall 1.5-block containment wall that conducts Redstone 15 blocks horizontally & vertically, glowing with amber-cyan coils that shock and knock back both dinosaurs and players.
- **Reinforced Viewing Glass** — Blast-proof steel-framed observation glass.
- **Amber Enclosure Lamp** — Industrial steel floodlight with a glowing amber core (Light Level 15).
- **Prehistoric Straw Nest** — Snaps Incubated Eggs dead-center and doubles hatching speed.
- **Park Warning Sign** — Rotatable Jurassic claw hazard plaque.
- **Ranger Command Whistle** — Call all owned dinosaurs within 32 blocks to Follow (Right-click) or Stay (Shift+Right-click).
- **Feeding Trough** — Automatically feeds nearby herbivores and carnivores.
- **Field Journal** — Delivered on first join! Features a smooth book-opening animation, searchable categories, recipes, live dinosaur inspection (Right-click any dinosaur), item recipe lookup, and Right-click back navigation.

---

## Custom GameRules (`/gamerule`)

| GameRule | Default | Description |
|---|---|---|
| `prehistorica:natural_dino_spawning` | `false` | Enables sparse, biome-appropriate natural Overworld spawning for dinosaurs, pterosaurs, and ancient aquatic life. |
| `prehistorica:dino_hunger` | `true` | Controls whether dinosaurs gradually lose hunger and take slow starvation damage (`1 HP` every `30s`) when completely empty. |

---

## Requirements

- **Minecraft**: `26.1.2` – `26.3`
- **Loader**: **Fabric** (with Fabric API) **or** **NeoForge**
- **Required Dependency**: **GeckoLib `5.5.3+`**
- **Java**: Java 25

---

## Building From Source

```bash
git clone https://github.com/G10W5/Prehistorica.git
cd Prehistorica
./gradlew build mergeJars
```

The merged universal Fabric + NeoForge `.jar` is output to:
```
build/forgix/prehistorica-<version>-fabric-neoforge.jar
```

### Project Layout

| Path | Contents |
|---|---|
| `common/` | Shared gameplay code, entities, machines, flora, park blocks, UIs, models, textures, sounds & data |
| `fabric/` | Fabric entrypoint, client registration & Fabric Loom build |
| `neoforge/` | NeoForge entrypoint, client registration & ModDevGradle build |
| `releases/` | Ready-to-play Forgix universal `.jar` releases |
| `DESIGN.md` | Original architecture & progression design specification |

---

## License

All Rights Reserved — Prehistorica Team.
