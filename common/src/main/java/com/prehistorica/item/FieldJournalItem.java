package com.prehistorica.item;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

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
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player != null && player.isShiftKeyDown()) {
            Block block = level.getBlockState(context.getClickedPos()).getBlock();
            var key = BuiltInRegistries.BLOCK.getKey(block);
            if (key != null && Prehistorica.MOD_ID.equals(key.getNamespace())) {
                if (level.isClientSide()) {
                    setOpenVisual(context.getItemInHand(), true);
                    player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
                    Prehistorica.openFieldJournalForItemClient(context.getHand(), block.asItem());
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof DinoEntity dino) {
            if (player.level().isClientSide()) {
                setOpenVisual(stack, true);
                player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
                Prehistorica.openFieldJournalForDinoClient(hand, dino);
            }
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(stack, player, target, hand);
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
        tooltip.accept(Component.literal("Right-click a dinosaur to scan in 3D").withStyle(ChatFormatting.AQUA));
        tooltip.accept(Component.literal("Shift + Right-click mod blocks to inspect").withStyle(ChatFormatting.GRAY));
    }
}
