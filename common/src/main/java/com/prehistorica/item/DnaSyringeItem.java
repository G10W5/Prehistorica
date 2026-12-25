package com.prehistorica.item;

import com.prehistorica.advancement.PrehistoricaAdvancements;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.genetic.DnaData;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesTraits;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Non-lethal living DNA sampler: draws a viable DNA vial preserving the target dinosaur's
 * exact species, quality, and color morph variant without killing it (20s cooldown per dino).
 */
public class DnaSyringeItem extends Item {
    public static final int SAMPLE_COOLDOWN_TICKS = 400; // 20 seconds

    public DnaSyringeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof DinoEntity dino)) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!dino.canBeSampledBySyringe()) {
            int secs = Math.max(1, dino.getSyringeCooldownTicks() / 20);
            player.sendOverlayMessage(Component.translatable("message.prehistorica.dna_syringe.cooldown", secs)
                    .withStyle(ChatFormatting.YELLOW));
            return InteractionResult.FAIL;
        }

        String sid = dino.speciesId();
        int quality = Math.clamp(dino.getDnaQuality(), 35, 100);
        int morph = dino.getColorVariant();
        DnaData data = new DnaData(sid, quality, morph);
        ItemStack vial = DnaVialItem.createStack(data);

        if (!player.getInventory().add(vial)) {
            player.drop(vial, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        dino.markSyringeSampled(SAMPLE_COOLDOWN_TICKS);

        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }

        if (player.level() instanceof ServerLevel sl) {
            sl.playSound(null, dino.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.85f, 1.25f);
            sl.sendParticles(ParticleTypes.GLOW,
                    dino.getX(), dino.getY() + dino.getBbHeight() * 0.6, dino.getZ(),
                    8, 0.3, 0.3, 0.3, 0.02);
        }
        if (player instanceof ServerPlayer sp) {
            PrehistoricaAdvancements.grant(sp, "dna_sampler", "sampled_dna");
        }
        String morphName = SpeciesTraits.morphName(sid, morph);
        player.sendOverlayMessage(Component.translatable("message.prehistorica.dna_syringe.success",
                dino.species().displayName(), quality, morphName).withStyle(ChatFormatting.AQUA));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.prehistorica.dna_syringe.line1").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.prehistorica.dna_syringe.line2").withStyle(ChatFormatting.AQUA));
    }
}
