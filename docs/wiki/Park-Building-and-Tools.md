<div align="center">

![Build Your Park](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/banners/banner_park.png)

![Prehistorica Dinosaur Park](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/park.png)

![Park Tools, Eggs & Tranquilizer Arrow](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/park_tools.png)

</div>

# Park Building & Ranger Tools

Build secure Jurassic-style enclosures, manage breakouts safely without lethal force, and automate creature care.

---

## Tranquilizer Arrows & Sedation System

**Recipe:** `3 Arrows + 1 Nutrient Paste + 1 Spider Eye` → **4 Tranquilizer Arrows**

- Compatible with any vanilla **Bow** or **Crossbow** (`#minecraft:arrows`).
- Deals minimal damage (`0.5`) while injecting sedative into dinosaurs (and applies Slowness III + Weakness II to other mobs).
- Displays live sedation progress (`Sedation: 50%`, etc.) on your action bar!

### Darts Required to Sedate
| Target Size / Stage | Darts Needed |
|---|---|
| **Any Hatchling** | **1 dart** |
| **Small** (`≤ 24 Max HP`, e.g. Velociraptor, Compsognathus, Dodo) | **2 darts** |
| **Medium** (`25 – 45 Max HP`, e.g. Dilophosaurus, Dimetrodon, Pachycephalosaurus) | **3 darts** |
| **Large / Apex** (`> 45 Max HP`, e.g. Tyrannosaurus, Spinosaurus, Triceratops, Brachiosaurus) | **4 darts** |

### Sedation Effects
- Once sedation reaches `100%`, the dinosaur falls asleep for **60 seconds**, immediately **clears all aggro**, stops moving (flying pterosaurs safely land), and emits cyan `GLOW` + `Z` particles.
- Firing another Tranquilizer Arrow at an already-sedated dinosaur **refreshes the 60-second timer** without waking it.
- Right-click with the **Field Journal** to view `(Sedated Xs)` live, or right-click with a **Veterinary Kit** to **heal and immediately wake it up**.

---

## Overhauled Park Containment & Power Grid (`v1.1.0`)

Prehistorica `v1.1.0` replaces fixed block fences with a modular **Pole + Cable + Hybrid Generator** perimeter system designed for sweeping diagonal enclosures and automated day/night efficiency! *(Legacy `Electric Park Fence` blocks stay safely registered for old worlds, but are hidden & uncraftable.)*

### Electric Fence Pole
- **Recipe:** `5 Iron Ingots + 1 Yellow Dye + 1 Redstone Dust` → **4 Electric Fence Poles**
- Automatically places **3 blocks tall** at once (`BASE`, `MIDDLE`, `TOP`) with ceramic insulators matching each strand level.
- Right-click any pole with another **Electric Fence Pole** to extend it taller up to **6 blocks high**!
- Can also receive a direct Redstone signal (from levers or Redstone blocks), or draw power through the wired grid.
- **Smart Dinosaur Avoidance:** Both land and flying dinosaurs detect nearby energized and physical fence spans via `DinoAvoidElectricFenceGoal` and steer cleanly back inside their exhibits.

### Electric Wire Spool (`16 Uses`)
- **Recipe:** `4 Copper Ingots + 4 Redstone Dust + 1 Iron Ingot` → **1 Electric Wire Spool**
- Right-click any **Pole, Solar Generator, Coal Generator, or Power Breaker Box** to anchor a live **translucent preview wire**, then right-click a second node within **14 blocks** *(supports diagonals & terrain slopes!)* to connect.
- Automatically spans the matching multi-strand barrier between poles (**5 strands** for 3-tall poles, **7** for 4-tall, **9** for 5-tall, **11** for 6-tall) — consuming a **flat 1 durability use per node-to-node connection** regardless of pole height!
- **Shift + Right-click in air** clears an active anchor; **Shears** on any pole/node cleanly disconnect all wires.

