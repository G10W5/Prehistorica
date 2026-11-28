package com.prehistorica.registry;

import com.prehistorica.genetic.DnaData;
import com.prehistorica.platform.Platform;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;

import java.util.function.Supplier;

public final class ModDataComponents {
    public static Supplier<DataComponentType<DnaData>> DNA_DATA;

    private ModDataComponents() {
    }

    public static void register(Platform platform) {
        DNA_DATA = platform.register(Registries.DATA_COMPONENT_TYPE, "dna_data", () ->
                DataComponentType.<DnaData>builder()
                        .persistent(DnaData.CODEC)
                        .networkSynchronized(DnaData.STREAM_CODEC)
                        .build()
        );
    }
}
