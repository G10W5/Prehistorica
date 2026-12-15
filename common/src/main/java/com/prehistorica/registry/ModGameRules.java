package com.prehistorica.registry;

import com.mojang.serialization.Codec;
import com.prehistorica.platform.Platform;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

import java.util.function.Supplier;

/**
 * Custom Prehistorica GameRules registered natively into {@link Registries#GAME_RULE}:
 * <ul>
 *   <li>{@code prehistorica:natural_dino_spawning} (default {@code false}): lets prehistoric creatures spawn naturally in matching Overworld biomes.</li>
 *   <li>{@code prehistorica:dino_hunger} (default {@code true}): controls whether dinosaurs lose hunger over time and suffer starvation when empty.</li>
 * </ul>
 */
public final class ModGameRules {
    public static Supplier<GameRule<Boolean>> NATURAL_DINO_SPAWNING;
    public static Supplier<GameRule<Boolean>> DINO_HUNGER;

    private ModGameRules() {
    }

    public static void register(Platform platform) {
        NATURAL_DINO_SPAWNING = registerBoolean(platform, "natural_dino_spawning", GameRuleCategory.SPAWNING, false);
        DINO_HUNGER = registerBoolean(platform, "dino_hunger", GameRuleCategory.MOBS, true);
    }

    private static Supplier<GameRule<Boolean>> registerBoolean(
            Platform platform,
            String path,
            GameRuleCategory category,
            boolean defaultValue
    ) {
        return platform.register(Registries.GAME_RULE, path, () -> new GameRule<>(
                category,
                GameRuleType.BOOL,
                BooleanArgument.INSTANCE,
                GameRuleTypeVisitor::visitBoolean,
                Codec.BOOL,
                value -> value ? 1 : 0,
                defaultValue,
                FeatureFlagSet.of()
        ));
    }

    public static boolean isNaturalSpawningEnabled(ServerLevel level) {
        if (NATURAL_DINO_SPAWNING == null) {
            return false;
        }
        return Boolean.TRUE.equals(level.getGameRules().get(NATURAL_DINO_SPAWNING.get()));
    }

    public static boolean isDinoHungerEnabled(ServerLevel level) {
        if (DINO_HUNGER == null) {
            return true;
        }
        return Boolean.TRUE.equals(level.getGameRules().get(DINO_HUNGER.get()));
    }
}
