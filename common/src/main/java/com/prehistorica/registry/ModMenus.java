package com.prehistorica.registry;

import com.prehistorica.machine.BioSplicerMenu;
import com.prehistorica.machine.BotanicalCultivatorMenu;
import com.prehistorica.machine.FossilBenchMenu;
import com.prehistorica.machine.GeneticLabMenu;
import com.prehistorica.machine.IncubatorMenu;
import com.prehistorica.park.CoalGeneratorMenu;
import com.prehistorica.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

public final class ModMenus {
    public static Supplier<MenuType<FossilBenchMenu>> FOSSIL_BENCH;
    public static Supplier<MenuType<GeneticLabMenu>> GENETIC_LAB;
    public static Supplier<MenuType<BioSplicerMenu>> BIO_SPLICER;
    public static Supplier<MenuType<IncubatorMenu>> INCUBATOR;
    public static Supplier<MenuType<BotanicalCultivatorMenu>> BOTANICAL_CULTIVATOR;
    public static Supplier<MenuType<CoalGeneratorMenu>> COAL_GENERATOR;

    private ModMenus() {
    }

    public static void register(Platform platform) {
        FOSSIL_BENCH = platform.register(Registries.MENU, "fossil_bench",
                () -> platform.createMenuType(FossilBenchMenu::new));
        GENETIC_LAB = platform.register(Registries.MENU, "genetic_lab",
                () -> platform.createMenuType(GeneticLabMenu::new));
        BIO_SPLICER = platform.register(Registries.MENU, "bio_splicer",
                () -> platform.createMenuType(BioSplicerMenu::new));
        INCUBATOR = platform.register(Registries.MENU, "incubator",
                () -> platform.createMenuType(IncubatorMenu::new));
        BOTANICAL_CULTIVATOR = platform.register(Registries.MENU, "botanical_cultivator",
                () -> platform.createMenuType(BotanicalCultivatorMenu::new));
        COAL_GENERATOR = platform.register(Registries.MENU, "coal_generator",
                () -> platform.createMenuType(CoalGeneratorMenu::new));
    }
}
