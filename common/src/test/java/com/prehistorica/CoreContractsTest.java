package com.prehistorica;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.prehistorica.advancement.PrehistoricaAdvancements;
import com.prehistorica.genetic.DnaData;
import com.prehistorica.platform.Platform;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.species.Diet;
import com.prehistorica.species.Locomotion;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.species.Temperament;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreContractsTest {

    // -------------------------------------------------------------------------
    // DnaData contracts
    // -------------------------------------------------------------------------

    @Test
    void dnaDataConstructorsClampQualityAndNormalizeMorph() {
        DnaData legacy = new DnaData("tyrannosaurus", 80);
        assertEquals("tyrannosaurus", legacy.speciesId());
        assertEquals(80, legacy.quality());
        assertEquals(DnaData.UNASSIGNED_MORPH, legacy.morphVariant());
        assertFalse(legacy.hasMorph());
        assertFalse(legacy.isViable());

        DnaData lowQuality = new DnaData("dodo", 0);
        assertEquals(1, lowQuality.quality());
        assertFalse(lowQuality.isViable());

        DnaData negativeQuality = new DnaData("dodo", -25);
        assertEquals(1, negativeQuality.quality());

        DnaData highQuality = new DnaData("dodo", 150);
        assertEquals(100, highQuality.quality());
        assertTrue(highQuality.isViable());

        for (int morph = DnaData.MIN_MORPH; morph <= DnaData.MAX_MORPH; morph++) {
            DnaData explicit = new DnaData("gallimimus", 100, morph);
            assertEquals(morph, explicit.morphVariant());
            assertTrue(explicit.hasMorph());
            assertTrue(explicit.isViable());
        }

        assertEquals(DnaData.UNASSIGNED_MORPH, new DnaData("gallimimus", 50, -1).morphVariant());
        assertFalse(new DnaData("gallimimus", 50, -1).hasMorph());
        assertEquals(DnaData.UNASSIGNED_MORPH, new DnaData("gallimimus", 50, -9).morphVariant());
        assertFalse(new DnaData("gallimimus", 50, -9).hasMorph());
        assertEquals(DnaData.MAX_MORPH, new DnaData("gallimimus", 50, 4).morphVariant());
        assertEquals(DnaData.MAX_MORPH, new DnaData("gallimimus", 50, 99).morphVariant());
        assertTrue(new DnaData("gallimimus", 50, 99).hasMorph());
    }

    @Test
    void dnaDataWithMorphIsImmutableAndNormalizes() {
        DnaData base = new DnaData("velociraptor", 75);
        DnaData morphed = base.withMorph(2);

        assertEquals(DnaData.UNASSIGNED_MORPH, base.morphVariant());
        assertFalse(base.hasMorph());
        assertEquals(new DnaData("velociraptor", 75, 2), morphed);
        assertTrue(morphed.hasMorph());

        DnaData clamped = morphed.withMorph(42);
        assertEquals(DnaData.MAX_MORPH, clamped.morphVariant());

        DnaData reset = morphed.withMorph(-1);
        assertEquals(DnaData.UNASSIGNED_MORPH, reset.morphVariant());
        assertFalse(reset.hasMorph());

        DnaData resetNeg = morphed.withMorph(-10);
        assertEquals(DnaData.UNASSIGNED_MORPH, resetNeg.morphVariant());
    }

    @Test
    void dnaDataSplicePreservesAndOverridesMorphAndClampsQuality() {
        DnaData aUnassigned = new DnaData("triceratops", 40);
        DnaData bUnassigned = new DnaData("triceratops", 45);
        DnaData aMorph2 = new DnaData("triceratops", 60, 2);
        DnaData bMorph3 = new DnaData("triceratops", 70, 3);
        DnaData aMorph1 = new DnaData("triceratops", 35, 1);

        // 2-arg splice matrix
        DnaData neither = DnaData.splice(aUnassigned, bUnassigned);
        assertEquals(new DnaData("triceratops", 85, -1), neither);
        assertFalse(neither.hasMorph());

        DnaData firstOnly = DnaData.splice(aMorph2, bUnassigned);
        assertEquals(new DnaData("triceratops", 100, 2), firstOnly);
        assertTrue(firstOnly.isViable());

        DnaData secondOnly = DnaData.splice(aUnassigned, bMorph3);
        assertEquals(new DnaData("triceratops", 100, 3), secondOnly);

        DnaData bothSpecified = DnaData.splice(aMorph1, bMorph3);
        assertEquals(new DnaData("triceratops", 100, 1), bothSpecified);

        // 3-arg splice with explicit Bio-Splicer override
        assertEquals(new DnaData("triceratops", 85, 0), DnaData.splice(aUnassigned, bUnassigned, 0));
        assertEquals(new DnaData("triceratops", 100, 2), DnaData.splice(aMorph1, bMorph3, 2));
        assertEquals(new DnaData("triceratops", 100, 3), DnaData.splice(aMorph1, bMorph3, 99));

        // 3-arg splice with negative explicitMorph delegates to vial preservation ("Auto" mode)
        assertEquals(new DnaData("triceratops", 85, -1), DnaData.splice(aUnassigned, bUnassigned, -1));
        assertEquals(new DnaData("triceratops", 100, 2), DnaData.splice(aMorph2, bUnassigned, -1));
        assertEquals(new DnaData("triceratops", 100, 3), DnaData.splice(aUnassigned, bMorph3, -5));
        assertEquals(new DnaData("triceratops", 100, 1), DnaData.splice(aMorph1, bMorph3, -1));
    }

    @Test
    void dnaDataInheritQualityStaysWithinExpectedBounds() {
        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 64; i++) {
            int mid = DnaData.inheritQuality(60, 80, random);
            assertTrue(mid >= 65 && mid <= 75, "Expected 65..75 for avg 70, got " + mid);

            int low = DnaData.inheritQuality(1, 1, random);
            assertTrue(low >= 1 && low <= 6, "Expected 1..6 for avg 1, got " + low);

            int high = DnaData.inheritQuality(100, 100, random);
            assertTrue(high >= 95 && high <= 100, "Expected 95..100 for avg 100, got " + high);
        }
    }

    @Test
    void dnaDataCodecRoundTripsAndSupportsLegacyTwoFieldJson() {
        // Legacy v1.1.0 JSON without "morph" field
        JsonElement legacyJson = JsonParser.parseString("{\"species\":\"triceratops\",\"quality\":75}");
        DnaData decodedLegacy = DnaData.CODEC.parse(JsonOps.INSTANCE, legacyJson).getOrThrow();
        assertEquals(new DnaData("triceratops", 75, DnaData.UNASSIGNED_MORPH), decodedLegacy);
        assertFalse(decodedLegacy.hasMorph());

        // Explicit morph encode -> decode round-trip
        DnaData explicit = new DnaData("spinosaurus", 100, 2);
        JsonElement encodedExplicit = DnaData.CODEC.encodeStart(JsonOps.INSTANCE, explicit).getOrThrow();
        JsonObject explicitObj = encodedExplicit.getAsJsonObject();
        assertEquals("spinosaurus", explicitObj.get("species").getAsString());
        assertEquals(100, explicitObj.get("quality").getAsInt());
        assertEquals(2, explicitObj.get("morph").getAsInt());
        assertEquals(explicit, DnaData.CODEC.parse(JsonOps.INSTANCE, encodedExplicit).getOrThrow());

        // Unassigned morph encode -> decode round-trip
        DnaData unassigned = new DnaData("gallimimus", 50);
        JsonElement encodedUnassigned = DnaData.CODEC.encodeStart(JsonOps.INSTANCE, unassigned).getOrThrow();
        assertEquals(unassigned, DnaData.CODEC.parse(JsonOps.INSTANCE, encodedUnassigned).getOrThrow());

        // Out-of-range morph in serialized JSON is safely normalized on decode
        JsonElement clampedHighJson = JsonParser.parseString("{\"species\":\"dodo\",\"quality\":90,\"morph\":9}");
        assertEquals(new DnaData("dodo", 90, 3), DnaData.CODEC.parse(JsonOps.INSTANCE, clampedHighJson).getOrThrow());

        JsonElement clampedNegJson = JsonParser.parseString("{\"species\":\"dodo\",\"quality\":90,\"morph\":-4}");
        assertEquals(new DnaData("dodo", 90, -1), DnaData.CODEC.parse(JsonOps.INSTANCE, clampedNegJson).getOrThrow());
    }

    @Test
    void dnaDataStreamCodecRoundTripsWithByteBufAndFriendlyByteBuf() {
        List<DnaData> samples = List.of(
                new DnaData("pteranodon", 95, 3),
                new DnaData("dodo", 40, -1),
                new DnaData("gallimimus", 100, 0),
                new DnaData("plesiosaurus", 1, 2)
        );

        for (DnaData sample : samples) {
            ByteBuf raw = Unpooled.buffer();
            try {
                DnaData.STREAM_CODEC.encode(raw, sample);
                DnaData decoded = DnaData.STREAM_CODEC.decode(raw);
                assertEquals(sample, decoded);
                assertEquals(0, raw.readableBytes());
            } finally {
                raw.release();
            }

            FriendlyByteBuf friendly = new FriendlyByteBuf(Unpooled.buffer());
            try {
                DnaData.STREAM_CODEC.encode(friendly, sample);
                DnaData decoded = DnaData.STREAM_CODEC.decode(friendly);
                assertEquals(sample, decoded);
                assertEquals(0, friendly.readableBytes());
            } finally {
                friendly.release();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Locomotion contracts
    // -------------------------------------------------------------------------

    @Test
    void locomotionEnumIsAquaticLikeDisplayNameAndFromString() {
        assertEquals(4, Locomotion.values().length);
        assertEquals(
                Set.of(Locomotion.LAND, Locomotion.FLYING, Locomotion.AQUATIC, Locomotion.SEMI_AQUATIC),
                Set.of(Locomotion.values())
        );

        assertFalse(Locomotion.LAND.isAquaticLike());
        assertFalse(Locomotion.FLYING.isAquaticLike());
        assertTrue(Locomotion.AQUATIC.isAquaticLike());
        assertTrue(Locomotion.SEMI_AQUATIC.isAquaticLike());

        assertEquals("Land", Locomotion.LAND.displayName());
        assertEquals("Flying", Locomotion.FLYING.displayName());
        assertEquals("Aquatic", Locomotion.AQUATIC.displayName());
        assertEquals("Semi-Aquatic", Locomotion.SEMI_AQUATIC.displayName());

        assertEquals(Locomotion.LAND, Locomotion.fromString("land"));
        assertEquals(Locomotion.FLYING, Locomotion.fromString("FLYING"));
        assertEquals(Locomotion.AQUATIC, Locomotion.fromString(" Aquatic "));
        assertEquals(Locomotion.SEMI_AQUATIC, Locomotion.fromString("SEMI_AQUATIC"));
        assertEquals(Locomotion.SEMI_AQUATIC, Locomotion.fromString("semi_aquatic"));
        assertEquals(Locomotion.SEMI_AQUATIC, Locomotion.fromString("semi-aquatic"));
        assertEquals(Locomotion.SEMI_AQUATIC, Locomotion.fromString("  Semi-Aquatic  "));

        assertThrows(IllegalArgumentException.class, () -> Locomotion.fromString(null));
        assertThrows(IllegalArgumentException.class, () -> Locomotion.fromString(""));
        assertThrows(IllegalArgumentException.class, () -> Locomotion.fromString("   "));
        assertThrows(IllegalArgumentException.class, () -> Locomotion.fromString("burrowing"));
    }

    // -------------------------------------------------------------------------
    // SpeciesDefinition & SpeciesRegistry contracts
    // -------------------------------------------------------------------------

    @Test
    void speciesDefinitionConstructorsMountValidationAndHelpers() {
        SpeciesDefinition legacy14 = new SpeciesDefinition(
                "test_legacy", "Test Legacy", Diet.PLANTS, Temperament.DOCILE, null,
                20.0f, 3.0f, 0.25f, 1.0f, 1.0f, 1.0f, 1000, 2000, 3000
        );
        assertEquals(Locomotion.LAND, legacy14.locomotion());
        assertEquals(SpeciesDefinition.DEFAULT_MOUNT_TYPE, legacy14.mountType());
        assertFalse(legacy14.isRideable());
        assertFalse(legacy14.isSemiAquatic());

        SpeciesDefinition nullMount = makeSpecies("test_null_mount", Locomotion.LAND, null);
        assertEquals("none", nullMount.mountType());
        assertFalse(nullMount.isRideable());

        SpeciesDefinition noneMount = makeSpecies("test_none", Locomotion.LAND, "  NONE ");
        assertEquals("none", noneMount.mountType());
        assertFalse(noneMount.isRideable());

        for (String validMount : List.of("sprint", "charge", "glide", "swim")) {
            SpeciesDefinition rideable = makeSpecies("test_" + validMount, Locomotion.LAND, validMount);
            assertEquals(validMount, rideable.mountType());
            assertTrue(rideable.isRideable());

            SpeciesDefinition upperTrimmed = makeSpecies("test_upper_" + validMount, Locomotion.LAND, "  " + validMount.toUpperCase(Locale.ROOT) + " ");
            assertEquals(validMount, upperTrimmed.mountType());
            assertTrue(upperTrimmed.isRideable());
        }

        assertTrue(makeSpecies("test_semi", Locomotion.SEMI_AQUATIC, "none").isSemiAquatic());
        assertFalse(makeSpecies("test_land", Locomotion.LAND, "none").isSemiAquatic());
        assertFalse(makeSpecies("test_fly", Locomotion.FLYING, "glide").isSemiAquatic());
        assertFalse(makeSpecies("test_aqua", Locomotion.AQUATIC, "swim").isSemiAquatic());

        for (String invalid : List.of("", "   ", "fly", "teleport", "sprint!")) {
            assertThrows(IllegalArgumentException.class, () -> makeSpecies("test_bad", Locomotion.LAND, invalid));
        }
    }

    @Test
    void speciesRegistryLoadsRosterWithValidMountTypesAndInvariants() {
        SpeciesRegistry.load();
        assertTrue(SpeciesRegistry.count() >= 25, "Expected at least 25 species, got " + SpeciesRegistry.count());

        assertMount("gallimimus", "sprint", true);
        assertMount("triceratops", "charge", true);
        assertMount("pteranodon", "glide", true);
        assertMount("plesiosaurus", "swim", true);

        for (String nonRideableId : List.of("tyrannosaurus", "spinosaurus", "velociraptor", "stegosaurus", "dodo", "mosasaurus")) {
            assertMount(nonRideableId, "none", false);
        }

        for (SpeciesDefinition sp : SpeciesRegistry.all()) {
            assertNotNull(sp.id());
            assertFalse(sp.id().isBlank());
            assertNotNull(sp.displayName());
            assertFalse(sp.displayName().isBlank());
            assertNotNull(sp.diet());
            assertNotNull(sp.temperament());
            assertNotNull(sp.locomotion());
            assertNotNull(sp.mountType());
            assertTrue(
                    SpeciesDefinition.VALID_MOUNT_TYPES.contains(sp.mountType()),
                    "Invalid mountType on " + sp.id() + ": " + sp.mountType()
            );
            assertEquals(!SpeciesDefinition.DEFAULT_MOUNT_TYPE.equals(sp.mountType()), sp.isRideable());
            assertEquals(sp.locomotion() == Locomotion.SEMI_AQUATIC, sp.isSemiAquatic());
            assertSame(sp, SpeciesRegistry.byId(sp.id()));
        }
    }

    // -------------------------------------------------------------------------
    // ModDataComponents contracts (Bootstrap-free stub Platform)
    // -------------------------------------------------------------------------

    @Test
    void modDataComponentsRegistersAllFiveComponentsWithWorkingCodecs() {
        Supplier<DataComponentType<DnaData>> prevDna = ModDataComponents.DNA_DATA;
        Supplier<DataComponentType<String>> prevPlant = ModDataComponents.PLANT_SPECIES;
        Supplier<DataComponentType<BlockPos>> prevWire = ModDataComponents.WIRE_ANCHOR;
        Supplier<DataComponentType<String>> prevExhibitSpecies = ModDataComponents.EXHIBIT_SPECIES;
        Supplier<DataComponentType<Integer>> prevExhibitPose = ModDataComponents.EXHIBIT_POSE;
        Supplier<DataComponentType<List<String>>> prevPlaqueLines = ModDataComponents.PLAQUE_LINES;

        RecordingPlatform stub = new RecordingPlatform();
        try {
            ModDataComponents.register(stub);

            assertEquals(
                    Set.of("dna_data", "plant_species", "wire_anchor", "exhibit_species", "exhibit_pose", "plaque_lines"),
                    stub.registeredPaths.keySet()
            );
            for (ResourceKey<? extends Registry<?>> key : stub.registeredPaths.values()) {
                assertSame(Registries.DATA_COMPONENT_TYPE, key);
            }

            assertNotNull(ModDataComponents.DNA_DATA);
            assertNotNull(ModDataComponents.PLANT_SPECIES);
            assertNotNull(ModDataComponents.WIRE_ANCHOR);
            assertNotNull(ModDataComponents.EXHIBIT_SPECIES);
            assertNotNull(ModDataComponents.EXHIBIT_POSE);
            assertNotNull(ModDataComponents.PLAQUE_LINES);

            // IMPORTANT: Never call DataComponentType.toString() or pass a DataComponentType
            // to assertEquals, as MC's SimpleType.toString() triggers BuiltInRegistries.<clinit>.
            DataComponentType<String> exhibitSpeciesType = ModDataComponents.EXHIBIT_SPECIES.get();
            assertNotNull(exhibitSpeciesType);
            assertFalse(exhibitSpeciesType.isTransient());
            assertCodecAndStreamRoundTrip(exhibitSpeciesType.codec(), exhibitSpeciesType.streamCodec(), "tyrannosaurus");

            DataComponentType<Integer> exhibitPoseType = ModDataComponents.EXHIBIT_POSE.get();
            assertNotNull(exhibitPoseType);
            assertFalse(exhibitPoseType.isTransient());
            assertCodecAndStreamRoundTrip(exhibitPoseType.codec(), exhibitPoseType.streamCodec(), 0);
            assertCodecAndStreamRoundTrip(exhibitPoseType.codec(), exhibitPoseType.streamCodec(), 2);

            DataComponentType<List<String>> plaqueLinesType = ModDataComponents.PLAQUE_LINES.get();
            assertNotNull(plaqueLinesType);
            assertFalse(plaqueLinesType.isTransient());
            assertCodecAndStreamRoundTrip(plaqueLinesType.codec(), plaqueLinesType.streamCodec(),
                    List.of("T. rex", "Apex Carnivore", "Aggressive", "Late Cretaceous"));

            DataComponentType<DnaData> dnaDataType = ModDataComponents.DNA_DATA.get();
            assertNotNull(dnaDataType);
            assertFalse(dnaDataType.isTransient());
            assertCodecAndStreamRoundTrip(dnaDataType.codec(), dnaDataType.streamCodec(), new DnaData("gallimimus", 100, 1));
        } finally {
            ModDataComponents.DNA_DATA = prevDna;
            ModDataComponents.PLANT_SPECIES = prevPlant;
            ModDataComponents.WIRE_ANCHOR = prevWire;
            ModDataComponents.EXHIBIT_SPECIES = prevExhibitSpecies;
            ModDataComponents.EXHIBIT_POSE = prevExhibitPose;
            ModDataComponents.PLAQUE_LINES = prevPlaqueLines;
        }
    }

    // -------------------------------------------------------------------------
    // PrehistoricaAdvancements & Prehistorica.id contracts
    // -------------------------------------------------------------------------

    @Test
    void prehistoricaAdvancementsApexSpeciesAndNullSafety() {
        assertEquals(
                Set.of("tyrannosaurus", "spinosaurus", "mosasaurus", "giganotosaurus", "megalodon"),
                PrehistoricaAdvancements.APEX_SPECIES
        );
        assertEquals(5, PrehistoricaAdvancements.APEX_SPECIES.size());
        assertThrows(UnsupportedOperationException.class, () -> PrehistoricaAdvancements.APEX_SPECIES.add("dodo"));

        assertDoesNotThrow(() -> PrehistoricaAdvancements.grant(null, "life_finds_a_way", "hatched_dino"));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grant(null, null, null));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grant(null, "", " "));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grant(null, "INVALID PATH!", "hatched_dino"));

        assertDoesNotThrow(() -> PrehistoricaAdvancements.grantSpecies(null, "tyrannosaurus"));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grantSpecies(null, "dodo"));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grantSpecies(null, null));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grantSpecies(null, ""));
        assertDoesNotThrow(() -> PrehistoricaAdvancements.grantSpecies(null, "   "));

        assertEquals("prehistorica:full_roster", Prehistorica.id("full_roster").toString());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static SpeciesDefinition makeSpecies(String id, Locomotion locomotion, String mountType) {
        return new SpeciesDefinition(
                id, id, Diet.PLANTS, Temperament.DOCILE, locomotion,
                20.0f, 4.0f, 0.25f, 1.0f, 1.0f, 1.0f, 1000, 2000, 3000, mountType
        );
    }

    private static void assertMount(String speciesId, String expectedMountType, boolean expectedRideable) {
        SpeciesDefinition sp = SpeciesRegistry.byId(speciesId);
        assertNotNull(sp, "Expected species in registry: " + speciesId);
        assertEquals(expectedMountType, sp.mountType(), "mountType mismatch for " + speciesId);
        assertEquals(expectedRideable, sp.isRideable(), "isRideable mismatch for " + speciesId);
    }

    private static <T> void assertCodecAndStreamRoundTrip(
            Codec<T> codec,
            StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec,
            T value
    ) {
        assertNotNull(codec);
        assertNotNull(streamCodec);

        JsonElement encoded = codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow();
        T decodedJson = codec.parse(JsonOps.INSTANCE, encoded).getOrThrow();
        assertEquals(value, decodedJson);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), null);
        try {
            streamCodec.encode(buf, value);
            T decodedStream = streamCodec.decode(buf);
            assertEquals(value, decodedStream);
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }
    }

    private static final class RecordingPlatform implements Platform {
        final Map<String, ResourceKey<? extends Registry<?>>> registeredPaths = new LinkedHashMap<>();

        @Override
        public String name() {
            return "test-stub";
        }

        @Override
        public void log(String message) {
        }

        @Override
        public <R, T extends R> Supplier<T> register(
                ResourceKey<? extends Registry<R>> registryKey,
                String path,
                Supplier<T> supplier
        ) {
            registeredPaths.put(path, registryKey);
            T built = supplier.get();
            return () -> built;
        }

        @Override
        public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
                BlockEntityFactory<T> factory,
                Block... blocks
        ) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T extends AbstractContainerMenu> MenuType<T> createMenuType(MenuFactory<T> factory) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CreativeModeTab createCreativeTab(
                Component title,
                Supplier<ItemStack> icon,
                Consumer<Consumer<ItemStack>> itemPopulator
        ) {
            throw new UnsupportedOperationException();
        }
    }
}
