package com.prehistorica.genetic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public record DnaData(String speciesId, int quality) {
    public static final int MIN_VIABLE_QUALITY = 100;

    public static final Codec<DnaData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("species").forGetter(DnaData::speciesId),
            Codec.INT.fieldOf("quality").forGetter(DnaData::quality)
    ).apply(instance, DnaData::new));

    public static final StreamCodec<ByteBuf, DnaData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DnaData::speciesId,
            ByteBufCodecs.VAR_INT, DnaData::quality,
            DnaData::new
    );

    public DnaData {
        quality = Math.clamp(quality, 1, 100);
    }

    public boolean isViable() {
        return quality >= MIN_VIABLE_QUALITY;
    }

    /** Additive sequence merging: combining two matching DNA vials adds their purities up to 100%. */
    public static DnaData splice(DnaData first, DnaData second) {
        int combined = Math.clamp(first.quality + second.quality, 1, 100);
        return new DnaData(first.speciesId, combined);
    }

    public static int inheritQuality(int parentA, int parentB, RandomSource random) {
        int avg = (parentA + parentB) / 2;
        int delta = random.nextInt(11) - 5; // -5..+5
        return Math.clamp(avg + delta, 1, 100);
    }
}
