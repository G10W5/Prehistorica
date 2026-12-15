<div align="center">

![Creatures & Flora](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/banners/banner_creatures.png)

![Prehistoric Creatures](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/creatures.png)

</div>

# Creatures & Care

Every Prehistorica creature features a custom **GeckoLib 5** 3D model, **4 natural color morphs**, full `idle` / `walk` / `attack` / `sleep` animations, 3 growth stages, circadian sleep cycles, imprinting, breeding, and species-tuned audio.

---

## Species Roster & Stats

### Land Carnivores
| Species | Diet | Temperament | Max HP | Damage | Speed | Hatchling | Juvenile |
|---|---|---|---|---|---|---|---|
| **Tyrannosaurus** | Meat | Territorial | 120 | 16 | 0.30 | 20.0m | 40.0m |
| **Spinosaurus** | Fish | Territorial | 115 | 15 | 0.30 | 20.0m | 38.3m |
| **Carnotaurus** | Meat | Aggressive | 72 | 13 | 0.36 | 16.7m | 31.7m |
| **Allosaurus** | Meat | Aggressive | 68 | 12 | 0.34 | 11.2m | 18.8m |
| **Dimetrodon** | Meat | Aggressive | 44 | 9 | 0.29 | 8.3m | 14.2m |
| **Dilophosaurus** | Meat | Aggressive | 34 | 8 | 0.32 | 10.8m | 21.7m |
| **Velociraptor** | Meat | Aggressive | 24 | 6 | 0.34 | 10.0m | 20.0m |
| **Compsognathus** | Meat | Aggressive | 12 | 3 | 0.38 | 4.2m | 7.1m |

### Land Herbivores & Omnivores
| Species | Diet | Temperament | Max HP | Damage | Speed | Hatchling | Juvenile |
|---|---|---|---|---|---|---|---|
| **Brachiosaurus** | Plants | Docile | 140 | 12 | 0.21 | 23.3m | 43.3m |
| **Ankylosaurus** | Plants | Neutral | 85 | 11 | 0.20 | 13.3m | 26.7m |
| **Therizinosaurus** | Plants | Territorial | 76 | 14 | 0.27 | 12.1m | 20.0m |
| **Triceratops** | Plants | Territorial | 70 | 10 | 0.24 | 15.0m | 30.0m |
| **Stegosaurus** | Plants | Neutral | 55 | 9 | 0.23 | 13.3m | 26.7m |
| **Parasaurolophus** | Plants | Skittish | 46 | 5 | 0.27 | 12.5m | 25.0m |
| **Pachycephalosaurus** | Plants | Territorial | 38 | 9 | 0.32 | 7.9m | 13.8m |
| **Dryosaurus** | Plants | Docile | 18 | 2 | 0.29 | 8.3m | 16.7m |
| **Dodo** | Plants | Docile | 16 | 2 | 0.24 | 4.6m | 7.5m |
| **Gallimimus** | Plants | Skittish | 14 | 2 | 0.28 | 10.0m | 20.0m |

### Flying Pterosaurs
| Species | Diet | Temperament | Max HP | Damage | Speed | Hatchling | Juvenile |
|---|---|---|---|---|---|---|---|
| **Quetzalcoatlus** | Meat | Territorial | 58 | 13 | 0.33 | 10.8m | 18.3m |
| **Pteranodon** | Fish | Skittish | 28 | 6 | 0.30 | 7.5m | 12.5m |

### Marine Reptiles & Ancient Fish
| Species | Diet | Temperament | Max HP | Damage | Speed | Hatchling | Juvenile |
|---|---|---|---|---|---|---|---|
| **Mosasaurus** | Meat | Aggressive | 110 | 17 | 0.36 | 13.3m | 23.3m |
| **Dunkleosteus** | Fish | Aggressive | 78 | 13 | 0.33 | 11.7m | 20.0m |
| **Plesiosaurus** | Fish | Docile | 46 | 6 | 0.32 | 9.2m | 15.0m |
| **Coelacanth** | Plants | Docile | 14 | 2 | 0.28 | 5.0m | 8.3m |
| **Trilobite** | Plants | Docile | 10 | 1 | 0.22 | 4.2m | 6.7m |

---

## Care, Growth & Behavior

<div align="center">

![Field Journal & Sleeping Dinosaurs](https://raw.githubusercontent.com/G10W5/Prehistorica/main/docs/screenshots/journal_sleep.png)

</div>

### Growth Stages
Every creature progresses through **3 stages**: **Hatchling → Juvenile → Adult**, scaling smoothly in size, hitbox, health, and damage.

### Imprinting & Taming
- Feed a **Hatchling** its preferred diet (or **Nutrient Paste**) **3 times** to imprint it.
- Imprinted dinosaurs belong to you, will not attack you, and respond to the **[Ranger Command Whistle](Park-Building-and-Tools#ranger-command-whistle)** (Follow / Stay).

### Breeding
- Feed **two Adult dinosaurs** of the same species and **opposite sexes** (check sex with the **Field Journal**) to enter Love Mode.
- They will lay a **Fertilized Dinosaur Egg** inheriting their combined DNA purity!

### Diets, Hunger & Living Ecosystems
- **Plants (Herbivores):** Wheat, Carrots, Apples, Leaves, Sweet Berries, Melons, Prehistoric Flora, and Nutrient Paste. Wild/enclosure herbivores actively graze on grass, harvest sweet berries, harvest & auto-replant mature crops, and **heal near revived prehistoric flora**.
- **Meat (Carnivores):** Raw/Cooked Beef, Pork, Chicken, Mutton, Rabbit, and Nutrient Paste. **Aggressive** and **Territorial** species actively hunt and aggro onto neighboring non-allied dinosaurs and vanilla wildlife/mobs; every kill triggers a feast (`+45` hunger, `+6 HP`) and celebratory particles.
- **Fish (Piscivores):** Cod, Salmon, Tropical Fish, Kelp (aquatics), and Nutrient Paste.
- **Feeding Trough:** Place a **[Feeding Trough](Park-Building-and-Tools#feeding-trough)** *(2 blocks wide like a bed/double chest, holding `128` Plants + `128` Meat/Fish)* inside any enclosure to keep nearby creatures automatically fed.
- **Smart Electric Fence Avoidance:** Land and flying dinosaurs actively detect wired **Electric Fence Poles** via their AI (`DinoAvoidElectricFenceGoal`), steering back inside enclosures instead of mindlessly charging energized strands.
- **Hunger GameRule:** Hunger decay can be toggled with `/gamerule prehistorica:dino_hunger false`.

### Circadian Sleep Cycles
- Diurnal dinosaurs naturally lie down and sleep at night (emitting floating **`Z`** particles), while nocturnal ambush hunters nap during midday.
- Flying pterosaurs alternate between soaring through the sky and landing/perching to rest.
- Aquatic creatures must stay in water — if stranded on land, they flop helplessly and suffocate.
