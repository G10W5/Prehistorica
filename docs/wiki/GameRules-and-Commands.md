# GameRules & Commands

## Custom GameRules

Prehistorica registers two server-wide GameRules accessible via `/gamerule`:

| GameRule | Default | Description |
|---|---|---|
| `prehistorica:natural_dino_spawning` | `false` | When `true`, enables sparse biome-appropriate natural Overworld spawning for dinosaurs, pterosaurs, and ancient aquatic life. |
| `prehistorica:dino_hunger` | `true` | Controls whether dinosaurs gradually lose hunger over time and take slow starvation damage (`1 HP` every `30s`) when completely empty. |

### Examples
```mcfunction
/gamerule prehistorica:natural_dino_spawning true
/gamerule prehistorica:dino_hunger false
```

---

## Useful Admin & Creative Commands

### Place the Built-In Mini Park Showcase
Prehistorica bundles a ready-to-import `25×11×25` dinosaur enclosure template (`prehistorica:mini_park`) with Electric Park Fences, Reinforced Viewing Glass, Amber Lamps, a pond, and prehistoric flora:
```mcfunction
/place template prehistorica:mini_park ~ ~ ~
```

### Summon Specific Creatures
All 25 species are registered under `prehistorica:<species_id>`:
```mcfunction
/summon prehistorica:tyrannosaurus ~ ~ ~
/summon prehistorica:triceratops ~ ~ ~
/summon prehistorica:mosasaurus ~ ~ ~
/summon prehistorica:pteranodon ~ ~ ~
```

### Give Key Items
```mcfunction
/give @s prehistorica:field_journal
/give @s prehistorica:tranq_arrow 16
/give @s prehistorica:vet_kit 4
/give @s prehistorica:dino_whistle
```

---

## Frequently Asked Questions

**Q: Why aren't dinosaurs spawning naturally in my world?**  
By default, Prehistorica is a fossil-revival mod (`prehistorica:natural_dino_spawning` defaults to `false`). Run `/gamerule prehistorica:natural_dino_spawning true` if you want wild prehistoric spawns too!

**Q: Why won't my Mosasaurus / Plesiosaurus egg hatch?**  
Aquatic species eggs must be placed **directly in water** to hatch. Land and flying species hatch on solid ground or inside a **Prehistoric Straw Nest** (2x speed).

**Q: How do I power my Electric Fence Poles?**  
Craft **Electric Fence Poles** + an **Electric Wire Spool**, connect poles together (up to 14 blocks diagonally/sloped), then wire them through a wall-mounted **Power Breaker Box** (and optional **Wooden/Metal Power Relay Poles**) into a **Solar Generator** and/or **Coal Generator** — or apply a direct Redstone signal! **Shift + Right-click** any node with a Wire Spool (or Shears) to remove connections.

**Q: Does this work on both Fabric and NeoForge?**  
Yes! The universal `prehistorica-1.1.0-fabric-neoforge.jar` runs on both Fabric (with Fabric API + GeckoLib `5.6-alpha-1+`) and NeoForge (with GeckoLib `5.6-alpha-1+`) on **Minecraft `26.4`**, and `prehistorica-1.1.0-mc26.1.2-26.3-fabric-neoforge.jar` supports **Minecraft `26.1.2 – 26.3`** with GeckoLib `5.5.3+`.
