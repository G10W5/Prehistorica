package com.prehistorica.museum;

import com.prehistorica.item.DnaVialItem;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.genetic.DnaData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Shared helper extracting a valid registered species ID from held items
 * (Bone Chips, DNA Vials, Fertilized/Incubated Eggs, Spawn Eggs, or Exhibit BlockItems).
 */
public final class MuseumSpeciesHelper {
    private MuseumSpeciesHelper() {
    }

    @Nullable
    public static String extractSpecies(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        String chip = ModItems.speciesForBoneChip(stack.getItem());
        if (chip != null && SpeciesRegistry.byId(chip) != null) {
            return chip;
        }
        if (stack.is(ModItems.DNA_VIAL.get())) {
            DnaData d = DnaVialItem.getDna(stack);
            if (d != null && SpeciesRegistry.byId(d.speciesId()) != null) {
                return d.speciesId();
            }
        }
        if (stack.is(ModItems.FERTILIZED_EGG.get())) {
            DnaData d = FertilizedEggItem.getDna(stack);
            if (d != null && SpeciesRegistry.byId(d.speciesId()) != null) {
                return d.speciesId();
            }
        }
        if (stack.is(ModItems.INCUBATED_EGG.get())) {
            DnaData d = IncubatedEggItem.getDna(stack);
            if (d != null && SpeciesRegistry.byId(d.speciesId()) != null) {
                return d.speciesId();
            }
        }
        if (stack.getItem() instanceof com.prehistorica.item.DinoSpawnEggItem spawnEgg) {
            String sid = spawnEgg.speciesId();
            if (sid != null && SpeciesRegistry.byId(sid) != null) {
                return sid;
            }
        }
        String exhibit = stack.get(ModDataComponents.EXHIBIT_SPECIES.get());
        if (exhibit != null && !exhibit.isBlank() && SpeciesRegistry.byId(exhibit) != null) {
            return exhibit;
        }
        return null;
    }

    public static String nextSpecies(String current) {
        var all = SpeciesRegistry.all();
        if (all.isEmpty()) {
            return "";
        }
        int idx = -1;
        int i = 0;
        for (var sp : all) {
            if (sp.id().equals(current)) {
                idx = i;
                break;
            }
            i++;
        }
        int next = (idx + 1) % all.size();
        i = 0;
        for (var sp : all) {
            if (i == next) {
                return sp.id();
            }
            i++;
        }
        return "";
    }
}
