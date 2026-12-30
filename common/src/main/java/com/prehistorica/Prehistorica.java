package com.prehistorica;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.museum.UpdateExhibitPlaquePayload;
import com.prehistorica.platform.Platform;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModBlocks;
import com.prehistorica.registry.ModCreativeTabs;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.registry.ModMenus;
import com.prehistorica.registry.ModSounds;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class Prehistorica {
    public static final String MOD_ID = "prehistorica";
    public static final String MOD_NAME = "Prehistorica";
    private static final String JOURNAL_GIVEN_TAG = "prehistorica_received_journal";

    private static Platform platform;
    private static Consumer<InteractionHand> fieldJournalOpener = hand -> {};
    private static BiConsumer<InteractionHand, DinoEntity> fieldJournalDinoOpener = (hand, dino) -> {};
    private static BiConsumer<InteractionHand, Item> fieldJournalItemOpener = (hand, item) -> {};
    private static BiConsumer<BlockPos, UUID> exhibitPlaqueOpener = (pos, expectedUuid) -> {};
    private static Consumer<UpdateExhibitPlaquePayload> exhibitPlaqueSender = payload -> {};

    private Prehistorica() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Platform platform() {
        return platform;
    }

    public static void setFieldJournalOpener(Consumer<InteractionHand> opener) {
        fieldJournalOpener = opener != null ? opener : hand -> {};
    }

    public static void setFieldJournalDinoOpener(BiConsumer<InteractionHand, DinoEntity> opener) {
        fieldJournalDinoOpener = opener != null ? opener : (hand, dino) -> {};
    }

    public static void setFieldJournalItemOpener(BiConsumer<InteractionHand, Item> opener) {
        fieldJournalItemOpener = opener != null ? opener : (hand, item) -> {};
    }

    public static void setExhibitPlaqueOpener(BiConsumer<BlockPos, UUID> opener) {
        exhibitPlaqueOpener = opener != null ? opener : (pos, expectedUuid) -> {};
    }

    public static void setExhibitPlaqueSender(Consumer<UpdateExhibitPlaquePayload> sender) {
        exhibitPlaqueSender = sender != null ? sender : payload -> {};
    }

    public static void openFieldJournalClient(InteractionHand hand) {
        fieldJournalOpener.accept(hand);
    }

    public static void openFieldJournalForDinoClient(InteractionHand hand, DinoEntity dino) {
        fieldJournalDinoOpener.accept(hand, dino);
    }

    public static void openFieldJournalForItemClient(InteractionHand hand, Item item) {
        fieldJournalItemOpener.accept(hand, item);
    }

    public static void openExhibitPlaqueClient(BlockPos pos, @Nullable UUID expectedPlayerUuid) {
        exhibitPlaqueOpener.accept(pos, expectedPlayerUuid);
    }

    public static void sendExhibitPlaqueUpdate(UpdateExhibitPlaquePayload payload) {
        exhibitPlaqueSender.accept(payload);
    }

    public static void onPlayerJoin(ServerPlayer player) {
        if (!player.entityTags().contains(JOURNAL_GIVEN_TAG)) {
            player.addTag(JOURNAL_GIVEN_TAG);
            ItemStack journal = new ItemStack(ModItems.FIELD_JOURNAL.get());
            if (!player.getInventory().add(journal)) {
                player.drop(journal, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            player.sendSystemMessage(Component.literal("[Prehistorica] ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal("Welcome, Paleontologist! Check your inventory for the Field Journal.")
                            .withStyle(ChatFormatting.YELLOW)));
        }
    }

    public static void init(Platform loaderPlatform) {
        platform = loaderPlatform;
        SpeciesRegistry.load();
        platform.log(SpeciesRegistry.count() + " species definitions loaded");
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            platform.log("  species: " + species.id() + " (" + species.displayName() + ", " + species.diet() + ", " + species.temperament() + ")");
        }

        ModSounds.register(platform);
        com.prehistorica.registry.ModParticles.register(platform);
        com.prehistorica.registry.ModGameRules.register(platform);
        ModDataComponents.register(platform);
        ModBlocks.register(platform);
        ModEntities.register(platform);
        ModItems.register(platform);
        ModBlockEntities.register(platform);
        ModMenus.register(platform);
        ModCreativeTabs.register(platform);
    }
}
