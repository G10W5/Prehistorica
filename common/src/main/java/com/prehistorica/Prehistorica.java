package com.prehistorica;

import com.prehistorica.platform.Platform;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModBlocks;
import com.prehistorica.registry.ModCreativeTabs;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.registry.ModMenus;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.resources.Identifier;

public final class Prehistorica {
    public static final String MOD_ID = "prehistorica";
    public static final String MOD_NAME = "Prehistorica";

    private static Platform platform;

    private Prehistorica() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Platform platform() {
        return platform;
    }

    public static void init(Platform loaderPlatform) {
        platform = loaderPlatform;
        SpeciesRegistry.load();
        platform.log(SpeciesRegistry.count() + " species definitions loaded");
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            platform.log("  species: " + species.id() + " (" + species.displayName() + ", " + species.diet() + ", " + species.temperament() + ")");
        }

        ModDataComponents.register(platform);
        ModBlocks.register(platform);
        ModEntities.register(platform);
        ModItems.register(platform);
        ModBlockEntities.register(platform);
        ModMenus.register(platform);
        ModCreativeTabs.register(platform);
    }
}
