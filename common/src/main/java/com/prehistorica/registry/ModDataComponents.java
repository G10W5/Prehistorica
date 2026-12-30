package com.prehistorica.registry;

import com.mojang.serialization.Codec;
import com.prehistorica.genetic.DnaData;
import com.prehistorica.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.List;
import java.util.function.Supplier;

public final class ModDataComponents {
    public static Supplier<DataComponentType<DnaData>> DNA_DATA;
    public static Supplier<DataComponentType<String>> PLANT_SPECIES;
    public static Supplier<DataComponentType<BlockPos>> WIRE_ANCHOR;
    public static Supplier<DataComponentType<String>> EXHIBIT_SPECIES;
    public static Supplier<DataComponentType<Integer>> EXHIBIT_POSE;
    public static Supplier<DataComponentType<List<String>>> PLAQUE_LINES;

    private ModDataComponents() {
    }

    public static void register(Platform platform) {
        DNA_DATA = platform.register(Registries.DATA_COMPONENT_TYPE, "dna_data", () ->
                DataComponentType.<DnaData>builder()
                        .persistent(DnaData.CODEC)
                        .networkSynchronized(DnaData.STREAM_CODEC)
                        .build()
        );
        PLANT_SPECIES = platform.register(Registries.DATA_COMPONENT_TYPE, "plant_species", () ->
                DataComponentType.<String>builder()
                        .persistent(Codec.STRING)
                        .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                        .build()
        );
        WIRE_ANCHOR = platform.register(Registries.DATA_COMPONENT_TYPE, "wire_anchor", () ->
                DataComponentType.<BlockPos>builder()
                        .persistent(BlockPos.CODEC)
                        .networkSynchronized(BlockPos.STREAM_CODEC)
                        .build()
        );
        EXHIBIT_SPECIES = platform.register(Registries.DATA_COMPONENT_TYPE, "exhibit_species", () ->
                DataComponentType.<String>builder()
                        .persistent(Codec.STRING)
                        .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                        .build()
        );
        EXHIBIT_POSE = platform.register(Registries.DATA_COMPONENT_TYPE, "exhibit_pose", () ->
                DataComponentType.<Integer>builder()
                        .persistent(Codec.INT)
                        .networkSynchronized(ByteBufCodecs.VAR_INT)
                        .build()
        );
        PLAQUE_LINES = platform.register(Registries.DATA_COMPONENT_TYPE, "plaque_lines", () ->
                DataComponentType.<List<String>>builder()
                        .persistent(Codec.STRING.listOf())
                        .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()))
                        .build()
        );
    }
}
