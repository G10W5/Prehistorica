package com.prehistorica.item;

import com.prehistorica.park.AbstractPowerNodeBlockEntity;
import com.prehistorica.park.ElectricFencePoleBlock;
import com.prehistorica.park.ElectricFencePoleBlockEntity;
import com.prehistorica.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Consumer;

/**
 * High-Voltage Insulated Electric Wire Spool (16 uses):
 *   - Right-click any Pole, Solar Generator, Coal Generator, or Power Breaker to anchor a live preview wire
 *   - Right-click a second pole/node within 14 blocks (supports diagonals & slopes!) to string the cable span
 *   - Consumes flat 1 durability use per node-to-node connection regardless of pole height (3 to 6 blocks)
 *   - Shift + Right-click in the air clears the active wire anchor
 */
public class ElectricWireSpoolItem extends Item {
    public ElectricWireSpoolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        BlockPos clickedPos = context.getClickedPos();
        if (level.getBlockState(clickedPos).getBlock() instanceof ElectricFencePoleBlock) {
            clickedPos = ElectricFencePoleBlock.findBasePos(level, clickedPos);
        }

        BlockEntity clickedBe = level.getBlockEntity(clickedPos);
        if (!(clickedBe instanceof AbstractPowerNodeBlockEntity targetNode)) {
            if (player.isShiftKeyDown() && stack.has(ModDataComponents.WIRE_ANCHOR.get())) {
                if (!level.isClientSide()) {
                    stack.remove(ModDataComponents.WIRE_ANCHOR.get());
                    player.sendOverlayMessage(Component.literal("Cleared wire spool anchor").withStyle(ChatFormatting.GRAY));
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        BlockPos anchorPos = stack.get(ModDataComponents.WIRE_ANCHOR.get());

        if (player.isShiftKeyDown() && anchorPos != null) {
            if (!level.isClientSide()) {
                stack.remove(ModDataComponents.WIRE_ANCHOR.get());
                player.sendOverlayMessage(Component.literal("Canceled wire link").withStyle(ChatFormatting.GRAY));
            }
            return InteractionResult.SUCCESS;
        }

        if (anchorPos == null) {
            if (!level.isClientSide()) {
                stack.set(ModDataComponents.WIRE_ANCHOR.get(), clickedPos.immutable());
                level.playSound(null, clickedPos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.7f, 1.35f);
                player.sendOverlayMessage(Component.literal("Wire anchored at [" + clickedPos.getX() + ", " + clickedPos.getY() + ", " + clickedPos.getZ() + "] — right-click target node")
                        .withStyle(ChatFormatting.AQUA));
            }
            return InteractionResult.SUCCESS;
        }

        if (anchorPos.equals(clickedPos)) {
            if (!level.isClientSide()) {
                stack.remove(ModDataComponents.WIRE_ANCHOR.get());
                level.playSound(null, clickedPos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.55f, 0.85f);
                player.sendOverlayMessage(Component.literal("Cleared wire anchor").withStyle(ChatFormatting.GRAY));
            }
            return InteractionResult.SUCCESS;
        }

        double dist = Math.sqrt(anchorPos.distSqr(clickedPos));
        if (dist > AbstractPowerNodeBlockEntity.MAX_WIRE_RANGE) {
            if (!level.isClientSide()) {
                level.playSound(null, clickedPos, SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.45f, 1.15f);
                player.sendOverlayMessage(Component.literal(String.format("Span too long (%.1fm / max %dm)", dist, (int) AbstractPowerNodeBlockEntity.MAX_WIRE_RANGE))
                        .withStyle(ChatFormatting.RED));
            }
            return InteractionResult.SUCCESS;
        }

        if (!(level.getBlockEntity(anchorPos) instanceof AbstractPowerNodeBlockEntity anchorNode)) {
            if (!level.isClientSide()) {
                stack.remove(ModDataComponents.WIRE_ANCHOR.get());
                player.sendOverlayMessage(Component.literal("Previous anchor node missing — link reset").withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.SUCCESS;
        }

        if (anchorNode.isConnectedTo(clickedPos)) {
            if (!level.isClientSide()) {
                stack.remove(ModDataComponents.WIRE_ANCHOR.get());
                player.sendOverlayMessage(Component.literal("Nodes are already wired together").withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.SUCCESS;
        }

        if (!level.isClientSide()) {
            boolean connected = anchorNode.connectTo(clickedPos);
            stack.remove(ModDataComponents.WIRE_ANCHOR.get());
            if (connected) {
                if (!player.getAbilities().instabuild) {
                    stack.hurtAndBreak(1, player, context.getHand());
                }
                level.playSound(null, clickedPos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.65f, 1.55f);
                if (level instanceof ServerLevel serverLevel && (anchorNode.isGridPowered() || targetNode.isGridPowered())) {
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            clickedPos.getX() + 0.5, clickedPos.getY() + 1.0, clickedPos.getZ() + 0.5,
                            8, 0.2, 0.4, 0.2, 0.06);
                }
                int strands = (anchorNode instanceof ElectricFencePoleBlockEntity pA && targetNode instanceof ElectricFencePoleBlockEntity pB)
                        ? (Math.max(1, Math.min(pA.getPoleHeight(), pB.getPoleHeight())) * 2 - 1)
                        : 1;
                player.sendOverlayMessage(Component.literal(
                                strands > 1
                                        ? String.format("Strung %d-wire electric fence span (%.1fm)", strands, dist)
                                        : String.format("Wired power feeder cable (%.1fm)", dist))
                        .withStyle(ChatFormatting.GREEN));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && stack.has(ModDataComponents.WIRE_ANCHOR.get())) {
            if (!level.isClientSide()) {
                stack.remove(ModDataComponents.WIRE_ANCHOR.get());
                player.sendOverlayMessage(Component.literal("Cleared wire spool anchor").withStyle(ChatFormatting.GRAY));
            }
            return InteractionResult.SUCCESS;
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        BlockPos anchor = stack.get(ModDataComponents.WIRE_ANCHOR.get());
        if (anchor != null) {
            tooltip.accept(Component.literal("Anchored: [" + anchor.getX() + ", " + anchor.getY() + ", " + anchor.getZ() + "]").withStyle(ChatFormatting.AQUA));
        }
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        tooltip.accept(Component.literal("Connections left: " + remaining + " / " + stack.getMaxDamage() + " (1 per span)").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.literal("Right-click two poles/generators/breakers (<= 14m, diagonals OK)").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.literal("Shift + Right-click air: Clear anchor · Shears: Cut wires").withStyle(ChatFormatting.DARK_GRAY));
    }
}
