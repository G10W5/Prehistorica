package com.prehistorica.item;

import com.prehistorica.Prehistorica;
import com.prehistorica.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class FieldJournalItem extends Item {
    public FieldJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            player.playSound(ModSounds.JOURNAL_OPEN.get(), 0.8f, 1.0f);
            Prehistorica.openFieldJournalClient();
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Paleontologist's Field Guide").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.literal("Right-click to read recipes, machines & all 8 species").withStyle(ChatFormatting.GRAY));
    }
}
