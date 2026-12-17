<div align="center">

<img src="common/src/main/resources/assets/prehistorica/icon.png" alt="Prehistorica Icon" width="180" />

# Prehistorica

**Excavate fossils, revive 25 prehistoric creatures & 11 ancient plants, and build your own Jurassic park in Minecraft 26.x.**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.4%20%7C%2026.1.2--26.3-52a535?style=for-the-badge)](https://github.com/G10W5/Prehistorica/releases)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-e09f3e?style=for-the-badge)](https://github.com/G10W5/Prehistorica/releases)
[![GeckoLib](https://img.shields.io/badge/Requires-GeckoLib%205.5.3%2B%20%2F%205.6%2B-3a86ff?style=for-the-badge)](https://modrinth.com/mod/geckolib)
[![Latest Release](https://img.shields.io/badge/Release-v1.1.0-d97706?style=for-the-badge)](https://github.com/G10W5/Prehistorica/releases/tag/v1.1.0)

[Download MC 26.4-26.4.1 JAR](https://github.com/G10W5/Prehistorica/raw/main/releases/prehistorica-1.1.0-fabric-neoforge.jar) · [Download MC 26.1.2–26.3 JAR](https://github.com/G10W5/Prehistorica/raw/main/releases/prehistorica-1.1.0-mc26.1.2-26.3-fabric-neoforge.jar) · [Wiki](https://github.com/G10W5/Prehistorica/wiki) · [All Releases](https://github.com/G10W5/Prehistorica/releases) · [Modrinth Description](MODRINTH.md) · [Design Doc](DESIGN.md)

</div>

---

## Overview

**Prehistorica** is a multi-loader paleontology, genetics, paleobotany, and park-building mod for **Minecraft 26.4** (with a companion `v1.1.0` build for **26.1.2 – 26.3**) built from a single shared codebase for **Fabric** and **NeoForge** (merged into one universal `.jar` via Forgix).

Mine seamless fossil deposits and rare amber underground, extract DNA in modern brushed-steel biotech lab consoles, splice genomes to 100% purity, hatch 3D cracking eggs in your world, raise hatchlings into adults, cultivate extinct flora, and build multi-height wired electric enclosures powered by hybrid solar and coal generators.

---

## Core Features

### Revivable Prehistoric Species (100 Natural Color Morphs)
Every creature features a custom **GeckoLib 5** 3D model, **4 natural color morphs**, full `idle` / `walk` / `attack` / `sleep` animations, 3 growth stages (**Hatchling → Juvenile → Adult**), imprinting, breeding, circadian sleep cycles (with floating `Z` particles), hunger & foraging/predation AI, and species-tuned audio.

| Category | Species |
|---|---|
| **Land Carnivores** | Tyrannosaurus, Spinosaurus, Allosaurus, Carnotaurus, Velociraptor, Dilophosaurus, Compsognathus, Dimetrodon |
| **Land Herbivores & Omnivores** | Triceratops, Brachiosaurus, Stegosaurus, Ankylosaurus, Parasaurolophus, Therizinosaurus *(feathered `v1.1.0` rework)*, Pachycephalosaurus, Gallimimus, Dryosaurus, Dodo |
| **Pterosaurs (Soar, Land & Perch)** | Pteranodon, Quetzalcoatlus |
| **Marine Reptiles & Ancient Fish** | Mosasaurus, Plesiosaurus, Dunkleosteus, Coelacanth, Trilobite |

- **Living Ecosystems**: Herbivores graze on grass, harvest sweet berry bushes, and harvest/auto-replant mature crops. Aggressive and territorial dinosaurs actively engage neighboring mobs & wildlife and feast upon every kill (`+45` hunger, `+6 HP`). Flying pterosaurs alternate between soaring and perching/sleeping on land. Aquatic species breathe underwater, suffocate out of water, and flop helplessly on shore.
- **Imprinting & Breeding**: Feed hatchlings 3 times to imprint them as your loyal companions. Feed two opposite-sex adults to lay a **Fertilized Dinosaur Egg** with inherited DNA purity.

### Paleobotany — 11 Extinct Plants & Trees
Revive prehistoric flora from **Fossilized Plant Imprints** and **Sediment Samples** using **Petri Dishes** and the **Botanical Cultivator**:
- **Prehistoric Trees** (full log, plank, leaf & sapling sets): **Ginkgo**, **Araucaria**, **Cycad**
- **Prehistoric Plants & Groundcover**: **Giant Tree Fern**, **Tall Tree Fern** (2-block *Dicksonia*), **Prehistoric Horsetail** (grows along water edges), **Ancient Clubmoss**, **Williamsonia** (cycadeoid), **Archaefructus** (floating water plant), **Zamites Bush**, **Cooksonia Carpet**
- Herbivores near prehistoric flora peacefully graze and heal!

### 5 Custom Biotech Machines & Paleontology Workbench
Each station has its own tailored GUI matching its 3D workstation — a weathered oak & slate **Fossil Bench** plus four modern brushed-steel lab consoles with dark OLED telemetry panels, live status LEDs, empty-slot ghost hints, and hover tooltips:
1. **Fossil Bench** — Cleans raw **Fossil Bones** into species-specific Bone Chips, Sediment Samples, and Plant Imprints.
2. **Genetic Lab** — Extracts Dinosaur DNA into **Empty Vials** (or Ancient Spores into **Petri Dishes**). Fresh vials average 10–25% purity (rare 4% min / 35% max); rare **Amber Chunks** grant a purity bonus.
3. **Bio-Splicer** — Merges matching DNA Vials additively up to **100% purity**, then splices a 100% Pure DNA Vial with a **Host Egg** (crafted from White, Brown, or Blue Chicken Eggs) to create a **Fertilized Dinosaur Egg**.
4. **Incubator** — Warms Fertilized Eggs into **Incubated Eggs**. Place the 3D egg in-world to watch it shake, crack, and hatch over 10 seconds — or 5 seconds in a **Prehistoric Straw Nest**! Aquatic eggs must be placed directly in water.
5. **Botanical Cultivator** — Grows **Ancient Spore Dishes** into prehistoric saplings and ferns using organic fuel.

### Overhauled Park Builder Kit, Power Grid & Field Journal
- **Electric Fence Poles, Gate Fillers & Wire Spools** — Fence Poles place **3 blocks tall** at once and extend up to **6 blocks** high by stacking. Connect poles (diagonals & slopes up to 14 blocks!) at a flat **1 durability use per span**: shows a single translucent preview cable while held (clearing automatically when switching items), blocks wiring/building through live spans, lets you **Shift + Right-click any node with the Wire Spool** to remove its connections cleanly, pulses energized fence strands cyan while keeping generator feeder cables matte dark steel, and pairs with **Park Gate Fillers** for zero-gap transitions into gates. Smart dinosaurs actively avoid wired containment spans. *(Legacy `electric_fence` remains registered for old worlds, hidden & uncraftable.)*
- **Wooden & Metal Power Relay Poles + Hybrid Solar/Coal Generators + Wall Breaker Box** — Run long-distance overhead feeder lines from a central **Solar** + **Coal Generator** station (complete with a **brushed-steel OLED Coal Generator UI** and Hopper support) across your whole park! **Coal Generators** enter zero-fuel **Standby** automatically whenever Solar power covers the grid or the slim `4.5px` wall-mounted **Power Breaker Box** is switched OFF.
- **Park Security Gate** — Zero-z-fighting `3-tall` armored gate that auto-pairs into **2-wide × 3-tall double gates** with synchronized click and Redstone toggling.
- **Tranquilizer Arrow & Veterinary Kit** — Reworked symmetric dart texture; fires from any Bow or Crossbow to safely sedate escaped dinosaurs for 60 seconds (1–4 darts by size), or heal and immediately wake them with a Vet Kit.
- **Reinforced Viewing Glass & Triple-Mount Amber Lamps** — Blast-proof observation glass plus industrial floodlights (Light Level 15) that mount on the ground, atop Fence/Power Poles, or bolted onto vertical walls.
- **2-Block Wide Feeding Trough** — Places 2 blocks wide like a bed/double chest, storing up to `128` Plants and `128` Meat/Fish to feed nearby dinosaurs automatically.
- **Prehistoric Straw Nest, Park Warning Sign & Reworked Ranger Command Whistle**.
- **Field Journal** — Delivered on first join! Features a smooth book-opening animation, searchable categories, recipes, live dinosaur inspection (Right-click any dinosaur), item recipe lookup, and Right-click back navigation.

---

## Custom GameRules (`/gamerule`)

| GameRule | Default | Description |
|---|---|---|
| `prehistorica:natural_dino_spawning` | `false` | Enables sparse, biome-appropriate natural Overworld spawning for dinosaurs, pterosaurs, and ancient aquatic life. |
| `prehistorica:dino_hunger` | `true` | Controls whether dinosaurs gradually lose hunger and take slow starvation damage (`1 HP` every `30s`) when completely empty. |

---

## Requirements

- **Minecraft**: `26.4` *(or `26.1.2` – `26.3` via the companion release JAR)*
- **Loader**: **Fabric** (with Fabric API) **or** **NeoForge**
- **Required Dependency**: **GeckoLib `5.6-alpha-1+`** (MC `26.4`) or **`5.5.3+`** (MC `26.1.2–26.3`)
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

---

## License

All Rights Reserved — Prehistorica Team.
