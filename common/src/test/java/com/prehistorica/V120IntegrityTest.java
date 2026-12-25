package com.prehistorica;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.species.SpeciesTraits;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class V120IntegrityTest {
    private static final Path RES = resolveResourcesDir();
    private static final Path ASSETS = RES.resolve("assets/prehistorica");
    private static final Path DATA = RES.resolve("data/prehistorica");

    private static Path resolveResourcesDir() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        for (Path dir = cwd; dir != null; dir = dir.getParent()) {
            Path direct = dir.resolve("src/main/resources");
            if (Files.isDirectory(direct.resolve("assets/prehistorica"))) {
                return direct;
            }
            Path nested = dir.resolve("common/src/main/resources");
            if (Files.isDirectory(nested.resolve("assets/prehistorica"))) {
                return nested;
            }
        }
        throw new IllegalStateException("Could not locate common/src/main/resources from working directory: " + cwd);
    }
    private static final Pattern BAD_FMT = Pattern.compile("%[0-9.]*[dfFeEgGxXoObBcC]");

    private static JsonObject readJson(Path p) throws IOException {
        return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    @Test
    void activeSpeciesRosterAndTraitsAreConsistent() {
        SpeciesRegistry.load();
        assertEquals(38, SpeciesRegistry.all().size(), "Expected 38 active species, got " + SpeciesRegistry.all().size());
        for (SpeciesDefinition sp : SpeciesRegistry.all()) {
            String[] morphs = SpeciesTraits.morphNames(sp.id());
            assertEquals(4, morphs.length, "Expected 4 morph names for " + sp.id());
            assertTrue(Files.exists(ASSETS.resolve("geckolib/models/entity/" + sp.id() + ".geo.json")),
                    "Missing geo model for " + sp.id());
            assertTrue(Files.exists(ASSETS.resolve("geckolib/animations/entity/" + sp.id() + ".animation.json")),
                    "Missing animation for " + sp.id());
            assertTrue(Files.exists(DATA.resolve("loot_table/entities/" + sp.id() + ".json")),
                    "Missing entity loot table for " + sp.id());
        }
    }

    @Test
    void allModelsAndAnimationsParseAndBakeInGeckoLib() throws IOException {
        SpeciesRegistry.load();
        com.geckolib.loading.math.MathParser parser = com.geckolib.loading.math.MathParser.create();
        for (SpeciesDefinition sp : SpeciesRegistry.all()) {
            String sid = sp.id();
            Path geoPath = ASSETS.resolve("geckolib/models/entity/" + sid + ".geo.json");
            String geoJson = Files.readString(geoPath, StandardCharsets.UTF_8);
            var geo = com.geckolib.loading.definition.geometry.Geometry.GSON.fromJson(
                    geoJson, com.geckolib.loading.definition.geometry.Geometry.class);
            assertNotNull(geo, "Null Geometry for " + sid);
            var bakedModel = geo.bake(Prehistorica.id("entity/" + sid));
            assertNotNull(bakedModel, "Null BakedGeoModel for " + sid);
            assertTrue(bakedModel.topLevelBones().length > 0, "Empty BakedGeoModel for " + sid);

            Path animPath = ASSETS.resolve("geckolib/animations/entity/" + sid + ".animation.json");
            String animJson = Files.readString(animPath, StandardCharsets.UTF_8);
            var anims = com.geckolib.loading.definition.animation.ActorAnimations.GSON.fromJson(
                    animJson, com.geckolib.loading.definition.animation.ActorAnimations.class);
            assertNotNull(anims, "Null ActorAnimations for " + sid);
            var bakedAnims = anims.bake(Prehistorica.id("entity/" + sid), parser);
            assertNotNull(bakedAnims, "Null BakedAnimations for " + sid);
            for (String clip : new String[]{"idle", "walk", "attack", "sleep"}) {
                assertNotNull(bakedAnims.getAnimation("animation." + sid + "." + clip),
                        "Missing baked animation." + sid + "." + clip);
            }
        }
    }

    @Test
    void localizationParitySubtitlesAndFormatSpecifiers() throws IOException {
        JsonObject en = readJson(ASSETS.resolve("lang/en_us.json"));
        JsonObject ru = readJson(ASSETS.resolve("lang/ru_ru.json"));

        Set<String> enKeys = new HashSet<>(en.keySet());
        Set<String> ruKeys = new HashSet<>(ru.keySet());
        assertEquals(enKeys, ruKeys, "en_us.json and ru_ru.json key sets must match 100%");

        for (var e : en.entrySet()) {
            assertFalse(BAD_FMT.matcher(e.getValue().getAsString()).find(),
                    "Invalid format specifier in en_us.json[" + e.getKey() + "]: " + e.getValue());
        }
        for (var e : ru.entrySet()) {
            assertFalse(BAD_FMT.matcher(e.getValue().getAsString()).find(),
                    "Invalid format specifier in ru_ru.json[" + e.getKey() + "]: " + e.getValue());
        }

        JsonObject sounds = readJson(ASSETS.resolve("sounds.json"));
        for (var e : sounds.entrySet()) {
            JsonObject obj = e.getValue().getAsJsonObject();
            if (obj.has("subtitle")) {
                String sub = obj.get("subtitle").getAsString();
                assertTrue(en.has(sub), "Missing en_us subtitle key: " + sub);
                assertTrue(ru.has(sub), "Missing ru_ru subtitle key: " + sub);
            }
        }
    }

    @Test
    void advancementsAndStructuresFollowMc264Schema() throws IOException {
        JsonObject en = readJson(ASSETS.resolve("lang/en_us.json"));
        Path advDir = DATA.resolve("advancement");
        assertTrue(Files.isDirectory(advDir), "Advancement dir must exist");
        int count = 0;
        try (Stream<Path> s = Files.list(advDir)) {
            for (Path p : s.toList()) {
                if (!p.toString().endsWith(".json")) continue;
                count++;
                JsonObject adv = readJson(p);
                JsonObject disp = adv.getAsJsonObject("display");
                assertNotNull(disp, "Missing display in " + p);
                String tKey = disp.getAsJsonObject("title").get("translate").getAsString();
                String dKey = disp.getAsJsonObject("description").get("translate").getAsString();
                assertTrue(en.has(tKey), "Missing advancement title key: " + tKey);
                assertTrue(en.has(dKey), "Missing advancement description key: " + dKey);
                if (!adv.has("parent")) {
                    assertTrue(disp.has("background"), "Root advancement must define background");
                    String bg = disp.get("background").getAsString();
                    assertFalse(bg.startsWith("textures/") || bg.endsWith(".png"), "Invalid background path: " + bg);
                } else {
                    assertFalse(disp.has("background"), "Child advancement must not define background: " + p);
                }
            }
        }
        assertEquals(13, count, "Expected 13 advancement JSON files");

        assertTrue(Files.exists(DATA.resolve("structure/sunken_fossil_reef.nbt")));
        assertTrue(Files.exists(DATA.resolve("structure/deep_amber_cavern.nbt")));
    }

    @Test
    void allLootTablesAvoidLegacyMcKeys() throws IOException {
        Path ltDir = DATA.resolve("loot_table");
        try (Stream<Path> s = Files.walk(ltDir)) {
            for (Path p : s.toList()) {
                if (!p.toString().endsWith(".json")) continue;
                String raw = Files.readString(p, StandardCharsets.UTF_8);
                assertFalse(raw.contains("\"conditions\""), "Legacy 'conditions' array in " + p);
                assertFalse(raw.contains("\"functions\""), "Legacy 'functions' array in " + p);
                assertFalse(raw.contains("\"function\":"), "Legacy 'function' key in " + p);
                JsonElement parsed = JsonParser.parseString(raw);
                assertTrue(parsed.isJsonObject(), "Invalid JSON object in " + p);
            }
        }
    }
}
