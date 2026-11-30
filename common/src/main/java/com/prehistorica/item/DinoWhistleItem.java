package com.prehistorica.item;

import com.prehistorica.entity.DinoEntity;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Consumer;

/**
 * Park Ranger Command Whistle:
 *   - Right-click: Summons all your nearby imprinted dinosaurs (within 32 blocks) to Follow you!
 *   - Shift + Right-click: Commands all your nearby imprinted dinosaurs to Stay / Hold position!
 */
public class DinoWhistleItem extends Item {
    private static final double RANGE = 32.0;

    public DinoWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        boolean stayCommand = player.isShiftKeyDown();
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            AABB box = player.getBoundingBox().inflate(RANGE);
            List<DinoEntity> owned = serverLevel.getEntitiesOfClass(DinoEntity.class, box,
                    dino -> dino.isAlive() && dino.isOwnedBy(player));

            for (DinoEntity dino : owned) {
                dino.setDinoSleeping(false);
                dino.setDinoSitting(stayCommand);
                if (!stayCommand) {
                    dino.getNavigation().moveTo(player, 1.15);
                } else {
                    dino.getNavigation().stop();
                }
                serverLevel.sendParticles(ParticleTypes.NOTE,
                        dino.getX(), dino.getY() + dino.getBbHeight() + 0.4, dino.getZ(),
                        3, 0.3, 0.2, 0.3, 0.02);
            }

            float pitch = stayCommand ? 0.82f : 1.38f;
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(),
                    SoundSource.PLAYERS, 1.0f, pitch);
            serverLevel.sendParticles(ParticleTypes.NOTE,
                    player.getX(), player.getY() + 1.8, player.getZ(),
                    4, 0.25, 0.15, 0.25, 0.02);

            if (owned.isEmpty()) {
                player.sendOverlayMessage(Component.literal("No imprinted dinosaurs within " + (int) RANGE + " blocks.")
                        .withStyle(ChatFormatting.GRAY));
            } else if (stayCommand) {
                player.sendOverlayMessage(Component.literal("Commanded " + owned.size() + " dinosaur" + (owned.size() == 1 ? "" : "s") + " to Stay.")
                        .withStyle(ChatFormatting.YELLOW));
            } else {
                player.sendOverlayMessage(Component.literal("Called " + owned.size() + " dinosaur" + (owned.size() == 1 ? "" : "s") + " to Follow!")
                        .withStyle(ChatFormatting.GREEN));
            }
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Right-click: Call nearby tamed dinos to Follow").withStyle(ChatFormatting.GREEN));
        tooltip.accept(Component.literal("Shift + Right-click: Command nearby dinos to Stay").withStyle(ChatFormatting.YELLOW));
    }
}
