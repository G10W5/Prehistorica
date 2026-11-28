package com.prehistorica.item;

import com.prehistorica.Prehistorica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

public class FieldJournalItem extends Item {
    public FieldJournalItem(Properties properties) {
        super(properties);
    }

    public static void setOpenVisual(ItemStack stack, boolean open) {
        if (stack.isEmpty() || !(stack.getItem() instanceof FieldJournalItem)) {
            return;
        }
        if (open) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(true), List.of(), List.of()));
        } else {
            stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            setOpenVisual(player.getItemInHand(hand), true);
            player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
            Prehistorica.openFieldJournalClient(hand);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Paleontologist's Field Guide").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.literal("Right-click to open recipes, machines & all 12 species").withStyle(ChatFormatting.GRAY));
    }
}
