package com.prehistorica.item;

import com.prehistorica.entity.DinoEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class VetKitItem extends Item {
    public VetKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof DinoEntity dino) {
            if (!player.level().isClientSide()) {
                boolean wasSedated = dino.isSedated();
                dino.clearSedation();
                dino.heal(dino.getMaxHealth() * 0.5f);
                dino.restoreHunger(30);
                dino.setTarget(null);
                if (player.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART, dino.getX(), dino.getY() + dino.getBbHeight() * 0.7, dino.getZ(), 6, 0.4, 0.3, 0.4, 0.02);
                }
                dino.playSound(SoundEvents.GENERIC_EAT.value(), 1.0f, 1.1f);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                String msg = wasSedated
                        ? "Revived & treated " + dino.species().displayName() + " with Vet Kit!"
                        : "Treated " + dino.species().displayName() + " with Vet Kit!";
                player.sendOverlayMessage(Component.literal(msg).withStyle(ChatFormatting.GREEN));
            }
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Right-click a dinosaur to heal injuries & calm it").withStyle(ChatFormatting.GRAY));
    }
}
