package com.prehistorica;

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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class Prehistorica {
    public static final String MOD_ID = "prehistorica";
    public static final String MOD_NAME = "Prehistorica";
    private static final String JOURNAL_GIVEN_TAG = "prehistorica_received_journal";

    private static Platform platform;
    private static java.util.function.Consumer<net.minecraft.world.InteractionHand> fieldJournalOpener = hand -> {};

    private Prehistorica() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Platform platform() {
        return platform;
    }

    public static void setFieldJournalOpener(java.util.function.Consumer<net.minecraft.world.InteractionHand> opener) {
        fieldJournalOpener = opener != null ? opener : hand -> {};
    }

    public static void openFieldJournalClient(net.minecraft.world.InteractionHand hand) {
        fieldJournalOpener.accept(hand);
    }

    public static void onPlayerJoin(ServerPlayer player) {
        if (!player.entityTags().contains(JOURNAL_GIVEN_TAG)) {
            player.addTag(JOURNAL_GIVEN_TAG);
            ItemStack journal = new ItemStack(ModItems.FIELD_JOURNAL.get());
            if (!player.getInventory().add(journal)) {
                player.drop(journal, false);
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
        ModDataComponents.register(platform);
        ModBlocks.register(platform);
        ModEntities.register(platform);
        ModItems.register(platform);
        ModBlockEntities.register(platform);
        ModMenus.register(platform);
        ModCreativeTabs.register(platform);
    }
}