### Hybrid Solar & Coal Generators + Power Breaker Box
Wire generators into a **Power Breaker Box**, then wire the Breaker out to your **Electric Fence Poles**:
- **Solar Generator** (`3 Glass + 2 Lapis + 1 Amber Chunk + 2 Iron Ingots + 1 Redstone` → **1**): Harvests clean grid power during clear daylight.
- **Coal Generator** (`5 Iron Ingots + 1 Furnace + 2 Copper Ingots + 1 Redstone` → **1**): Hopper-compatible backup fuel generator burning **Coal**, **Charcoal**, or **Biotech Fuel**.
- **Automatic Day/Night Energy Switching:** Whenever daylight **Solar** power (or Redstone) covers a connected grid — OR when the **Power Breaker Box** is switched **OFF** — any connected **Coal Generator** automatically enters zero-fuel **STANDBY** mode (`0` fuel burned!) and seamlessly fires back up at nightfall or during thunderstorms!
- **Power Breaker Box** (`2 Copper Ingots + 1 Lever + 5 Iron Ingots + 1 Redstone` → **1**): Main distribution switch. Right-click to toggle grid power ON/OFF for safe maintenance; **Shift + Right-click** (empty hand) to inspect live Solar/Coal status and pole count.

### Park Security Gate (`3 Blocks Tall`)
- **Recipe:** `4 Iron Bars + 1 Yellow Dye + 4 Iron Ingots` → **2 Park Security Gates**
- Automatically places **3 blocks tall** with heavy steel grille bars and hazard trim, flush-aligned with Electric Fence Poles.
- Place two gates side-by-side to **auto-pair into a 2-wide × 3-tall double gate**! Right-clicking or powering with Redstone opens/closes all segments of both leaves together.

### Reinforced Viewing Glass
- **Recipe:** `4 Iron Ingots + 4 Glass + 1 Amber Chunk` → **8 Reinforced Viewing Glass**
- Blast-proof, steel-framed observation glass for safe close-up viewing galleries.

### Amber Enclosure Lamp (Standalone or Pole-Top)
- **Recipe:** `2 Iron Ingots + 2 Amber Chunks + 1 Torch` → **2 Amber Enclosure Lamps**
- Industrial steel floodlight with a glowing amber core (**Light Level 15**). Right-click directly onto an **Electric Fence Pole** to snap it into a seamless **pole-top floodlight**!

### Prehistoric Straw Nest
- **Recipe:** `4 Wheat + 1 Hay Bale + 3 Sticks` → **2 Straw Nests**
- Snaps placed **Incubated Eggs** dead-center and **doubles hatching speed** (10s → 5s).

### Park Warning Sign
- **Recipe:** `5 Iron Ingots + 1 Yellow Dye + 1 Fossil Bones` → **2 Park Warning Signs**
- Rotatable yellow-and-black Jurassic hazard sign for enclosure perimeters.

### 2-Block Wide Feeding Trough
- **Recipe:** `5 Planks + 1 Hay Bale + 2 Iron Ingots + 1 Wooden Slab` → **1 Feeding Trough**
- Automatically expands into a **2-block-wide trough** when placed horizontally (just like a bed/double chest), storing up to **128 Plants** and **128 Meat/Fish** *(legacy 1-wide troughs remain supported too!)* while automatically feeding nearby dinosaurs.

---

## Ranger & Care Tools

### Ranger Command Whistle
- **Recipe:** `3 Gold Ingots + 1 Amber Chunk + 1 Bone`
- **Right-click:** Commands all your owned dinosaurs within **32 blocks** to **Follow**.
- **Shift + Right-click:** Commands all your owned dinosaurs within **32 blocks** to **Stay**.

### Veterinary Kit
- **Recipe:** `4 Paper + 1 Golden Apple` → **2 Vet Kits**
- **Right-click** any dinosaur to restore health — and instantly **revive** a sedated dinosaur!

### Field Journal
- **Recipe:** `1 Book + 1 Fossil Bones` (also given automatically on first join)
- Full in-game guide + live dinosaur scanner on Right-click.
