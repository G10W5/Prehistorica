<div align="center">

![Extract & Splice](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/banners/banner_splice.png)

![In-World Biotech Machines](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/machines_world.png)

![Custom Machine UIs](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/machines.png)

</div>

# Biotech Machines

Prehistorica includes **5 workstations**: the weathered oak & slate **Fossil Bench** and four brushed-steel lab consoles (**Genetic Lab**, **Bio-Splicer**, **Incubator**, and **Botanical Cultivator**) with recessed OLED telemetry gauges, hardware status LEDs, empty-slot ghost hints, and hover tooltips.

---

## Machine Fuel Values

| Fuel Item | Burn Duration | Accepted By |
|---|---|---|
| **Biotech Fuel** (`Coal + Nutrient Paste` → 2) | `800 ticks` (40s) | All 5 machines |
| **Coal / Charcoal** | `300 ticks` (15s) | All 5 machines |
| **Nutrient Paste** | `600 ticks` (30s) | Botanical Cultivator only |
| **Bone Meal** | `360 ticks` (18s) | Botanical Cultivator only |

---

## 1. Fossil Bench

Cleans raw **Fossil Bones** into usable paleontology samples. Processes 1 fossil every **`140 ticks` (7s)** into a 3×3 output bay.

**Recipe:** `3 Bone Meal + 5 Planks + 1 Crafting Table`

### Cleaning Drop Table
| Chance | Output |
|---|---|
| **40%** | Random **Species Bone Chip** *(+30% chance of a bonus **Sediment Sample**)* |
| **18%** | **Fossilized Plant Imprint** |
| **16%** | **Sediment Sample** |
| **9%** | Bone |
| **7%** | Flint |
| **6%** | Gravel |
| **4%** | Sand |

---

## 2. Genetic Lab

Extracts DNA into **Empty Vials** or ancient spores into **Petri Dishes**. Processes 1 extraction every **`180 ticks` (9s)** into a 3×3 output bay.

**Recipe:** `5 Iron Ingots + 3 Glass + 1 Redstone Dust`

### Supported Extractions
| Sample Slot | Container Slot | Output | Purity Modifier |
|---|---|---|---|
| **Species Bone Chip** | **Empty Vial** | Species-specific **DNA Vial** | Standard |
| **Amber Chunk** | **Empty Vial** | Random **DNA Vial** | **+4% purity bonus** |
| **Sediment Sample** | **Empty Vial** | Random **DNA Vial** | -2% purity |
| **Plant Fossil** or **Sediment Sample** | **Petri Dish** | Random **Ancient Spore Dish** | — |

### DNA Purity Roll Distribution
Every newly extracted DNA Vial rolls between **4% and 35% purity**:
- **82% typical:** `10% – 25%` (bell-centered around ~17.5%)
- **8% degraded:** `4% – 9%`
- **10% pristine:** `26% – 35%`

---

## 3. Bio-Splicer

Combines matching DNA Vials to increase genome purity, and fertilizes **Host Eggs**. Processes 1 splice every **`160 ticks` (8s)** into a 3×3 output bay.

**Recipe:** `5 Iron Ingots + 1 Glass + 2 Diamonds + 1 Amber Chunk`

### Modes
1. **DNA Merging:** Place **two DNA Vials of the same species** in the input slots to merge their purity additively (capped at **100%**).
2. **Egg Fertilization:** Place a **viable DNA Vial** + a **Host Egg** (`#minecraft:eggs + Nutrient Paste + Bone Meal`) in the input slots to produce a **Fertilized Dinosaur Egg** carrying that species and DNA purity.

---

## 4. Incubator

<div align="center">

![Incubate & Hatch](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/banners/banner_hatch.png)

![3D Cracking Dinosaur Eggs](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/hatch.png)

</div>

Warms a **Fertilized Dinosaur Egg** into an **Incubated Egg**. Features a live OLED mercury thermometer and percentage readout.

**Recipe:** `3 Glass + 4 Iron Ingots + 1 Hay Bale + 1 Redstone Torch`

- **Incubation Time:** Scales with the species' gestation time (typically `15–30s`), and **higher DNA purity accelerates incubation**!
- **Hatching in the World:**
  - Right-click to place the **Incubated Egg** as a 3D entity in the world.
  - Over **10 seconds**, the egg shakes and progresses through 4 cracking stages before hatching into a **Hatchling**!
  - Place the egg inside a **[Prehistoric Straw Nest](Park-Building-and-Tools#prehistoric-straw-nest)** to snap it dead-center and **double hatching speed (5s)**.
  - **Aquatic species** (*Mosasaurus, Plesiosaurus, Dunkleosteus, Coelacanth, Trilobite*) **must be placed directly in water** to hatch.

---

## 5. Botanical Cultivator

Grows **Ancient Spore Dishes** into prehistoric tree saplings and extinct ferns. Processes 1 dish every **`180 ticks` (9s)** into a 3×3 output bay.

**Recipe:** `3 Glass + 4 Iron Ingots + 1 Nutrient Paste + 1 Redstone Dust`

- Accepts **Biotech Fuel** (`800t`), **Nutrient Paste** (`600t`), **Bone Meal** (`360t`), or **Coal/Charcoal** (`300t`).
- See **[Paleobotany & Flora](Paleobotany)** for all 11 revivable species.
