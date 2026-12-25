package com.prehistorica.genetic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;

public record DnaData(String speciesId, int quality, int morphVariant) {
    public static final int MIN_VIABLE_QUALITY = 100;
    public static final int UNASSIGNED_MORPH = -1;
    public static final int MIN_MORPH = 0;
    /** Matches {@code DinoEntity.COLOR_VARIANT_COUNT - 1} (4 natural skins: 0..3). */
    public static final int MAX_MORPH = 3;

    public static final Codec<DnaData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("species").forGetter(DnaData::speciesId),
            Codec.INT.fieldOf("quality").forGetter(DnaData::quality),
            Codec.INT.optionalFieldOf("morph", UNASSIGNED_MORPH).forGetter(DnaData::morphVariant)
    ).apply(instance, DnaData::new));

    public static final StreamCodec<ByteBuf, DnaData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DnaData::speciesId,
            ByteBufCodecs.VAR_INT, DnaData::quality,
            ByteBufCodecs.VAR_INT, DnaData::morphVariant,
            DnaData::new
    );

    public DnaData {
        quality = Math.clamp(quality, 1, 100);
        morphVariant = normalizeMorph(morphVariant);
    }

    /** Backward-compatible 2-arg constructor (unassigned/random color morph). */
    public DnaData(String speciesId, int quality) {
        this(speciesId, quality, UNASSIGNED_MORPH);
    }

    public static int normalizeMorph(int morphVariant) {
        return morphVariant < 0 ? UNASSIGNED_MORPH : Math.clamp(morphVariant, MIN_MORPH, MAX_MORPH);
    }

    public boolean isViable() {
        return quality >= MIN_VIABLE_QUALITY;
    }

    public boolean hasMorph() {
        return morphVariant >= MIN_MORPH;
    }

    public DnaData withMorph(int morphVariant) {
        return new DnaData(this.speciesId, this.quality, morphVariant);
    }

    /**
     * Additive sequence merging: combining two matching DNA vials adds their purities up to 100%.
     * Preserves an explicit morph variant if either vial specifies one (Slot A / {@code first} takes priority if both do).
     */
    public static DnaData splice(DnaData first, DnaData second) {
        return splice(first, second, UNASSIGNED_MORPH);
    }

    /**
     * Additive sequence merging with an optional explicit morph override (for Bio-Splicer morph selection).
     * When {@code explicitMorph >= 0}, the selected morph is applied; otherwise an explicit morph on {@code first}
     * (or else {@code second}) is preserved, defaulting to {@link #UNASSIGNED_MORPH}.
     */
    public static DnaData splice(DnaData first, DnaData second, int explicitMorph) {
        int combined = Math.clamp(first.quality + second.quality, 1, 100);
        int resolvedMorph = explicitMorph >= MIN_MORPH
                ? normalizeMorph(explicitMorph)
                : (first.hasMorph() ? first.morphVariant : second.morphVariant);
        return new DnaData(first.speciesId, combined, resolvedMorph);
    }

    public static int inheritQuality(int parentA, int parentB, RandomSource random) {
        int avg = (parentA + parentB) / 2;
        int delta = random.nextInt(11) - 5; // -5..+5
        return Math.clamp(avg + delta, 1, 100);
    }
}
