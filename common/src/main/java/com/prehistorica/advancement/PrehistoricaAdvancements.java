package com.prehistorica.advancement;

import com.prehistorica.Prehistorica;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

public final class PrehistoricaAdvancements {
    public static final Set<String> APEX_SPECIES = Set.of(
            "tyrannosaurus",
            "spinosaurus",
            "mosasaurus",
            "giganotosaurus",
            "megalodon"
    );

    private PrehistoricaAdvancements() {
    }

    public static void grant(ServerPlayer player, String advancementPath, String criterion) {
        if (player == null
                || advancementPath == null || advancementPath.isBlank()
                || criterion == null || criterion.isBlank()) {
            return;
        }
        Identifier id = Identifier.tryBuild(Prehistorica.MOD_ID, advancementPath);
        if (id == null) {
            return;
        }
        ServerLevel level = player.level();
        if (level == null) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }
        ServerAdvancementManager advancementManager = server.getAdvancements();
        if (advancementManager == null) {
            return;
        }
        AdvancementHolder holder = advancementManager.get(id);
        if (holder == null) {
            return;
        }
        PlayerAdvancements playerAdvancements = player.getAdvancements();
        if (playerAdvancements == null) {
            return;
        }
        AdvancementProgress progress = playerAdvancements.getOrStartProgress(holder);
        if (progress == null || progress.isDone()) {
            return;
        }
        CriterionProgress criterionProgress = progress.getCriterion(criterion);
        if (criterionProgress != null && !criterionProgress.isDone()) {
            playerAdvancements.award(holder, criterion);
        }
    }

    public static void grantSpecies(ServerPlayer player, String speciesId) {
        if (player == null || speciesId == null || speciesId.isBlank()) {
            return;
        }
        grant(player, "life_finds_a_way", "hatched_dino");
        if (APEX_SPECIES.contains(speciesId)) {
            grant(player, "apex_keeper", "tamed_apex");
        }
        grant(player, "full_roster", speciesId);
    }
}
